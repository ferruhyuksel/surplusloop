# AI Kullanım Kaydı — Ferruh

## AI-ferruh-01
- **Tarih:** 2026-12-17
- **Araç / Model:** Claude Code (CLI) — Claude Opus 5.5
- **Amaç:** 1. Gün Kiti'nin iskeletini kurmak: PLAN.md Ek A–E'deki hazır kodun repoya yerleştirilmesi, Spring Boot / Vite iskeleti, CI, Docker Compose.
- **Prompt:** "SurplusLoop görev dağılımı md'yi oku ve oradaki Ferruh görevlerini yap" → kapsam olarak "önce 1. Gün Kiti" seçildi.
- **Yanıt özeti:** Ek A SQL'leri ve Ek B/C/E kodu plandan birebir kopyalandı; `common/` (exception'lar, ApiError, GlobalExceptionHandler, PageResponse, ClockConfig), `SecurityConfig`, `OpenApiConfig`, `DevHeaderAuthenticationFilter`, `CurrentUserProvider` impl, eksik stub'lar (User/Audit/File/Agreement/Commission), `AbstractIntegrationTest` + `ContextLoadsIT`, frontend iskeleti (router, AuthContext, DevUserSwitcher, ortak bileşenler, placeholder'lar) yazıldı.
- **Kullanım:** Kit dosyalarının tamamı (kendi yazacağım B–E bölümleri hariç).
- **Doğrulama:** `./mvnw verify` → `ContextLoadsIT` 6/6 yeşil (Testcontainers PostgreSQL 16); `npm run lint` + `npm run build` temiz; `dev` profiliyle gerçek PostgreSQL'e karşı açıldı: 5 migration uygulandı, kimliksiz istek 401 ApiError, `X-Dev-User-Id` ile istek kimlikli geçti, Swagger 200.
- **Sorun/sınırlama:** (1) Spring Boot 3.3.5'in getirdiği Testcontainers 1.19.8, Docker 29'a eski API (1.32) ile bağlanmaya çalıştı → `client version 1.32 is too old`; Testcontainers 1.21.4'e yükseltildi. (2) Ek C.3'teki filtre sayısal olmayan `X-Dev-User-Id`'de `NumberFormatException` → 500 verirdi; regex kontrolü eklendi. (3) `@Component` filtre Spring Boot tarafından servlet filtresi olarak da kaydediliyordu; `FilterRegistrationBean` ile kapatıldı.
- **Ekran görüntüsü:** screenshots/ferruh/2026-12-17-01.png *(eklenecek)*
- **Kod konumu:** kit commit'i (`chore(infra): 1. gün kiti`)

