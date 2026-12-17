# AI Kullanım Kaydı — Seyyidziya

> Kural: Her AI kullanımı aynı gün kaydedilir; ilgili kod bloğunun üstüne `// AI-assisted: docs/ai-log/seyyidziya.md#AI-seyyidziya-NN` yorumu eklenir. Kişisel/gizli veri girilmez.

## AI-seyyidziya-01
- **Tarih:** 2026-12-17
- **Araç / Model:** Gemini — *(arayüzde görünen tam sürüm adını ekle)*
- **Amaç:** Gün 1 hazırlık paketi (dev seed SQL, PlantUML diyagramları, State deseni ve modül gereksinim dokümanı)
- **Prompt:** "bu md dosyasini detayli incele ve seyidziyaya dusen gorevleri ve yapalim — tamam adim adim baslayalim"
- **Yanıt özeti:** Ek A.2, Ek B.4, Ek D.2 ve Bölüm 7.1/10/12.6 kurallarına uyumlu seed SQL, sınıf/state/sequence PlantUML diyagramları ve dokümanlar oluşturuldu.
- **Kullanım:** Taslak dosyalar oluşturuldu; repoya eklemeden önce gözden geçirilecek.
- **Doğrulama:** Ek D.2 ID eşleşmeleri (`1001–1011`, `9001–9011`), `ON CONFLICT DO NOTHING` ve `setval(..., 10000)` kontrol edildi.
- **Sorun / sınırlama:** İlk taslakta fotoğraf byte boyutları tahminiydi; gerçek görsellerle güncellendi.
- **Ekran görüntüsü:** `screenshots/seyyidziya/2026-12-17-01.png` *(eklenecek)*
- **Kod konumu:** `backend/src/main/resources/db/dev-seed/R__seed_20_seyyidziya.sql`, `docs/uml/seyyidziya-*.puml`

## AI-seyyidziya-02
- **Tarih:** 2026-12-17
- **Araç / Model:** Gemini (görsel üretim)
- **Amaç:** Demo seed ilanları (`1001–1011`) için 4 örnek inşaat demiri fotoğrafı üretmek
- **Prompt:** Temiz şantiye fazlası, yeni depo stoku, kalın çap dış saha demiri ve hafif paslı kesilmiş demir için 4 fotoğraf istemi.
- **Yanıt özeti:** `rebar-1.jpg`–`rebar-4.jpg` üretildi ve `backend/uploads/seed/` altına eklendi.
- **Kullanım:** Geliştirme ortamında kırık görsel olmaması için demo amaçlı kullanıldı.
- **Doğrulama:** `size_bytes` ve `storage_path` değerleri SQL ile birebir eşleştirildi.
- **Sorun / sınırlama:** Sentetik demo görsellerdir; sunumda belirtilmelidir.
- **Ekran görüntüsü:** `screenshots/seyyidziya/2026-12-17-02.png` *(eklenecek)*
- **Kod konumu:** `backend/uploads/seed/rebar-1.jpg` … `rebar-4.jpg`

## AI-seyyidziya-03
- **Tarih:** 2026-12-17
- **Araç / Model:** Gemini — *(arayüzde görünen tam sürüm adını ekle)*
- **Amaç:** Backend `listing/` modülü (State deseni, entity, resolver, repository, DTO, validasyon, controller, service, listener, query impl) ve 20 birim/entegrasyon testi
- **Prompt:** "tamam tum adimlari en ince ayrintisina kadar yap ve bana rapor ver."
- **Yanıt özeti:** `EnumMap` tabanlı State deseni, `@ValidDiameter` doğrulaması, `ListingServiceImpl`, `ListingQueryServiceImpl`, `ListingSoldOutListener`, `listing-fixture.sql` (ID 200–299) ve `TC-LST-01`–`TC-LST-20` testleri oluşturuldu.
- **Kullanım:** Tüm katmanlar repo yapısına göre hazırlandı.
- **Doğrulama:** Statik kontrolle `contracts/` dışına import olmadığı ve lifecycle için `switch/if` zinciri bulunmadığı doğrulandı. `./mvnw verify` ile lokal doğrulama yapılacak.
- **Sorun / sınırlama:** Sandbox içinde proje reposu ve `pom.xml` olmadığı için Maven derlemesi ve Testcontainers çalıştırması lokal ortamda yapılmalıdır.
- **Ekran görüntüsü:** `screenshots/seyyidziya/2026-12-17-03.png` *(eklenecek)*
- **Kod konumu:** `backend/src/main/java/com/surplusloop/listing/`, `backend/src/test/java/com/surplusloop/listing/`

