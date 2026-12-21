# Tasarım Dokümanı — SurplusLoop

> **Editör:** Ferruh · **Desen bölümü editörü:** Furkan · Şablon: PLAN Bölüm 19.2
> Her modül sahibi kendi alt bölümünü (½–1 sayfa) ve bir SOLID örneğini doldurur. `TODO(<isim>)` işaretli yerler boş.

## İçindekiler
1. Mimari · 2. Teknoloji gerekçeleri · 3. Modüller · 4. UML · 5. Tasarım desenleri · 6. Eşzamanlılık ·
7. Güvenlik · 8. OOP & SOLID · 9. Hata yönetimi & validasyon · 10. Sınırlamalar & gelecek çalışma

---

## 1. Mimari

Katmanlı **modüler monolit**: tek Spring Boot uygulaması, sahibi belli modüller (`auth/user/audit/file`, `listing`,
`stock/reservation`, `search/notification`, `agreement/commission`, `dashboard`). Modüller birbirine sadece
`contracts/` paketindeki arayüzler ve event'ler üzerinden bağlanır; her arayüzün ilk gün çalışan bir **stub**'ı vardı,
böylece altı kişi birbirini beklemeden paralel geliştirdi.

Ayrıntı ve diyagram: [`architecture.md`](architecture.md), `docs/uml/ferruh-class-overall.puml`.

**Neden mikroservis değil?** 6 kişilik ekip, tek veritabanı, tek dağıtım; eşzamanlılık çözümü (pessimistic lock) tek
DB transaction'ı gerektiriyor. Modüler monolit, mikroservisin sınır disiplinini dağıtık sistem maliyeti olmadan verir.

## 2. Teknoloji gerekçeleri

