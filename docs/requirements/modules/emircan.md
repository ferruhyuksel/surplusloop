# Modül Gereksinimleri — Emircan (`stock` & `reservation`)

> İlgili plan bölümleri: PLAN Bölüm 7.2, 7.3, 8.5, 10.2, 12.4, 16.1–16.2.

---

## 1. Kapsam

Bu doküman, SurplusLoop platformundaki **Stok Yönetimi (`stock`)** ve **Rezervasyon & Eşzamanlılık (`reservation`)** modüllerinin fonksiyonel (`FR-STK-01`, `FR-RSV-01`–`04`) ve fonksiyonel olmayan (`NFR-DATA-01`) gereksinimlerini detaylandırır.

---

## 2. Fonksiyonel Gereksinimler

### FR-STK-01 — Stok Miktarlarının Tutarlı Tutulması
- **Açıklama:** Her ilanın `total_ton`, `reserved_ton`, `sold_ton` değerleri ayrı bir `listing_stocks` tablosunda tutulur; müsait miktar (`available = total - reserved - sold`) bu alanlardan türetilir.
- **Ön koşul:** İlan `listing` modülü tarafından oluşturulurken `StockService.initialize(listingId, totalTon)` aynı transaction içinde çağrılır.
- **Ana akış:**
  1. `GET /api/stocks/{listingId}` ile herkes anlık stok özetini (`totalTon`, `reservedTon`, `soldTon`, `availableTon`) okuyabilir.
  2. Satıcı toplam miktarı güncellediğinde `StockService.changeTotal` satırı kilitler ve `newTotal >= reserved + sold` ise günceller.
  3. Anlaşma onayında `ReservationLifecycleService.markConverted` (`Propagation.MANDATORY`) rezerve miktarı satılana aktarır; `sold == total` olursa `ListingSoldOutEvent` yayınlar.
  4. Onaylanmış anlaşma iptal edildiğinde `StockService.revertSale` satılan miktarı geri düşer.
- **Hata akışı:**
  - `newTotal < reserved + sold` → `409 TOTAL_BELOW_COMMITTED`.
  - Geçersiz/sıfır altı veya `> 1000` ton → `400 VALIDATION_ERROR`.
  - Olmayan `listingId` → `404 NOT_FOUND`.
- **Kabul kriteri:** Hiçbir senaryoda `reserved + sold > total` veya negatif değer oluşmaz (`TC-STK-01`–`08`).

### FR-RSV-01 — Miktar Aralığında Rezervasyon Oluşturma
- **Açıklama:** Alıcı (`BUYER`), `PUBLISHED` durumundaki bir ilandan `minOrderTon <= q <= availableTon` aralığında miktar rezerve eder.
- **Ön koşul:** Kullanıcı giriş yapmış, `BUYER` rolüne sahip ve hesabı `ACTIVE` durumda olmalıdır.
- **Ana akış:**
  1. Alıcı `POST /api/listings/{listingId}/reservations` isteğini `{ quantityTon, buyerNote }` ile gönderir.
  2. Sistem `listing_stocks` satırını `SELECT ... FOR UPDATE` ile kilitler.
  3. R1–R5 kuralları doğrulanır, `reserved_ton += quantityTon` güncellenir, `PENDING` statülü rezervasyon `expiresAt = now + 24 saat` ile kaydedilir.
  4. `AuditService.record` ile `status_history` kaydı yazılır, `ReservationCreatedEvent` yayınlanır.
- **Hata akışı:**
  - R1 kendi ilanı → `403 OWN_LISTING`.
  - R5 askıdaki hesap → `403 ACCOUNT_SUSPENDED`.
  - R3 ilan `PUBLISHED` değil → `409 LISTING_NOT_AVAILABLE`.
  - R4 aynı alıcı + aynı ilanda aktif rezervasyon var → `409 DUPLICATE_ACTIVE_RESERVATION`.
  - R2 `q < minOrder` → `409 BELOW_MIN_ORDER`; `q > available` → `409 INSUFFICIENT_QUANTITY`.
- **Kabul kriteri:** Başarılı istek `201 Created` döner, stok ve audit kayıtları aynı transaction'da oluşur (`TC-RSV-01`–`12`).

