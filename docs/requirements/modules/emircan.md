# Modül Gereksinimleri — Emircan (`stock` & `reservation`)

> İlgili plan bölümleri: PLAN 7.2, 7.3, 8.5, 10.2, 12.4, 16.1–16.2.

## 1. Kapsam

Stok yönetimi (`stock/`) ve rezervasyon akışı (`reservation/`) için fonksiyonel (`FR-STK-01`, `FR-RSV-01`–`04`) ve veri bütünlüğü (`NFR-DATA-01`) gereksinimleri.

## 2. Fonksiyonel gereksinimler

### FR-STK-01 — Stok miktarlarının tutarlı tutulması
- **Açıklama:** Her ilanın `total_ton`, `reserved_ton`, `sold_ton` değerleri `listing_stocks` tablosunda tutulur; müsait miktar `total - reserved - sold` olarak hesaplanır.
- **Ön koşul:** İlan açılırken `listing` modülü aynı transaction içinde `StockService.initialize(listingId, totalTon)` çağırır.
- **Ana akış:**
  1. `GET /api/stocks/{listingId}` ile herkes güncel stok bilgisini görür.
  2. Satıcı toplam miktarı değiştirdiğinde `StockService.changeTotal` satırı kilitleyip `newTotal >= reserved + sold` kontrolü yapar.
  3. Anlaşma onaylandığında `ReservationLifecycleService.markConverted` (`MANDATORY`) rezerve miktarı satılana geçirir; `sold == total` olursa `ListingSoldOutEvent` yayınlar.
  4. Onaylı anlaşma iptal edilirse `StockService.revertSale` satılan miktarı geri düşer.
- **Hata akışı:** `newTotal < reserved + sold` → `409 TOTAL_BELOW_COMMITTED`; `<= 0` veya `> 1000` ton → `400 VALIDATION_ERROR`; olmayan ilan → `404 NOT_FOUND`.
- **Kabul kriteri:** Hiçbir durumda `reserved + sold > total` veya negatif miktar oluşmaz (`TC-STK-01`–`08`).

### FR-RSV-01 — Rezervasyon oluşturma
- **Açıklama:** `BUYER` rolündeki aktif kullanıcı, `PUBLISHED` ilandan `minOrderTon <= q <= availableTon` aralığında miktar rezerve eder.
- **Ana akış:**
  1. `POST /api/listings/{listingId}/reservations` isteği gelir (`quantityTon`, `buyerNote`).
  2. `listing_stocks` satırı `SELECT ... FOR UPDATE` ile kilitlenir.
  3. R1–R5 kuralları kontrol edilir, `reserved_ton += quantityTon` güncellenir, `PENDING` rezervasyon `expiresAt = now + 24 saat` ile kaydedilir.
  4. `AuditService.record` ile geçmiş yazılır, `ReservationCreatedEvent` yayınlanır.
- **Hata akışı:** Kendi ilanı → `403 OWN_LISTING`; askıdaki hesap → `403 ACCOUNT_SUSPENDED`; `PUBLISHED` değil → `409 LISTING_NOT_AVAILABLE`; aynı ilanda aktif rezervasyon var → `409 DUPLICATE_ACTIVE_RESERVATION`; min sipariş altı → `409 BELOW_MIN_ORDER`; müsait yetersiz → `409 INSUFFICIENT_QUANTITY`.
- **Kabul kriteri:** Başarılı istek `201 Created` döner; stok ve audit kaydı aynı transaction'da oluşur (`TC-RSV-01`–`12`, `TC-RSV-24`–`26`).

### FR-RSV-02 — Eşzamanlı çift rezervasyon engeli
- **Açıklama:** Aynı ilana aynı anda gelen talepler veritabanı satır kilidiyle sıraya girer, aynı miktar iki alıcıya ayrılamaz.
- **Kabul kriteri:** 10 tonluk ilana 10 paralel 3 tonluk istekte tam 3 başarı, 7 × `409 INSUFFICIENT_QUANTITY`, `reserved = 9.000`, `available = 1.000` — 20 kez üst üste yeşil (`TC-RSV-16`–`18`, `TC-RSV-27`).

### FR-RSV-03 — Kabul, ret ve iptal
- **Açıklama:** İlan sahibi `PENDING` talebi kabul veya gerekçeyle reddedebilir; alıcı `PENDING`/`ACCEPTED`, satıcı ise `ACCEPTED` rezervasyonu iptal edebilir.
- **Ana akış:**
  - `accept`: `PENDING` ve süresi geçmemişse `ACCEPTED` olur, süre `+72 saat` uzar (`ReservationAcceptedEvent`).
  - `reject`: `reason` zorunlu; satır kilitlenir, durum `REJECTED`, `stock.release(q)` çağrılır (`ReservationRejectedEvent`).
  - `cancel`: yetkili taraf çağırır; satır kilitlenir, durum `CANCELLED`, `stock.release(q)` çağrılır (`ReservationCancelledEvent`).
- **Hata akışı:** Yetkisiz kullanıcı → `403`; geçersiz geçiş → `409 INVALID_STATE_TRANSITION`; süresi geçmiş `PENDING` kabulü → `409 RESERVATION_EXPIRED`; boş ret gerekçesi → `400 VALIDATION_ERROR`.
- **Kabul kriteri:** Ret ve iptal sonrası ayrılan miktar anında `availableTon`'a döner (`TC-RSV-05`–`15`).

### FR-RSV-04 — Süre dolma
- **Açıklama:** `ReservationExpiryScheduler` süresi geçen `PENDING` ve `ACCEPTED` rezervasyonları ayrı transaction'larda `EXPIRED` yapar, stoğu iade eder, `SYSTEM` aktörüyle audit kaydı yazar ve `ReservationExpiredEvent` yayınlar.
- **Kabul kriteri:** Süresi dolanlar düşer, dolmayanlar etkilenmez (`TC-RSV-19`–`20`).

## 3. Validasyon ve hata kodları

| Alan / Kural | Kısıt | HTTP | Kod |
|---|---|---|---|
| `quantityTon` | Zorunlu, `0.001..1000.000`, max 3 ondalık | 400 | `VALIDATION_ERROR` |
| `buyerNote` / `reason` | Max 500 karakter (`reject.reason` zorunlu) | 400 | `VALIDATION_ERROR` |
| R1 — Kendi ilanı | `buyerId != listing.sellerId` | 403 | `OWN_LISTING` |
| R5 — Askıdaki hesap | `userQuery.isActive(userId)` | 403 | `ACCOUNT_SUSPENDED` |
| R2 — Min sipariş | `quantityTon >= minOrderTon` | 409 | `BELOW_MIN_ORDER` |
| R2 — Müsait stok | `quantityTon <= availableTon` | 409 | `INSUFFICIENT_QUANTITY` |
| R3 — İlan durumu | `lifecycle == PUBLISHED` | 409 | `LISTING_NOT_AVAILABLE` |
| R4 / `ux_active_reservation` | Aynı alıcı + ilan için tek aktif kayıt | 409 | `DUPLICATE_ACTIVE_RESERVATION` |
| Toplam azaltma | `newTotal >= reserved + sold` | 409 | `TOTAL_BELOW_COMMITTED` |
| Durum geçişi | Geçersiz geçiş | 409 | `INVALID_STATE_TRANSITION` |
| Süre geçmiş `PENDING` | `now < expiresAt` | 409 | `RESERVATION_EXPIRED` |
| Anlaşma dönüşümü | `ACCEPTED` ve süresi dolmamış | 409 | `RESERVATION_NOT_ACCEPTED` |