| Seçim | Gerekçe |
|---|---|
| Java 21 + Spring Boot 3.3 | OOP dil şartı; record'lar (DTO/event), olgun ekosistem (Security, Data JPA, Validation) |
| PostgreSQL 16 | `SELECT … FOR UPDATE`, `CHECK` kısıtları, partial unique index — eşzamanlılık ve veri bütünlüğü için |
| Flyway | Şema kod gibi versiyonlanır; kişi başı klasör → merge çakışması yok |
| JWT (stateless) | Sunucuda oturum tutulmaz; React SPA ile doğal |
| Testcontainers | Integration testleri gerçek PostgreSQL'e karşı (H2 farklarından kaçınma) |
| React + TypeScript + MUI | Tip güvenliği (`shared/contracts.ts` backend DTO'larıyla birebir), hazır erişilebilir bileşenler |
| TanStack Query, react-hook-form + zod | Sunucu durumu önbelleği; istemci validasyonu sunucu kurallarıyla aynı |

## 3. Modüller

### 3.1 Auth, User, Audit, File — Ferruh

- **Auth:** kayıt (şirket bilgileri + BUYER/SELLER), giriş (JWT), 5 hatalı denemede 5 dk kilit. Askıdaki kullanıcı
  giriş yapamaz; eski token'ı da anında geçersizleşir.
- **User:** profil/şirket/şifre güncelleme; admin arama + askıya alma (`UserSuspendedEvent` → Polat bildirim gönderir).
  `UserQueryService` kontratı diğer modüllere kullanıcı özeti verir.
- **Audit:** `status_history` değiştirilemez (DB trigger + `@Immutable`). `AuditService.record` çağıranın
  transaction'ına katılır → durum değişikliği geri alınırsa geçmiş kaydı da geri alınır. `GET /api/audit/{type}/{id}`
  sadece taraflar ve ADMIN; taraf kontrolü ilgili modülün kontrat servisiyle (`AuditAccessPolicy`).
- **File:** magic bytes ile tür tespiti, 5 MB sınırı, UUID dosya adı, rollback'te diskten silme.

### 3.2 Listing — Seyyidziya
İlan modülü; satıcının nervürlü inşaat demiri (rebar) için yapılandırılmış ilan açmasını, fotoğraf (en fazla 8) ve PDF belge eklemesini, yaşam döngüsü kurallarına göre yayınlama/geri çekme/yeniden yayınlama işlemlerini ve `displayStatus` hesaplamasını yönetir. Spesifikasyon alanları `RebarSpecification` (`@Embeddable`) içinde tutulur.

**Tasarım Deseni (State):** `listings.lifecycle` (`DRAFT`, `PUBLISHED`, `WITHDRAWN`, `CLOSED`) geçişleri `listing/domain/state/` altındaki `ListingLifecycleState` sınıflarına devredilir; `ListingStateFactory`, `EnumMap` kullandığı için kodda `switch/if` zinciri yoktur. Ayrıntı: `docs/design/patterns/state.md`.

**SOLID Örneği (SRP & DIP):** İlan içeriği ve yaşam döngüsü `listing` modülünde (Seyyidziya), kilitlenen miktar satırı (`listing_stocks`) ve rezervasyon eşzamanlılığı `stock`/`reservation` modüllerinde (Emircan) tutulur (SRP). `ListingServiceImpl` yalnızca `contracts/` arayüzlerini kullanır; gerçek `ListingQueryServiceImpl` devreye alındığında `ListingQueryServiceStub` kaldırılmıştır (DIP).

### 3.3 Stock & Reservation — Emircan
Stok (`stock/`) ve Rezervasyon (`reservation/`) modülleri; bir ilandaki toplam, rezerve ve satılan tonajların (`listing_stocks`) tutarlı biçimde yönetilmesini, alıcıların `minOrderTon <= q <= availableTon` aralığında rezervasyon oluşturmasını, satıcının kabul/ret kararlarını, tarafların iptalini, süresi dolan rezervasyonların otomatik düşürülmesini ve anlaşmaya dönüşümünü (`ReservationLifecycleService.markConverted`) yönetir.

**Tasarım ve Eşzamanlılık:** Kilitlenen miktar satırı (`listing_stocks`) kasıtlı olarak ilan içeriğinden (`listings`) ayrılmıştır. Miktarı değiştiren tüm işlemler (`create`, `accept`, `reject`, `cancel`, `expireSingle`, `markConverted`, `changeTotal`, `revertSale`) önce `ListingStockRepository.findByListingIdForUpdate` (`SELECT ... FOR UPDATE`, 3 sn timeout) ile satırı kilitler; `@Version` ve veritabanı `CHECK (reserved_ton + sold_ton <= total_ton)` kısıtları ikincil/üçüncül savunma sağlar. Süre dolma zamanlayıcısı (`ReservationExpiryScheduler`) her rezervasyonu `ReservationExpiryService` üzerinden ayrı `REQUIRES_NEW` transaction'da işler, `SYSTEM` aktörüyle audit kaydı düşer ve `ReservationExpiredEvent` yayınlar.

**SOLID Örneği (SRP & ISP & DIP):** Stok miktarı ve kilit sorumluluğu (`ListingStock`, `StockServiceImpl`) ilan içeriğinden (`listing/`) ayrılmış; iş kuralları (`ReservationRules`), durum geçişleri (`Reservation`) ve süre dolma (`ReservationExpiryService`) ayrı sınıflarda toplanmıştır (SRP). Dış modüller iç entity'leri görmez: `listing` ve `agreement` yalnızca `StockService` ve `ReservationLifecycleService` kontratlarına bağlıdır; `StockServiceStub` ve `ReservationLifecycleServiceStub` gerçek implementasyonlarla değiştirildiğinde çağıran hiçbir modülde değişiklik gerekmemiştir (ISP, DIP).

### 3.4 Search & Notification — Polat
Arama (`search/`) alıcının müsait ilanları çap, sınıf, durum, boy, şehir, miktar, fiyat ve sertifika ölçütleriyle bulmasını, 3 ilana kadar karşılaştırmasını ve ölçütlerini kaydetmesini sağlar. Arama, Seyyidziya'nın entity'sine dokunmadan kendi veritabanı görünümü (`v_listing_search`: ilan + stok + şirket) üzerinden `@Immutable` bir satır entity'siyle çalışır. Bildirim modülü (`notification/`) diğer tüm modüllerin event'lerini dinleyip doğru alıcıya Türkçe bildirim üretir; ilan yayınlanınca kayıtlı aramalarla eşleşenlere `LISTING_MATCH` gönderir.

**Tasarım Desenleri:** *Specification* (`ListingSearchSpecifications`: ölçütler birleştirilebilir parçalar, `isSearchable()` her aramada zorunlu), *Observer* (`NotificationEventListener`, `ListingMatchListener`: `@TransactionalEventListener(AFTER_COMMIT)`, yayıncı modül bildirimi bilmez) ve *Factory* (`NotificationChannelFactory`: türe göre uygulama içi / e-posta kanalı). Ayrıntı: `patterns/specification.md`, `observer.md`, `factory.md`. Eşleşme kuralı SQL ve bellekte aynı sınıftan (`ListingSearchCriteria`) geldiği için tek kaynaktır; `SearchRulesConsistencyIT` bunu doğrular.

**SOLID Örneği (OCP & DIP):** Yeni bir bildirim kanalı eklemek yeni bir `NotificationChannel` sınıfı ve factory'de bir satırdır; `NotificationServiceImpl` değişmez (Open/Closed). `search` modülü bildirim üretmek için `notification` paketini değil `contracts.notification.NotificationPublisher` arayüzünü kullanır; iki Polat modülü de yalnızca `contracts/` üzerinden diğer modüllere bağlıdır (Dependency Inversion).

### 3.5 Agreement & Commission — Furkan
TODO(Furkan)

### 3.6 Dashboard — Yusuf
TODO(Yusuf)

## 4. UML

| Diyagram | Dosya | Sahip |
|---|---|---|
| Genel modül/sınıf | `docs/uml/ferruh-class-overall.puml` | Ferruh |
| Auth/User/Audit/File sınıf | `docs/uml/ferruh-class-auth.puml` | Ferruh |
| Giriş + JWT sequence | `docs/uml/ferruh-seq-login-jwt.puml` | Ferruh |
| ER | `docs/uml/ferruh-er-diagram.puml` | Ferruh |
| Use-case | `docs/uml/yusuf-usecase-overall.puml` | Yusuf |
| İlan sınıf / state / sequence | `docs/uml/seyyidziya-*.puml` | Seyyidziya |
| Rezervasyon eşzamanlılık sequence / state / sınıf | `docs/uml/emircan-*.puml` | Emircan |
| Arama + bildirim sınıf / eşleşme sequence | `docs/uml/polat-*.puml` | Polat |
| Anlaşma sequence / state / sınıf | `docs/uml/furkan-*.puml` | Furkan |
| Dashboard sequence | `docs/uml/yusuf-seq-dashboard.puml` | Yusuf |

## 5. Tasarım desenleri
> Editör: Furkan — herkesin `docs/design/patterns/*.md` dosyası burada tek formatta birleşir.

### 5.x Chain of Responsibility — Ferruh
**Nerede:** Spring Security filtre zinciri: `DevHeaderAuthenticationFilter` → `JwtAuthenticationFilter`.
**Neden:** Bir istek farklı yollarla kimlik kanıtlayabilir. Her filtre kendi yöntemini dener; başaramazsa
`chain.doFilter()` ile sonrakine bırakır. Yeni yöntem (örn. API key) = zincire yeni halka; mevcut filtreler değişmez.
Dev filtresi `@Profile({"dev","test"})` olduğu için prod'da zincirde hiç yer almaz.

### 5.y Facade / Service Layer, Repository — Ferruh
`AuthService` kayıt için şirket + kullanıcı + şifre hash + token üretimini tek metotta toplar (controller tek çağrı
yapar). Veri erişimi Spring Data repository'leriyle soyutlanır.

TODO(Furkan): State, Strategy, Observer, Specification, Factory, Template Method bölümleri.

## 6. Eşzamanlılık
Aynı ilana paralel gelen rezervasyon taleplerinde aşırı satış (oversell) ve kayıp güncelleme (lost update) riskini önlemek için üç katmanlı savunma uygulanır (ayrıntı: [`concurrency.md`](concurrency.md), [`docs/uml/emircan-seq-reservation-concurrency.puml`](../uml/emircan-seq-reservation-concurrency.puml)):

1. **Pessimistic Write Lock (`SELECT ... FOR UPDATE`):** `ListingStockRepository.findByListingIdForUpdate` yalnızca hedef ilanın `listing_stocks` satırını kilitler (3000 ms timeout). Farklı ilanlara gelen istekler engellenmez; aynı ilandaki paralel istekler veritabanı düzeyinde deterministik olarak sıraya girer. JVM `synchronized` çoklu instance'da çalışmadığı, yalnızca optimistic lock ise sıcak ilanlarda gereksiz çatışma ürettiği için bu model seçilmiştir.
2. **Optimistic Lock (`@Version`):** `ListingStock` ve `Reservation` varlıklarında sürüm kontrolü (`409 CONCURRENT_MODIFICATION`).
3. **Veritabanı Kısıtları:** `CHECK (reserved_ton >= 0 AND sold_ton >= 0)`, `CHECK (reserved_ton + sold_ton <= total_ton)` ve aktif tekillik için partial unique index `ux_active_reservation(listing_id, buyer_id) WHERE status IN ('PENDING','ACCEPTED')`.

Kanıt testi (`ReservationConcurrencyIT`): gerçek PostgreSQL 16 üzerinde 10 tonluk ilana 10 paralel alıcı × 3 ton → tam 3 başarı, 7 × `409 INSUFFICIENT_QUANTITY`, `reserved = 9.000`, `available = 1.000`.

## 7. Güvenlik

Ayrıntılı tablo: [`architecture.md` §3](architecture.md#3-güvenlik-ve-kimlik-doğrulama). Özet:

- **Kimlik:** BCrypt + stateless JWT (HS256, 8 saat). Secret ortam değişkeninden; en az 32 byte.
- **Yetki:** rol `@PreAuthorize` ile metot seviyesinde; sahiplik serviste.
- **Kaba kuvvet ve tahmin:** 5 deneme kilidi; yanlış e-posta/şifre ayırt edilemez.
- **Askıya alma:** her istekte kontrol → anında etkili.
- **Girdi:** her uçta Bean Validation; frontend zod şemaları aynı kuralları uygular (ama güvenlik sunucuda).
- **Dosya:** tür içerikten bulunur (uzantıya güvenilmez), boyut sınırı, UUID adı, `nosniff`.
- **Dev header:** yalnızca dev/test profili; prod build'de bean yoktur, frontend'de de `import.meta.env.DEV` dışında
  dev kullanıcı kabul edilmez.
- **Denetim izi:** değiştirilemez `status_history`.

Güvenlik testleri: `SecurityIT`, `AuthControllerIT`, `FileControllerIT`, `AuditControllerIT` (+ Yusuf'un
`SecurityValidationIT`'i).

## 8. OOP & SOLID

| İlke | Örnek (Ferruh) | Diğer örnekler |
|---|---|---|
| **S** | `AuthService` (kimlik), `LoginAttemptService` (kilit), `PasswordPolicy` (şifre kuralı), `JwtService` (token) ayrı sınıflar | Emircan: `ListingStock` (miktar değişmezleri), `ReservationRules` (R1–R5), `ReservationExpiryService` (REQUIRES_NEW süre dolma); Seyyidziya: ilan içeriği vs stok ayrımı |
| **O** | Yeni dosya türü = `FileType` enum'una yeni sabit; servis kodu değişmez. Yeni kimlik yöntemi = zincire yeni filtre | Seyyidziya: `ListingLifecycleState` (State); Emircan: domain event'ler (`Reservation*Event`, `ListingSoldOutEvent`) ile yeni dinleyici eklenirken servis kodu değişmez |
| **L** | `UserQueryServiceStub` ve `UserQueryServiceImpl` birbirinin yerine geçti; çağıranlar fark etmedi | Emircan: `StockServiceStub` → `StockServiceImpl` ve `ReservationLifecycleServiceStub` → `ReservationLifecycleServiceImpl` değişimi çağıranları bozmadı |
| **I** | `UserQueryService` sadece okuma (2 metot); kullanıcı yazma işlemleri dışarı açılmadı | Emircan: `StockService` (stok) ve `ReservationLifecycleService` (anlaşma/audit geçişi) ayrı kontratlar; dış modüller `ReservationService`'i görmez |
| **D** | `AuditAccessPolicy` listing/reservation/agreement'ın somut sınıflarını değil kontrat arayüzlerini kullanır | Emircan: `ReservationServiceImpl` ilan ve kullanıcı modüllerinin yalnızca `ListingQueryService` ve `UserQueryService` kontratlarına bağlıdır |

**Kapsülleme:** `User` durumunu sadece `suspend()`/`activate()` değiştirir; `getRoles()` değiştirilemez küme döner.
Entity'ler API'den dönmez (DTO record'ları).

## 9. Hata yönetimi & validasyon

[`architecture.md` §4](architecture.md#4-hata-yönetimi): tek `ApiError` formatı, HTTP kodu ↔ exception eşlemesi,
`fieldErrors` ile alan bazlı hata. Validasyon üç katmanda: frontend (zod) → controller (Bean Validation) → domain/servis
(iş kuralları, örn. `PasswordPolicy`) → DB (`CHECK`, unique index).

## 10. Sınırlamalar & gelecek çalışma

- Login kilidi in-memory: çok instance'lı dağıtımda paylaşılmaz (Redis gerekir); uygulama yeniden başlayınca sıfırlanır.
- JWT iptali yok (logout istemci tarafında); askıya alma her istekte DB kontrolüyle telafi ediliyor.
- Dosyalar yerel diskte; üretimde nesne depolama (S3 vb.) ve virüs taraması gerekir.
- E-posta doğrulama ve şifre sıfırlama kapsam dışı.
- **Stok & Rezervasyon (Emircan):** Süre dolma zamanlayıcısı tek instance'lı `@Scheduled` ile çalışır (çoklu instance'da ShedLock/dağıtık kilit eklenmelidir); 60 sn aralıkla çalıştığı için görsel bitiş ile DB durum güncellemesi arasında kısa gecikme olabilir (ancak `accept` ve `markConverted` anlık `expiresAt` kontrolü yaptığı için süresi dolmuş rezervasyon üzerinde işlem yapılamaz).
- **Arama & Bildirim (Polat):** Bildirimler 30 sn'lik polling ile gelir (WebSocket/SSE yok). Eşleşme dinleyicisi her yayında tüm aktif kayıtlı aramaları tarar (O(n)); çok sayıda kayıtlı aramada kalıcı bir kuyruk/indeksleme gerekir. E-posta kanalı varsayılan kapalıdır (`surplusloop.notification.email-enabled`). Kayıtlı arama tek çap ve tek malzeme durumu destekler. Şehir/ilçe karşılaştırması Türkçe kurallarla yapılır (SQL'de `lower(translate(col,'İI','iı'))`, Java'da `toLowerCase(tr)`; `SearchRulesConsistencyIT` iki tarafın aynı sonucu verdiğini doğrular). Bu nedenle İngilizce klavyeyle yazılan "IZMIR" "ızmır" olur ve İzmir ile eşleşmez; Ç/Ş/Ğ/Ö/Ü'nün küçültülmesi veritabanı dil ayarına bağlıdır (Docker PostgreSQL: `en_US.utf8`). Kalıcı çözüm şehir için sabit bir il listesidir.
- TODO(diğerleri): kendi modülünüzün sınırlamaları.
