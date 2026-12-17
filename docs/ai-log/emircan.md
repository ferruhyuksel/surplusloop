# AI Kullanım Kaydı — Emircan

> Kural (PLAN Bölüm 18): Her AI kullanımı aynı gün kaydedilir; ilgili kod bloklarının üstüne `// AI-assisted: docs/ai-log/emircan.md#AI-emircan-NN` yorumu eklenir. Kişisel veya gizli veri paylaşılmaz.

## AI-emircan-01
- **Tarih:** 2026-12-17
- **Araç / Model:** Google Antigravity — Gemini
- **Amaç:** `stock/` ve `reservation/` backend modüllerinin gerçek implementasyonu (`ListingStock`, `ListingStockRepository`, `StockServiceImpl`, `StockController`, `Reservation`, `ReservationRules`, `ReservationServiceImpl`, `ReservationLifecycleServiceImpl`, `ReservationExpiryScheduler`, `ReservationExpiryService`, `ReservationController`) ve `R__seed_30_emircan.sql`
- **Prompt:** "kral emir can ben onun görevlerini yapacaz şimdi" (+ `docs/PLAN.md` ve kurulum rehberi bağlamı)
- **Yanıt özeti:** `V4_01__init_stock_reservation.sql` ve `contracts/` sözleşmelerine uyumlu şekilde karamsar kilitli (`SELECT ... FOR UPDATE`) stok ve rezervasyon modülleri yazıldı; `StockServiceStub` ve `ReservationLifecycleServiceStub` kaldırıldı; Ek D.2/D.3/D.6 ile uyumlu dev seed oluşturuldu.
- **Kullanım:** `stock/` ve `reservation/` paketleri ile dev seed dosyası oluşturuldu.
- **Doğrulama:** Sadece `contracts/` import kuralı, `V4_01` kolon/CHECK eşleşmesi, `Propagation.MANDATORY`/`REQUIRES_NEW` kullanımı ve Ek D ID tutarlılığı tek tek incelendi; lokal ortamda `./mvnw verify` ile çalıştırılacak.
- **Sorun / sınırlama:** `contracts.stock.StockSnapshot` record'unda `availableTon()` bir metot olduğu için Jackson varsayılan olarak JSON alanı üretmeyebilir; `GET /api/stocks/{listingId}` için `StockResponse` DTO'su eklendi ve frontend'de savunmacı hesaplama konuldu.
- **Ekran görüntüsü:** `screenshots/emircan/2026-12-17-01.png` *(eklenecek)*
- **Kod konumu:** `backend/src/main/java/com/surplusloop/stock/`, `backend/src/main/java/com/surplusloop/reservation/`, `backend/src/main/resources/db/dev-seed/R__seed_30_emircan.sql`

## AI-emircan-02
- **Tarih:** 2026-12-17
- **Araç / Model:** Google Antigravity — Gemini
- **Amaç:** Birim, entegrasyon, eşzamanlılık (`ReservationConcurrencyIT`), süre dolma (`ReservationExpirySchedulerIT`) ve yaşam döngüsü (`ReservationLifecycleIT`) test paketi (`TC-STK-01`–`08`, `TC-RSV-01`–`23`)
- **Prompt:** Bölüm 12.4-D ve 15.3 kurallarına uygun olarak 400–499 fixture aralığıyla en az 20 testin hazırlanması.
- **Yanıt özeti:** 10 paralel alıcı (410–419) × 3 ton ve 2 paralel alıcı × 6 ton dahil 28 test metodu, `reservation-fixture.sql` ve `docs/test-report/emircan.md` oluşturuldu.
- **Kullanım:** `backend/src/test/java/com/surplusloop/stock/` ve `reservation/` test sınıfları eklendi.
- **Doğrulama:** Her thread'de `SecurityContextHolder` izole edilip `finally` bloğunda temizlendi; `AbstractIntegrationTest` singleton PostgreSQL container yapısına uyuldu. Lokal `./mvnw verify` ile doğrulanacak.
- **Sorun / sınırlama:** Bu makinede JDK 21 ve Docker kurulu olmadığı için Testcontainers koşumu kurulum sonrası yapılmalıdır.
- **Ekran görüntüsü:** `screenshots/emircan/2026-12-17-02.png` *(eklenecek)*
- **Kod konumu:** `backend/src/test/java/com/surplusloop/stock/`, `backend/src/test/java/com/surplusloop/reservation/`, `backend/src/test/resources/sql/emircan/reservation-fixture.sql`

## AI-emircan-03
- **Tarih:** 2026-12-17
- **Araç / Model:** Google Antigravity — Gemini
- **Amaç:** Frontend `features/reservation/` modülü (`ReservePanel`, `MyReservationsPage`, `IncomingReservationsPage`, `CountdownBadge`, `ReasonDialog`, `api.ts`, `mocks.ts`, `types.ts`, `routes.tsx`) ve UML/dokümanlar
- **Prompt:** Ek E.2 sözleşmesini koruyarak 409 çatışma yenilemeli `ReservePanel`, geri sayımlı rezervasyon ekranları ve PlantUML/tasarım dokümanlarının hazırlanması.
- **Yanıt özeti:** `any` kullanmadan strict TypeScript + MUI v5 arayüzü, mock modu desteği, PlantUML diyagramları (`emircan-*.puml`) ve `docs/design/concurrency.md` oluşturuldu.
- **Kullanım:** `frontend/src/features/reservation/` dosyaları ve `docs/` altındaki Emircan dokümanları güncellendi.
- **Doğrulama:** `ReservePanel` props imzası (`{ listing: ListingDetail; onReserved?: () => void }`), `useAuth` import yolu ve `STATUS_LABELS` anahtarları kontrol edildi. Node 20 kurulumu sonrası `npm run lint && npm run build` çalıştırılacak.
- **Sorun / sınırlama:** Node.js kurulu olmadığı için `tsc -b` ve `eslint` lokalde kurulum sonrasında çalıştırılacaktır.
- **Ekran görüntüsü:** `screenshots/emircan/2026-12-17-03.png` *(eklenecek)*
- **Kod konumu:** `frontend/src/features/reservation/`, `docs/uml/emircan-*.puml`, `docs/design/concurrency.md`
