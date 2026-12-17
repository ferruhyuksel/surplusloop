# Modül Gereksinimleri: İlan (`listing`)

- **Sahip:** Seyyidziya
- **Backend Paketi:** `com.surplusloop.listing` (`contracts.listing`)
- **Frontend Klasörü:** `frontend/src/features/listing`
- **Tablolar:** `listings`, `listing_photos`, `listing_documents` (miktar `listing_stocks` tablosunda Emircan'dadır)

## 1. Fonksiyonel Gereksinimler

### FR-LST-01 — Yapılandırılmış İlan Oluşturma ve Düzenleme
- **Öncelik:** Must
- **Ön koşul:** Kullanıcı `SELLER` rolüne sahip ve giriş yapmış olmalı.
- **Ana akış:** Satıcı başlık, açıklama, nervürlü demir spesifikasyonu (`diameterMm`, `steelGrade`, `lengthType`, `avgLengthM`, `materialCondition`, `hasMillCertificate`), toplam miktar (`totalQuantityTon`), minimum sipariş (`minOrderTon`), birim fiyat (`unitPriceTry`), konum (`city`, `district`, `addressLine`) ve sahiplik beyanı (`ownershipDeclared`) ile ilan taslağı (`DRAFT`) oluşturur. Sistem aynı transaction içinde `StockService.initialize(id, totalQuantityTon)` çağırarak stok kaydını oluşturur.
- **Alternatif / Hata akışı:**
  - Geçersiz çap / negatif fiyat / `CUT_PIECES` için ortalama boyun `0.5–12` m dışında olması → `400 VALIDATION_ERROR`.
  - `PUBLISHED` ilanda çap veya çelik sınıfı değiştirilmeye çalışılırsa → `409 INVALID_STATE_TRANSITION`.
  - Toplam miktar `reserved + sold` altına çekilmeye çalışılırsa → `409 TOTAL_BELOW_COMMITTED`.
  - Başkasının ilanını düzenleme girişimi → `403 FORBIDDEN`.
- **Kabul kriteri:** İlan `DRAFT` olarak oluşur, `status_history` kaydı atılır ve `listing_stocks` satırı birebir `totalQuantityTon` ile açılır.

### FR-LST-02 — Fotoğraf ve Belge Ekleme
- **Öncelik:** Must
- **Ön koşul:** İlan sahibi giriş yapmış olmalı.
- **Ana akış:** Satıcı ilana en fazla 8 adet fotoğraf (`image/jpeg`, `image/png`) ve belge PDF'i (`MILL_CERTIFICATE`, `OWNERSHIP_PROOF`, `OTHER`) yükler. Dosya saklama ve magic bytes doğrulaması `FileStorageService` üzerinden yapılır.
- **Hata akışı:**
  - 9. fotoğraf ekleme girişimi → `409 MAX_PHOTOS_EXCEEDED`.
  - Desteklenmeyen dosya tipi veya >5 MB → `400`.
  - Başkasının ilanına yükleme/silme → `403`.
- **Kabul kriteri:** Fotoğraflar `sort_order` ile döner; ilk fotoğraf `coverPhotoFileId` olarak kullanılır.

### FR-LST-03 — Taslak Yayınlama
- **Öncelik:** Must
- **Ana akış:** Satıcı `POST /api/listings/{id}/publish` çağırır. Ön şartlar sağlandığında `lifecycle = PUBLISHED`, `publishedAt = now()` olur, `AuditService.record` çağrılır ve `ListingPublishedEvent` yayınlanır.
- **Ön şartlar (eksikte `409`):**
  - Başlık, spesifikasyon, fiyat ve şehir dolu olmalı.
  - `ownershipDeclared == true` olmalı.
  - En az 1 fotoğraf yüklü olmalı.
  - `minOrderTon <= stock.totalTon` olmalı.
- **Kabul kriteri:** Yayın sonrası `displayStatus` değeri `AVAILABLE` olur ve `ListingPublishedEvent` tetiklenir.

### FR-LST-04 — Durum Gösterimi (`displayStatus`)
- **Öncelik:** Must
- **Kural (`ListingStatusResolver`, öncelik sırası):**
  1. `lifecycle == DRAFT` → `DRAFT`
  2. `lifecycle == WITHDRAWN` → `WITHDRAWN`
  3. `lifecycle == CLOSED` veya `sold == total` → `SOLD`
  4. `available == 0` ve `reserved > 0` → `RESERVED`
  5. Diğer tüm durumlar → `AVAILABLE`
- **Kabul kriteri:** `ListingSoldOutEvent` alındığında ilan `CLOSED` olur ve `displayStatus = SOLD` döner.

### FR-LST-05 — Geri Çekme ve Yeniden Yayınlama
- **Öncelik:** Should
- **Ana akış:**
  - `withdraw`: Yalnızca `PUBLISHED` ve `stock.reservedTon == 0` ise `WITHDRAWN` olur; `ListingWithdrawnEvent` yayınlanır. Aktif rezervasyon varsa `409 HAS_ACTIVE_RESERVATIONS`.
  - `republish`: Yalnızca `WITHDRAWN` ve `stock.availableTon > 0` ise `PUBLISHED` olur.
- **Kabul kriteri:** Geri çekilmiş ilanı sahip ve `ADMIN` dışında kimse göremez (`404`).

## 2. Validasyon Tablosu

| Alan | Kural | Hata Kodu |
|---|---|---|
| `title` | Boş olamaz, 3–120 karakter | `400` |
| `diameterMm` | `8, 10, 12, 14, 16, 18, 20, 22, 25, 28, 32` (`@ValidDiameter`) | `400` |
| `steelGrade` | `B420C`, `B500C` | `400` |
| `lengthType` | `STANDARD_12M`, `CUT_PIECES` | `400` |
| `avgLengthM` | `CUT_PIECES` ise `0.50–12.00` zorunlu | `400` |
| `materialCondition` | `NEW_UNUSED`, `SURPLUS_CLEAN`, `LIGHT_SURFACE_RUST`, `BENT_OR_CUT` | `400` |
| `totalQuantityTon` | `> 0` ve `<= 1000` (scale 3) | `400` |
| `minOrderTon` | `> 0` (yayında `<= totalQuantityTon`) | `400` / `409` |
| `unitPriceTry` | `> 0` (scale 2) | `400` |
| `city`, `district` | Boş olamaz, max 50 karakter | `400` |
