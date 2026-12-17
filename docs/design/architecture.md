# Mimari — SurplusLoop

> Sahibi: Ferruh. Diyagramlar: `docs/uml/ferruh-*.puml`. Plan: `docs/PLAN.md`.

## 1. Genel bakış: katmanlı modüler monolit

SurplusLoop tek bir Spring Boot uygulaması (monolit) olarak çalışır, ama kod **modüllere** bölünmüştür.
Her modülün tek sahibi vardır ve modüller birbirinin iç sınıflarını **göremez**.

```
            ┌───────────────────────── React (Vite, MUI) ─────────────────────────┐
            │ app/ (router, layout)   shared/ (contracts.ts, api client, auth)     │
            │ features/<modül>/ (api.ts → axios, mocks.ts, pages, components)      │
            └───────────────────────────────┬─────────────────────────────────────┘
                                            │ JSON / HTTP  (JWT veya dev header)
┌───────────────────────────────────────────▼───────────────────────────────────────────┐
│ Security filter chain: DevHeaderAuthenticationFilter (dev/test) → JwtAuthenticationFilter│
├─────────────┬─────────────┬────────────────┬──────────────────┬───────────────┬────────┤
│ auth, user, │  listing    │ stock,         │ search,          │ agreement,    │dashboard│
│ audit, file │             │ reservation    │ notification     │ commission    │        │
│  (Ferruh)   │(Seyyidziya) │ (Emircan)      │ (Polat)          │ (Furkan)      │(Yusuf) │
│ api/ application/ domain/ infrastructure/  — her modülde aynı katmanlar              │
├─────────────┴─────────────┴────────────────┴──────────────────┴───────────────┴────────┤
│ contracts/  — modüller arası TEK bağımlılık noktası (arayüzler, DTO record'ları, event'ler)│
│ common/     — BaseEntity, exception'lar, ApiError, GlobalExceptionHandler, PageResponse  │
└───────────────────────────────────────────┬───────────────────────────────────────────┘
                                            │ JPA / JdbcTemplate
                         PostgreSQL 16 (Flyway: her kişinin kendi migration klasörü)
```

**Katmanlar (her modülde):**

| Katman | İçerik | Kural |
|---|---|---|
| `api/` | Controller + `dto/` | Sadece HTTP ↔ DTO; entity dönmez; yetki `@PreAuthorize` ile |
| `application/` | Servisler, kontrat implementasyonları, event listener'lar | İş kuralları, transaction sınırı |
| `domain/` | Entity, enum, state/strategy sınıfları | Kendi kurallarını korur (örn. `User.suspend()`) |
| `infrastructure/` | Repository'ler, dış adaptörler | Veri erişimi |

## 2. Contracts + stub modeli (bağımsız çalışma)

Problem: rezervasyon ilanı, bildirim rezervasyonu, dashboard herkesi bekler → biri gecikirse herkes bekler.

Çözüm (PLAN Bölüm 1):

