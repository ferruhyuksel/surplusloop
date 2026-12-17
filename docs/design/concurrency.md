# Eşzamanlılık Tasarımı — Stok ve Rezervasyon (Emircan)

> **Modül:** `stock/`, `reservation/` · **İlgili Gereksinimler:** `FR-STK-01`, `FR-RSV-01`, `FR-RSV-02`, `NFR-DATA-01`
> **Sequence Diyagramı:** [`docs/uml/emircan-seq-reservation-concurrency.puml`](../uml/emircan-seq-reservation-concurrency.puml)

---

## 1. Problem Tanımı

İnşaat fazlası demir pazaryerinde bir ilanın belirli bir stok miktarı vardır (örneğin `10.000` ton). İki veya daha fazla alıcı aynı anda aynı ilandan rezervasyon yaptığında (örneğin iki alıcı aynı anda `6.000` ton veya 10 alıcı aynı anda `3.000` ton talep ettiğinde), korumasız bir "oku → kontrol et → güncelle" (check-then-act) akışı **kayıp güncelleme (lost update)** ve **aşırı rezervasyon (oversell)** hatasına yol açar:

```
İstek A: available = 10.000 okur → 6 <= 10 geçer → reserved = 6 yazar
İstek B: (aynı anda) available = 10.000 okur → 6 <= 10 geçer → reserved = 6 (veya 12) yazar
Sonuç: Toplam 12 ton söz verilmiş, gerçek stok 10 ton!
```

Hedeflenen sistem değişmezi (**invariant**):

$$\text{reserved\_ton} \ge 0,\quad \text{sold\_ton} \ge 0,\quad \text{reserved\_ton} + \text{sold\_ton} \le \text{total\_ton}$$

Bu koşul **her eşzamanlılık, iptal, süre dolma ve anlaşma dönüşümü senaryosunda** sağlanmalıdır.

---

## 2. Değerlendirilen Alternatifler ve Seçim Gerekçesi

| Yaklaşım | Nasıl çalışır | Neden tek başına yetersiz / neden seçilmedi |
|---|---|---|
| **JVM `synchronized` / `ReentrantLock`** | Uygulama belleğinde kilit | Yalnızca tek JVM instance'ında çalışır; yatay ölçeklemede (birden fazla Spring Boot örneği) veya doğrudan DB işlemlerinde koruma sağlamaz. |
| **Yalnızca Optimistic Lock (`@Version`)** | Okuma serbest, commit anında sürüm çakışırsa hata (`ObjectOptimisticLockingFailureException`) | Yüksek çekişmeli sıcak ilanlarda (ör. 10 alıcı aynı anda 3 ton) başarı şansı olan istekler bile sürüm çakışmasıyla gereksiz 409 alır veya tekrar deneme (retry) fırtınasına girer. |
| **`SERIALIZABLE` izolasyon seviyesi** | Tüm transaction'lar seri yürütme izlenimi verir | PostgreSQL SSI (Serializable Snapshot Isolation) çakışmalarda `SQLSTATE 40001` ile tüm transaction'ı iptal eder; tüm sorgulara ek yük bindirir ve retry yönetimi gerektirir. |
| **Satır Bazlı Pessimistic Lock (`SELECT ... FOR UPDATE`) + `@Version` + DB `CHECK`** *(Seçilen)* | Yalnızca ilgili ilanın `listing_stocks` satırı kilitlenir (`PESSIMISTIC_WRITE`) | Farklı ilanlara gelen istekler birbirini hiç engellemez. Aynı ilana gelen istekler veritabanı düzeyinde deterministik olarak sıraya girer; ilk 3 alıcı (3×3=9t) **tek seferde** başarılı olur, kalan 7 alıcı güncel stokla anlamlı `INSUFFICIENT_QUANTITY` (409) alır. Çoklu uygulama örneğinde de güvenlidir. |

---

## 3. Üç Katmanlı Savunma Mimarisi

1. **Birincil Koruma — Pessimistic Write Lock (`ListingStockRepository.findByListingIdForUpdate`):**
   - `@Lock(LockModeType.PESSIMISTIC_WRITE)` ve `jakarta.persistence.lock.timeout = 3000` (3 sn).
   - Stok miktarını etkileyen **her** işlem (`create`, `accept`, `reject`, `cancel`, `expireSingle`, `markConverted`, `changeTotal`, `revertSale`) önce `listing_stocks` satırını kilitler.
   - `listings` tablosu yerine ayrı `listing_stocks` tablosunun kilitlenmesi hem **SRP** sağlar hem de ilan içeriğini okuyan/güncelleyen işlemlerle kilit çakışmasını azaltır.
