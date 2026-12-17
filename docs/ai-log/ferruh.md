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
