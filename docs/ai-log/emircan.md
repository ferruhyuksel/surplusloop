# AI Kullanım Kaydı — Emircan

## AI-emircan-01
- **Tarih:** 2026-12-17
- **Araç / Model:** Google Antigravity — Gemini
- **Amaç:** `stock/` ve `reservation/` backend modüllerinin yazılması (`ListingStock`, `StockServiceImpl`, `Reservation`, `ReservationRules`, `ReservationServiceImpl`, `ReservationLifecycleServiceImpl`, `ReservationExpiryScheduler`), stub'ların silinmesi ve `R__seed_30_emircan.sql`.
- **Prompt:** PLAN.md Bölüm 12.4, Ek A–D ve kurulum rehberi verilerek stok + rezervasyon modüllerinin hazırlanması.
- **Yanıt özeti:** `SELECT ... FOR UPDATE` kilitli stok repository'si, R1–R5 kuralları, `REQUIRES_NEW` ile süre dolma servisi, `MANDATORY` ile anlaşmaya dönüşüm ve Ek D uyumlu dev seed yazıldı; `StockServiceStub` ve `ReservationLifecycleServiceStub` silindi.
- **Kullanım:** `stock/` ve `reservation/` paketleri ile `R__seed_30_emircan.sql`.
- **Doğrulama:** PR #23 CI (`./mvnw -B verify`, Testcontainers PostgreSQL 16) yeşil geçti; `scripts/check-stubs.sh` ile Emircan stub'larının kalmadığı doğrulandı.
- **Sorun / sınırlama:** (1) `StockSnapshot` record'undaki `availableTon()` metot olduğu için `GET /api/stocks/{listingId}` yanıtına `StockResponse` DTO'su eklendi. (2) PR #23 incelemesinde `saveAndFlush` catch bloğunun tüm `DataIntegrityViolationException`'ları `DUPLICATE_ACTIVE_RESERVATION` olarak yakaladığı fark edildi → `AI-emircan-04` ile düzeltildi.
- **Ekran görüntüsü:** `screenshots/emircan/2026-12-17-01.png` *(eklenecek)*
- **Kod konumu:** `backend/src/main/java/com/surplusloop/stock/`, `backend/src/main/java/com/surplusloop/reservation/`, `backend/src/main/resources/db/dev-seed/R__seed_30_emircan.sql`

## AI-emircan-02
- **Tarih:** 2026-12-17
- **Araç / Model:** Google Antigravity — Gemini
- **Amaç:** `stock` ve `reservation` için unit, integration, concurrency, süre dolma ve lifecycle testleri (`TC-STK-01`–`08`, `TC-RSV-01`–`23`).
- **Prompt:** Bölüm 12.4-D ve 15.3 (400–499 ID aralığı) kurallarına göre test fixture ve test sınıflarının yazılması.
- **Yanıt özeti:** `reservation-fixture.sql`, `ListingStockTest`, `ReservationRulesTest`, `ReservationTest`, `ReservationServiceImplTest`, `StockServiceIT`, `ReservationControllerIT`, `ReservationConcurrencyIT`, `ReservationExpirySchedulerIT` ve `ReservationLifecycleIT` eklendi.
- **Doğrulama:** PR #23 GitHub Actions CI'da 31 test yeşil geçti (`ReservationConcurrencyIT` 10×3t ve 2×6t dahil).
- **Sorun / sınırlama:** İlk halinde concurrency testi tek koşuyordu; kabul kriteri olan 20 tekrar `AI-emircan-04`'te `@RepeatedTest(20)` ile eklendi.
- **Ekran görüntüsü:** `screenshots/emircan/2026-12-17-02.png` *(eklenecek)*
- **Kod konumu:** `backend/src/test/java/com/surplusloop/stock/`, `backend/src/test/java/com/surplusloop/reservation/`

## AI-emircan-03
- **Tarih:** 2026-12-17
- **Araç / Model:** Google Antigravity — Gemini
- **Amaç:** Frontend `features/reservation/` ekranları (`ReservePanel`, `MyReservationsPage`, `IncomingReservationsPage`, `CountdownBadge`, `ReasonDialog`) ve Emircan UML / tasarım dokümanları.
- **Prompt:** Ek E.2 prop sözleşmesine uygun rezervasyon arayüzü ve `concurrency.md` + `emircan-*.puml` dosyalarının hazırlanması.
- **Yanıt özeti:** Strict TypeScript + MUI v5 ile 409 çatışma yenilemeli `ReservePanel`, geri sayımlı alıcı/satıcı rezervasyon sayfaları, PlantUML dosyaları ve dokümanlar oluşturuldu.
- **Doğrulama:** PR #23 CI'da `npm ci && npm run lint --max-warnings 0 && npm run build` temiz geçti.
- **Sorun / sınırlama:** PlantUML dosyaları CI'da render edilmedi, IDE eklentisiyle görsel kontrol yapılacak.
- **Ekran görüntüsü:** `screenshots/emircan/2026-12-17-03.png` *(eklenecek)*
- **Kod konumu:** `frontend/src/features/reservation/`, `docs/uml/emircan-*.puml`, `docs/design/concurrency.md`

## AI-emircan-04
- **Tarih:** 2026-12-17
- **Araç / Model:** Google Antigravity — Gemini
- **Amaç:** PR #23 inceleme notu 1 düzeltmesi: `DataIntegrityViolationException` kısıt adı kontrolü (`ux_active_reservation`), 3 yeni birim testi, aynı alıcı paralel istek testi ve 20 tekrarlı concurrency koşumu.
- **Prompt:** Ferruh'un PR #23 sonrası düzeltme notu verilerek `ReservationServiceImpl.create`, testler ve `concurrency.md` güncellemesi.
- **Yanıt özeti:** `isViolationOf` ile Hibernate `ConstraintViolationException.getConstraintName()` kontrol edildi; `ux_active_reservation` dışındaki kısıt ihlalleri loglanıp yeniden fırlatılıyor. `TC-RSV-24..27` testleri ve `@RepeatedTest(20)` eklendi, dokümanlar sadeleştirildi.
- **Kullanım:** `ReservationServiceImpl.java`, `ReservationServiceImplTest.java`, `ReservationConcurrencyIT.java`, `concurrency.md`, `test-report/emircan.md`.
- **Doğrulama:** PR #30 CI (`./mvnw -B verify`, Run #50086845560) yeşil geçti (`TC-RSV-24..27` ve `TC-RSV-16` 20/20 tekrar dahil).
- **Sorun / sınırlama:** İlk taslakta AI'ın yazdığı geniş `catch (DataIntegrityViolationException)` bloğu CHECK ihlallerini gizliyordu; kod incelemesi (PR #23) sayesinde yakalandı.
- **Ekran görüntüsü:** *(eklenecek)*
- **Kod konumu:** `fix/emircan/duplicate-constraint-mapping` dalı