### FR-RSV-02 — Eşzamanlı Çift Rezervasyonun Engellenmesi
- **Açıklama:** Aynı ilana eşzamanlı gelen rezervasyon talepleri satır kilidi ile serileştirilir; aynı tonaj birden fazla alıcıya ayrılamaz.
- **Ana akış:** İkinci istek ilk transaction commit/rollback olana kadar `SELECT ... FOR UPDATE` üzerinde bekler (3000 ms timeout), ardından güncel `availableTon` değeriyle kontrol edilir.
- **Kabul kriteri:** 10 tonluk ilana 10 paralel 3 tonluk istekte tam 3 başarı, 7 × `409 INSUFFICIENT_QUANTITY`, `reserved = 9.000`, `available = 1.000` (`TC-RSV-16`–`18`).

### FR-RSV-03 — Rezervasyon Kabul, Ret ve İptal
- **Açıklama:** Satıcı gelen `PENDING` rezervasyonu kabul veya gerekçeyle reddedebilir; alıcı `PENDING`/`ACCEPTED`, satıcı ise `ACCEPTED` rezervasyonu iptal edebilir.
- **Ana akış:**
  1. `accept`: `PENDING` ve süresi dolmamış ise `ACCEPTED` olur, `expiresAt = now + 72 saat` yenilenir (`ReservationAcceptedEvent`).
  2. `reject`: `reason` zorunlu; satır kilitlenir, durum `REJECTED` olur, `stock.release(q)` çalışır (`ReservationRejectedEvent`).
  3. `cancel`: yetkili tarafça çağrılır; satır kilitlenir, durum `CANCELLED` olur, `stock.release(q)` çalışır (`ReservationCancelledEvent`).
- **Hata akışı:** Taraf olmayan kullanıcı → `403`; geçersiz durum geçişi → `409 INVALID_STATE_TRANSITION`; süresi dolmuş `PENDING` kabulü → `409 RESERVATION_EXPIRED`; gerekçesiz ret → `400 VALIDATION_ERROR`.
- **Kabul kriteri:** Ret ve iptal sonrası ayrılan miktar anında `availableTon`'a döner (`TC-RSV-05`–`15`).

### FR-RSV-04 — Süresi Dolmuş Rezervasyonların Otomatik Düşürülmesi
- **Açıklama:** Zamanlayıcı (`ReservationExpiryScheduler`) süresi geçen `PENDING` ve `ACCEPTED` rezervasyonları `EXPIRED` durumuna çeker ve stoğu serbest bırakır.
- **Ana akış:** Süresi geçen her rezervasyon ayrı `REQUIRES_NEW` transaction'da işlenir; aktör `SYSTEM` (`actor_user_id = NULL`) olarak `status_history`'ye yazılır ve `ReservationExpiredEvent` yayınlanır.
- **Kabul kriteri:** Süresi dolan kayıtlar `EXPIRED` olur, stok iade edilir, süresi dolmayanlar etkilenmez (`TC-RSV-19`–`20`).

---

## 3. Validasyon ve Hata Kodu Özeti

| Alan / Kural | Kısıt | HTTP | Hata Kodu |
|---|---|---|---|
| `quantityTon` | Zorunlu, `0.001..1000.000`, en fazla 3 ondalık | 400 | `VALIDATION_ERROR` |
| `buyerNote` / `reason` | En fazla 500 karakter (`reject.reason` zorunlu) | 400 | `VALIDATION_ERROR` |
| R1 — Kendi ilanı | `buyerId != listing.sellerId` | 403 | `OWN_LISTING` |
| R5 — Askıdaki hesap | `userQuery.isActive(userId) == true` | 403 | `ACCOUNT_SUSPENDED` |
| R2 — Min sipariş | `quantityTon >= listing.minOrderTon` | 409 | `BELOW_MIN_ORDER` |
| R2 — Müsait stok | `quantityTon <= stock.availableTon()` | 409 | `INSUFFICIENT_QUANTITY` |
| R3 — Yayın durumu | `listing.lifecycle == PUBLISHED` | 409 | `LISTING_NOT_AVAILABLE` |
| R4 — Tek aktif kayıt | `(listingId, buyerId)` için tek `PENDING`/`ACCEPTED` | 409 | `DUPLICATE_ACTIVE_RESERVATION` |
| Toplam azaltma | `newTotal >= reserved + sold` | 409 | `TOTAL_BELOW_COMMITTED` |
| Geçersiz durum geçişi | Durum makinesi kuralları | 409 | `INVALID_STATE_TRANSITION` |
| Süre dolmuş `PENDING` kabulü | `now < expiresAt` | 409 | `RESERVATION_EXPIRED` |
| Anlaşma dönüşümü | Durum `ACCEPTED` ve süresi dolmamış | 409 | `RESERVATION_NOT_ACCEPTED` |