## AI-ferruh-02
- **Tarih:** 2026-12-17
- **Araç / Model:** Claude Code (CLI) — Claude Opus 5.5
- **Amaç:** Bölüm 12.1 B–E: dev seed, User/Company, JWT + AuthService (kilit dahil), kullanıcı/admin uçları, AuditServiceImpl + audit uç noktası, LocalFileStorageService (magic bytes), frontend auth/profil/admin sayfaları, StatusTimeline, testler, mimari/tasarım dokümanları ve UML.
- **Prompt:** "şimdi benim görevlerimi yap" (sonra: "md'ye göre devam edelim" — C# geçişinden vazgeçildi).
- **Yanıt özeti:** Üç stub (User/Audit/File) gerçek implementasyonla değiştirildi; 22 unit + 26 integration testi yazıldı; dört UML ve dokümanlar eklendi.
- **Kullanım:** Ferruh modüllerinin backend + frontend kodu, testler, `docs/design/*`, `docs/uml/ferruh-*`, `docs/requirements/modules/ferruh.md`, `docs/test-report/ferruh.md`.
- **Doğrulama:** `./mvnw verify` yeşil (Ferruh paketlerinde satır kapsamı %89,5); `npm run lint` + `npm run build` temiz; dev profili + gerçek PostgreSQL'de curl ile giriş, askıya alma (eski token 401), kayıt, CORS kontrol edildi.
- **Sorun/sınırlama:** (1) Ek C.4'teki test altyapısı ikinci IT sınıfında bağlantı hatası verdi → tekil container. (2) Admin aramada `null` parametre PostgreSQL'de 500 verdi; testle bulundu, düzeltildi. (3) Mockito `anyLong()` null id ile eşleşmedi → `any()`. (4) PlantUML diyagramları render edilerek doğrulanamadı — IDE eklentisiyle açıp kontrol edilmeli.
- **Ekran görüntüsü:** screenshots/ferruh/2026-12-17-02.png *(eklenecek)*
- **Kod konumu:** `feature/ferruh/auth-user`, `feature/ferruh/audit-file`, `feature/ferruh/frontend-auth`, `docs/ferruh/architecture` dalları

## AI-ferruh-03
- **Tarih:** 2026-12-17
- **Araç / Model:** Claude Code (CLI) — Claude Opus 5.5
- **Amaç:** Başkasını beklemeden yapılabilecek Sprint 3 işleri: README v1, temiz kurulum testi, ekip kurulum rehberi, stub kontrol betiği, ortak dosya yükleme yardımcısı.
- **Prompt:** "birilerini beklemeden yapabileceğim işler varsa onları yapalım"
- **Yanıt özeti:** `docs/setup/kurulum.md`, `scripts/check-stubs.sh`, `frontend/src/shared/api/files.ts` (+ `ClientValidationError`), README v1 (Bölüm 19.4 yapısı).
- **Kullanım:** Yukarıdaki dosyalar.
- **Doğrulama:** `npm run lint` + `npm run build` temiz; FormData'nın multipart gittiği yerel yankı sunucusuyla denendi; betik `develop`'ta 5 stub listeledi; boş Maven önbelleğiyle sıfırdan klonlayıp kurulum süresi ölçüldü.
- **Sorun/sınırlama:** İlk taslakta axios'un varsayılan `Content-Type: application/json` başlığı FormData'yı JSON'a çeviriyordu (dosya boş `{}` gidiyordu); denemeyle bulundu, istek bazında `multipart/form-data` verilerek düzeltildi.
- **Ekran görüntüsü:** *(proje sonunda eklenecek)*
- **Kod konumu:** `feature/ferruh/readme-v1` dalı

## AI-ferruh-04
- **Tarih:** 2026-12-17
- **Araç / Model:** Claude Code (CLI) — Claude Opus 5.5
- **Amaç:** Takım lideri incelemesi: kendi işlerimin `develop`'taki durumunu kontrol etmek ve Seyyidziya'nın ilan modülü PR'ını (#19) incelemek; uygunsa onaylayıp merge etmek.
- **Prompt:** "surplusloop için ferruhun yaptıklarını incele ardından githubda ziyanın pr ını kontrol edicez uygunsa merge yapacağız"
- **Yanıt özeti:** Ferruh işlerinin (#1, #14–#18, #20) merge edildiği doğrulandı. PR #19'da CI sonucu, modül sınırları (sadece `contracts/` kullanımı), stub silinmesi, yetki/sahiplik kontrolleri, State deseni, seed sequence ayarları ve testler incelendi; engelleyici sorun bulunmadı. PR onaylanıp merge commit ile `develop`'a alındı.
- **Kullanım:** PR #19 onay yorumu ve merge işlemi; kod değişikliği yapılmadı.
- **Doğrulama:** CI (backend + frontend) yeşildi; kod elle (AI ile birlikte) okundu. Testler yerelde ayrıca çalıştırılmadı.
- **Sorun/sınırlama:** İnceleme AI tarafından yapıldığı için iş kurallarının PLAN.md ile tam uyumu insan gözüyle de teyit edilmeli. Engelleyici olmayan notlar PR'a yazıldı: yayındaki ilanda enlem/boylamın serbest değişmesi, fotoğraf/belge işlemlerinde durum kontrolü olmaması, fotoğraf olarak PDF kabul edilmesi, ilan güncellemelerinin audit'e yazılmaması.
- **Ekran görüntüsü:** *(proje sonunda eklenecek)*
- **Kod konumu:** PR #19 (`feature/seyyidziya/listing-module`), merge commit `6c90221`

## AI-ferruh-05
- **Tarih:** 2026-12-17
- **Araç / Model:** Claude Code (CLI) — Claude Opus 5.5
- **Amaç:** `AuthService.register`'da her `DataIntegrityViolationException`'ın `EMAIL_ALREADY_USED` olarak dönmesini düzeltmek (Emircan'ın PR #30'unda düzeltilen hatanın aynısı; PR #23 incelemesi sırasında fark edildi).
- **Prompt:** "AuthService.register hâlâ her veritabanı ihlalini EMAIL_ALREADY_USED diye döndürüyor … Bunu düzeltelim"
- **Yanıt özeti:** Yalnızca `users_email_key` → 409 `EMAIL_ALREADY_USED`, `companies_tax_number_key` → 409 `TAX_NUMBER_ALREADY_USED`; diğer ihlaller loglanıp yeniden fırlatılıyor (500 ApiError). Kısıt adı Hibernate'in `ConstraintViolationException.getConstraintName()` ile cause zincirinden okunuyor. 3 unit test + gerçek PostgreSQL'de kısıt adlarını doğrulayan 1 IT.
- **Kullanım:** `auth/application/AuthService.java`, `AuthServiceTest`, `RegisterConstraintNamesIT`, `docs/test-report/ferruh.md`.
- **Doğrulama:** Yerelde `./mvnw verify` yeşil (86 unit + 78 IT). `RegisterConstraintNamesIT`, PostgreSQL'in satır içi UNIQUE kısıtlarına verdiği varsayılan adların (`<tablo>_<kolon>_key`) koddaki sabitlerle aynı olduğunu doğruladı.
- **Sorun/sınırlama:** Kısıt adları migration'da açıkça verilmediği için PostgreSQL'in varsayılan adlandırmasına bağlı. Migration değiştirilirse IT bunu yakalar. Eski kod vergi no yarışında da yanlış kodu (`EMAIL_ALREADY_USED`) dönüyordu; bu da düzeldi.
- **Ekran görüntüsü:** *(proje sonunda eklenecek)*
- **Kod konumu:** `fix/ferruh/register-constraint-mapping` dalı

## AI-ferruh-06
- **Tarih:** 2026-12-17
- **Araç / Model:** Claude Code (CLI) — Claude Opus 5.5
- **Amaç:** Seyyidziya'nın seed'indeki demo fotoğraf yollarını düzeltmek (takım lideri olarak onun yerine; ayrıntı: dev profili smoke testinde `/api/files/9001–9011` → 404).
- **Prompt:** "ziyanın fotoğraf düzeltme işini de biz yapalım onun için açtığımız md dosyasını incele"
- **Yanıt özeti:** `stored_files.storage_path` değerleri `uploads/seed/...` → `seed/...` (`LocalFileStorageService` yolu `./uploads`'a göre çözüyor). `ON CONFLICT (id) DO NOTHING` → `DO UPDATE SET storage_path`; böylece eski seed'li veritabanları da düzeliyor. Test fixture'ındaki yol da aynı kalıba çekildi.
- **Kullanım:** `db/dev-seed/R__seed_20_seyyidziya.sql`, `test/resources/sql/seyyidziya/listing-fixture.sql`, `docs/test-report/seyyidziya.md` (TC-LST-32).
- **Doğrulama:** Geçici PostgreSQL'de önce eski seed ile açıldı (9001/9005/9011 → 404), sonra yeni seed ile: Flyway yalnızca `seed 20 seyyidziya`'yı yeniden çalıştırdı, 11/11 → `200 image/jpeg`; ilan/foto/dosya sayıları 11/11/11 (çoğalma yok). Boş veritabanında da 11/11 → 200. `./mvnw verify` yeşil (86 unit + 78 IT).
- **Sorun/sınırlama:** CI seed'leri çalıştırmadığı için bu hata CI'da görünmüyordu; doğrulama manuel. Frontend'de tarayıcıyla bakılmadı (backend uçları doğrulandı).
- **Ekran görüntüsü:** *(proje sonunda eklenecek)*
- **Kod konumu:** `fix/seyyidziya/seed-photo-path` dalı

## AI-ferruh-07
- **Tarih:** 2026-12-21
- **Araç / Model:** Claude Code (CLI) — Claude Opus 5.5
- **Amaç:** Branch protection'da onay şartı kaldırıldıktan sonra dokümanlardaki eski "1 onay" kuralını yenisiyle değiştirmek; repoya eklenmeyecek paydaş/ziyaret dosyalarını kaldırmak (SRS bölüm 2 korunuyor, Yusuf dolduracak).
- **Prompt:** "eski kuralı düzelt, paydaş görüşmesi kısmını yok et … srs ye ekleyecek ama paydaş görüşmesini yusuf onu silme"
- **Yanıt özeti:** `PLAN.md` (11.2 akış, DoD), `README.md`, `docs/setup/kurulum.md`: "CI yeşil olunca PR sahibi kendisi merge eder, onay gerekmez". `stakeholder-findings.md` ve `industry-visit/` silindi; PLAN'daki ilgili maddeler ve `modules/polat.md` görüşme bölümü kaldırıldı; SRS bölüm 2'deki silinen dosya bağlantısı çıkarıldı.
- **Kullanım:** Yalnızca doküman; kod değişmedi.
- **Doğrulama:** `grep` ile "1 onay", `stakeholder-findings`, `industry-visit` referansı kalmadığı kontrol edildi.
- **Sorun/sınırlama:** İlk denemede SRS bölüm 2 ve sunumdaki paydaş maddeleri de silinmişti; kullanıcı düzeltti, geri alındı.
- **Ekran görüntüsü:** *(proje sonunda eklenecek)*
- **Kod konumu:** `docs/ferruh/kural-ve-paydas-temizlik` dalı