2. **İkincil Koruma — Optimistic Lock (`@Version`):**
   - `ListingStock.version` ve `Reservation.version` alanları, kilit alınmadan yapılabilecek olası güncelleme çakışmalarını yakalar (`GlobalExceptionHandler` → 409 `CONCURRENT_MODIFICATION`).
3. **Son Savunma Hattı — Veritabanı Kısıtları (`V4_01__init_stock_reservation.sql`):**
   - `CHECK (reserved_ton >= 0 AND sold_ton >= 0)`
   - `CHECK (reserved_ton + sold_ton <= total_ton)`
   - `UNIQUE INDEX ux_active_reservation ON reservations(listing_id, buyer_id) WHERE status IN ('PENDING','ACCEPTED')` (aynı alıcının aynı ilana paralel iki aktif rezervasyon açmasını veritabanı seviyesinde de engeller).

---

## 4. Kilit Sırası, Deadlock Önleme ve Süre Dolma İzolasyonu

- **Tekil Kilit Sırası:** Her akış tek bir `listing_stocks` satırını (`listing_id`) kilitler; birden fazla ilan satırı aynı transaction içinde kilitlenmediği için döngüsel bekleme (deadlock) oluşmaz.
- **Süre Dolma (`ReservationExpiryScheduler`):** Süresi dolan kayıtların ID listesi okunduktan sonra her rezervasyon `ReservationExpiryService.expireSingle(id)` üzerinden `@Transactional(propagation = Propagation.REQUIRES_NEW)` ile **bağımsız bir transaction** içinde işlenir. Bir kayıtta hata/kilit zaman aşımı olursa diğer süresi dolan kayıtların serbest bırakılması engellenmez.
- **Yarış Koruması:** `accept`, `cancel`, `markConverted` ve `expireSingle` işlemlerinin tamamı önce ilgili `listing_stocks` satırını kilitler, sonra rezervasyon durumunu ve `expiresAt` zamanını kontrol eder. Böylece süresi tam dolmak üzereyken gelen bir `accept` ile `expireSingle` çakışamaz; biri diğerini görür.

---

## 5. Doğrulama ve Test Kanıtı

Eşzamanlılık çözümü gerçek PostgreSQL 16 (Testcontainers) üzerinde [`ReservationConcurrencyIT`](../../backend/src/test/java/com/surplusloop/reservation/ReservationConcurrencyIT.java) ile doğrulanır:

| Test Metodu | Senaryo | Beklenen Sonuç |
|---|---|---|
| `tenBuyersRequestThreeTonsEachFromTenTonStock` | 10.000 ton stok; `ExecutorService(10)` + `CountDownLatch(1)` ile 10 farklı alıcı aynı anda 3.000 ton ister | Tam **3** başarı, **7** × `409 INSUFFICIENT_QUANTITY`, `reserved = 9.000`, `available = 1.000` |
| `twoBuyersRequestSixTonsEachFromTenTonStockExactlyOneSucceeds` | 10.000 ton stok; 2 alıcı aynı anda 6.000 ton ister | Tam **1** başarı, **1** × `409 INSUFFICIENT_QUANTITY`, `reserved = 6.000`, `available = 4.000` |
| `concurrentCancelAndNewReservationPreserveExactStockConsistency` | 5.000 tonluk stokta 2.000 tonluk rezervasyon iptal edilirken başka alıcı aynı anda 4.000 ton ister | Kilit sırasından bağımsız olarak `stock.reservedTon == SUM(aktif rezervasyonlar)` ve `available >= 0` |
| `StockServiceIT#databaseCheckConstraintRejectsOversell` | Doğrudan SQL ile `reserved_ton + sold_ton > total_ton` yazma denemesi | PostgreSQL `chk_stock_not_oversold` → `DataIntegrityViolationException` |

> Not: Lokal ortamda `./mvnw -Dtest=ReservationConcurrencyIT verify` çalıştırıldıktan sonra gerçek konsol çıktısı `docs/test-report/emircan.md` ve sunum slaytlarına eklenir.