## AI-seyyidziya-04
- **Tarih:** 2026-12-17
- **Araç / Model:** Gemini — *(arayüzde görünen tam sürüm adını ekle)*
- **Amaç:** Frontend `features/listing/` modülü (form, detay, ilanlarım, `ListingCard`, `QuantityBar`, `SpecTable`, `PhotoUploader`, `api.ts`, `mocks.ts`, `routes.tsx`)
- **Prompt:** "tamam tum adimlari en ince ayrintisina kadar yap ve bana rapor ver."
- **Yanıt özeti:** Ek E.1/E.2 sözleşmesine birebir uyumlu, `any` içermeyen, Türkçe arayüzlü ve mock modu destekli React/TS bileşenleri oluşturuldu.
- **Kullanım:** Doğrudan `frontend/src/features/listing/` altına konulabilir.
- **Doğrulama:** `ListingCard` prop imzası ve `ListingDetail` alan adları Ek E ile karşılaştırıldı; `npm run lint && npm run build` lokal ortamda çalıştırılacak.
- **Sorun / sınırlama:** `ListingFormPage`'de `zodResolver` tip uyumu lokal TypeScript sürümüne göre kontrol edilmelidir.
- **Ekran görüntüsü:** `screenshots/seyyidziya/2026-12-17-04.png` *(eklenecek)*
- **Kod konumu:** `frontend/src/features/listing/`

## AI-seyyidziya-05
- **Tarih:** 2026-12-17
- **Araç / Model:** Gemini — *(arayüzde görünen tam sürüm adını ekle)*
- **Amaç:** PR #19 inceleme notları (`seyyidziya-pr19-duzeltmeler.md`) kapsamındaki 4 düzeltme ve `TC-LST-21`–`TC-LST-31` testlerinin eklenmesi
- **Prompt:** "bu md dosyayi detaylica incele ve yapalim"
- **Yanıt özeti:** `DraftState`/`PublishedState` editable alan güncellemeleri, `Listing.updateLocation` içinde `compareNullable` tabanlı `latitude`/`longitude` kontrolü, `photos`/`documents` durum kontrolü ve son fotoğraf koruması, `ListingServiceImpl` içinde `store()` öncesi durum kontrolü ile magic-bytes `contentType` doğrulaması (`UNSUPPORTED_FILE_TYPE`), `update()` için değişen alan bazlı audit kaydı, `TC-LST-21`–`TC-LST-31` testleri ve ilgili doküman/UML güncellemeleri hazırlandı.
- **Kullanım:** `fix/seyyidziya/listing-review-notes` dalında uygulandı.
- **Doğrulama:** Statik kontrol ve GitHub Actions CI (`backend` + `frontend`) ile doğrulanacak.
- **Sorun / sınırlama:** Frontend `ListingFormPage.tsx` üzerindeki `isClosed` guard'ı mevcut CI düzeltmelerini korumak için ayrı küçük değişiklik olarak uygulandı.
- **Ekran görüntüsü:** `screenshots/seyyidziya/2026-12-17-05.png` *(eklenecek)*
- **Kod konumu:** `backend/src/main/java/com/surplusloop/listing/`, `backend/src/test/java/com/surplusloop/listing/`, `docs/uml/seyyidziya-state-listing.puml`, `docs/design/patterns/state.md`
