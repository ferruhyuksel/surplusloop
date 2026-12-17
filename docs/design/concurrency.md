# Eşzamanlılık Tasarımı — Stok ve Rezervasyon (Emircan)

> Modül: `stock/`, `reservation/` · Gereksinimler: `FR-STK-01`, `FR-RSV-01`, `FR-RSV-02`, `NFR-DATA-01`
> Sequence diyagramı: [`docs/uml/emircan-seq-reservation-concurrency.puml`](../uml/emircan-seq-reservation-concurrency.puml)

## 1. Problem

Bir ilanın belirli bir stoğu var (ör. `10.000` ton). İki alıcı aynı anda `6.000` ton veya 10 alıcı aynı anda `3.000` ton istediğinde, kilitsiz bir "oku → kontrol et → güncelle" akışı **kayıp güncelleme** ve **aşırı satış** üretir:

```text
İstek A: available = 10.000 okur → 6 <= 10 geçer → reserved = 6 yazar
İstek B: aynı anda available = 10.000 okur → 6 <= 10 geçer → reserved = 6 (veya 12) yazar
Sonuç: Gerçek stok 10 ton ama iki kişiye toplam 12 ton söz verilmiş.
```

Korumamız gereken koşul her işlem sonunda aynı kalmalı:

`reserved_ton >= 0`, `sold_ton >= 0` ve `reserved_ton + sold_ton <= total_ton`

## 2. Alternatifler neden yeterli değil?

| Yöntem | Nasıl çalışır | Neden tek başına seçilmedi |
|---|---|---|
| JVM `synchronized` / `ReentrantLock` | Uygulama belleğinde kilit | Sadece tek JVM'de işe yarar. İki backend örneği açıldığında veya başka bir DB bağlantısında koruma kalmaz. |
| Sadece Optimistic Lock (`@Version`) | Okuma serbest, commit'te sürüm uyuşmazsa hata | Aynı ilana çok istek geldiğinde normalde geçebilecek istekler bile sürüm çakışmasıyla 409 alır; istemci/sunucu tarafında tekrar deneme gerekir. |
| `SERIALIZABLE` izolasyon | Tüm sorguları seri gibi çalıştırır | PostgreSQL çakışmada `40001` ile transaction'ı iptal eder; tüm sorgulara ekstra maliyet getirir ve retry katmanı ister. |
| **Satır kilidi (`SELECT ... FOR UPDATE`) + `@Version` + DB `CHECK`** *(seçilen)* | Yalnızca ilgili ilanın `listing_stocks` satırını kilitler | Başka ilanların isteklerini hiç bekletmez. Aynı ilana gelen istekler veritabanında sıraya girer; ilk 3 alıcı (3×3=9t) tek seferde geçer, kalan 7 alıcı güncel stokla `409 INSUFFICIENT_QUANTITY` alır. Çoklu sunucuda da çalışır. |

## 3. Seçilen çözüm (3 katman)

1. **Pessimistic write lock (`ListingStockRepository.findByListingIdForUpdate`):**
   - `@Lock(LockModeType.PESSIMISTIC_WRITE)` ve `jakarta.persistence.lock.timeout = 3000` (3 sn).
   - Stoğu değiştiren bütün işlemler (`create`, `accept`, `reject`, `cancel`, `expireSingle`, `markConverted`, `changeTotal`, `revertSale`) önce `listing_stocks` satırını kilitler.
   - Stok ayrı tabloda olduğu için ilan açıklamasını okuyan/düzenleyen istekler gereksiz yere kilit beklemez.
2. **Optimistic lock (`@Version`):**
   - `ListingStock.version` ve `Reservation.version` alanları, kilit dışı olası çakışmalarda `409 CONCURRENT_MODIFICATION` üretir.
3. **Veritabanı kısıtları (`V4_01__init_stock_reservation.sql`):**
   - `CHECK (reserved_ton >= 0 AND sold_ton >= 0)`
   - `CHECK (reserved_ton + sold_ton <= total_ton)`
   - `UNIQUE INDEX ux_active_reservation ON reservations(listing_id, buyer_id) WHERE status IN ('PENDING','ACCEPTED')`
   - DB kısıt ihlallerinden yalnızca `ux_active_reservation` 409'a çevrilir; diğerleri beklenmeyen hata olarak 500 + log ile görünür kılınır.

## 4. Kilit sırası ve süre dolma

- **Deadlock olmaması:** Her işlem yalnızca tek bir `listing_stocks` satırını kilitler; aynı transaction içinde birden fazla ilan satırı kilitlenmez.
- **L1 cache / yarış koruması:** `accept`, `reject`, `cancel`, `markConverted` ve `expireSingle` işlemlerinde önce `findListingIdById` ile sadece `listing_id` alınır, `listing_stocks` satırı kilitlenir, rezervasyon entity'si kilitten **sonra** okunur. Böylece süresi dolmak üzere olan bir rezervasyonu aynı anda hem zamanlayıcı hem satıcı yakalamaya çalışırsa biri diğerinin güncel durumunu görür.
- **Ayrı transaction ile süre dolma:** `ReservationExpiryScheduler` süresi geçen ID'leri toplar, her birini `ReservationExpiryService.expireSingle(id)` üzerinden `REQUIRES_NEW` ile ayrı transaction'da düşürür. Bir kayıtta sorun çıksa bile diğerlerinin stoğu serbest kalır.

## 5. Testler

Gerçek PostgreSQL 16 (Testcontainers) üzerinde [`ReservationConcurrencyIT`](../../backend/src/test/java/com/surplusloop/reservation/ReservationConcurrencyIT.java) ve [`StockServiceIT`](../../backend/src/test/java/com/surplusloop/stock/StockServiceIT.java):

| Test | Senaryo | Beklenen |
|---|---|---|
| `tenBuyersRequestThreeTonsEachFromTenTonStock` (`@RepeatedTest(20)`) | 10 tonluk stoka 10 alıcı aynı anda 3'er ton ister (20 tekrar) | Her tekrarda tam 3 başarı, 7 × `409 INSUFFICIENT_QUANTITY`, `reserved = 9.000`, `available = 1.000` |
| `twoBuyersRequestSixTonsEachFromTenTonStockExactlyOneSucceeds` | 10 tonluk stoka 2 alıcı aynı anda 6'şar ton ister | Tam 1 başarı, 1 × `409 INSUFFICIENT_QUANTITY`, `reserved = 6.000` |
| `concurrentCancelAndNewReservationPreserveExactStockConsistency` | 2 tonluk rezervasyon iptal edilirken başka alıcı aynı anda 4 ton ister | Sıradan bağımsız olarak `reserved == SUM(aktif rezervasyonlar)` |
| `sameBuyerConcurrentRequestsAllowOnlyOneAndReturnDuplicateActive` | Aynı alıcı aynı ilana aynı anda 2 istek atar | Tam 1 başarı, 1 × `409 DUPLICATE_ACTIVE_RESERVATION`, stok sadece 1 kez düşer |
| `StockServiceIT#databaseCheckConstraintRejectsOversellAndNegativeValues` | SQL ile doğrudan aşırı satış/negatif değer yazma | `chk_stock_not_oversold` / `chk_stock_non_negative` → `DataIntegrityViolationException` |