1. **Bütün arayüzler 1. gün `contracts/` paketinde** (Ek B). Başka modülden yalnızca `contracts` import edilir.
2. **Her arayüzün 1. gün bir `...Stub` implementasyonu** vardır (JdbcTemplate ile DB'den okur/yazar). Stub sahibinin
   paketindedir. Sahibi gerçek `...Impl`'i yazdığı PR'da stub'ı siler; iki bean olursa uygulama açılmaz (bilinçli uyarı).
3. **Bütün tablolar 1. gün oluşur** (Ek A) → herkes testinde başkasının tablosuna fixture SQL ile satır ekleyebilir.
4. **Dev header** (`X-Dev-User-Id`, `X-Dev-Roles`) dev/test profillerinde → kimse login'i beklemez.

Bu, **Bağımlılığın Tersine Çevrilmesi (DIP)** ilkesinin canlı örneğidir: modüller somut sınıflara değil arayüzlere
bağlıdır; stub ↔ gerçek implementasyon değişimi çağıran kodda tek satır değiştirmez.

Örnek — Ferruh'un stub'ları: `UserQueryServiceStub` → `UserQueryServiceImpl`, `AuditServiceStub` → `AuditServiceImpl`,
`FileStorageServiceStub` → `LocalFileStorageService` (hepsi silindi, Sprint 1).

## 3. Güvenlik ve kimlik doğrulama

Diyagram: `docs/uml/ferruh-seq-login-jwt.puml`.

| Konu | Çözüm |
|---|---|
| Şifre saklama | BCrypt (cost 10). Kural: 8–72 karakter, en az 1 harf + 1 rakam (`PasswordPolicy`) |
| Oturum | Stateless JWT (HS256, 8 saat). `subject` = userId, `roles` claim'i. Secret `JWT_SECRET` ortam değişkeninden, en az 32 byte (`JwtProperties` doğrular) |
| Filtre zinciri | **Chain of Responsibility:** `DevHeaderAuthenticationFilter` (sadece `dev`/`test` profili — prod'da bean yok) → `JwtAuthenticationFilter`. Her halka kimlik koyamazsa sonrakine bırakır |
| Askıya alma | JWT filtresi her istekte `UserQueryService.isActive` kontrol eder → askıya alınan kullanıcının eski token'ı **anında** geçersiz |
| Kaba kuvvet | Aynı e-posta için 5 başarısız denemede 5 dk kilit (`LoginAttemptService`, in-memory → 429) |
| Kullanıcı tahmini | Yanlış şifre ve olmayan e-posta aynı 401 mesajı; kullanıcı yoksa da BCrypt çalışır (zamanlama farkı yok) |
| Yetki | Metot seviyesinde `@PreAuthorize("hasRole('ADMIN')")`; sahiplik kontrolü serviste (`ForbiddenException`) |
| Rol yükseltme | Kayıtta sadece BUYER/SELLER; ADMIN kayıtla alınamaz |
| Dosya yükleme | Maks. 5 MB; sadece JPEG/PNG/PDF; **magic bytes** ile gerçek tür; uzantı + Content-Type uyumu; diskte UUID adı (path traversal yok); `X-Content-Type-Options: nosniff`; PDF belgeler girişli |
| Değiştirilemez geçmiş | `status_history` için DB trigger'ı UPDATE/DELETE'i reddeder + entity `@Immutable` |
| SQL injection | JPA parametreli sorgular / JdbcTemplate `?` parametreleri; string birleştirme yok |
| CORS | Sadece `http://localhost:5173` (yapılandırılabilir) |
| Hata sızıntısı | `GlobalExceptionHandler` beklenmeyen hatada stack trace yerine `INTERNAL_ERROR` döner, ayrıntıyı loglar |

## 4. Hata yönetimi

Her hata aynı JSON formatında döner (`ApiError`):

```json
{ "timestamp":"…", "status":409, "code":"INSUFFICIENT_QUANTITY", "message":"…", "path":"/api/…", "fieldErrors":[] }
```

| Kaynak | HTTP | `code` |
|---|---|---|
| Bean Validation (`@Valid`) | 400 | `VALIDATION_ERROR` + `fieldErrors[]` |
| Bozuk JSON | 400 | `MALFORMED_REQUEST` |
| `ValidationException` | 400 | iş kuralına özel (örn. `WEAK_PASSWORD`) |
| Kimliksiz | 401 | `UNAUTHORIZED` (filtre seviyesinde `RestAuthenticationEntryPoint`) |
| Rol yetmiyor | 403 | `FORBIDDEN` (`RestAccessDeniedHandler` / `@PreAuthorize`) |
| `NotFoundException` | 404 | `NOT_FOUND` |
| `ConflictException(code)` | 409 | Bölüm 7'deki kodlar |
| Optimistic lock | 409 | `CONCURRENT_MODIFICATION` |
| Login kilidi | 429 | `TOO_MANY_LOGIN_ATTEMPTS` |

Frontend `shared/api/client.ts` → `errorMessage(err)` sunucunun `message`'ını, `applyServerFieldErrors` ise
`fieldErrors`'ı form alanlarına yazar.

## 5. Modüller arası iletişim: event'ler (Observer)

Senkron çağrılar `contracts` arayüzleriyle; "bir şey oldu, ilgilenen duysun" bilgisi **Spring event'leriyle** iletilir
(`contracts/events/`). Dinleyiciler `@TransactionalEventListener(phase = AFTER_COMMIT)` kullanır → işlem geri alınırsa
bildirim gitmez; bildirim hatası işlemi bozmaz.

```
Seyyidziya ── ListingPublishedEvent ──────────────► Polat (kayıtlı arama eşleşmesi)
Emircan    ── Reservation*Event, ListingSoldOut ──► Polat (bildirim), Seyyidziya (CLOSED)
Furkan     ── Agreement*/Delivery*/Transaction* ──► Polat (bildirim)
Ferruh     ── UserSuspendedEvent ─────────────────► Polat (ACCOUNT_SUSPENDED bildirimi)
```

## 6. Veri ve migration'lar

- Tabloları **sadece Flyway** oluşturur (`ddl-auto: validate`). Her kişinin kendi klasörü ve versiyon aralığı
  (`V1_xx` Ferruh … `V6_xx` Yusuf), `out-of-order: true`.
- View'ler `db/views/R__*.sql`, demo verisi `db/dev-seed/R__seed_<sıra>_<isim>.sql` (sadece `dev` profili).
- Ayrıntılı şema: `docs/uml/ferruh-er-diagram.puml`.

## 7. Test altyapısı

- `AbstractIntegrationTest`: Testcontainers PostgreSQL 16 (**tek container**, tüm IT sınıfları paylaşır), MockMvc,
  `asUser(id, roles...)`, her testten sonra `TRUNCATE … RESTART IDENTITY CASCADE`.
- Fixture'lar `test/resources/sql/<isim>/`, ID aralıkları kişiye özel (Ferruh 100–199).
- `./mvnw verify` → unit (`*Test`, surefire) + integration (`*IT`, failsafe) + JaCoCo raporu.

> **Not (öğrenilen ders):** Plandaki Ek C.4 `@Testcontainers` + `static @Container` kullanıyordu. Bu, her test sınıfının
> sonunda container'ı durdururken önbellekteki Spring context'i eski porta bağlı bırakıyordu → ikinci IT sınıfından
> itibaren "Could not open JPA EntityManager". Tekil (singleton) container ile çözüldü.
