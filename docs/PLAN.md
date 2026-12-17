# SurplusLoop — Proje Planı ve Görev Dağılımı (v3 — Bağımsız Çalışma Modeli)

> **Proje:** 2. Proje — SurplusLoop (İnşaat Fazlası Malzeme Pazaryeri)
> **Ekip (6 kişi):** Ferruh · Yusuf · Polat · Emircan · Furkan · Seyyidziya
> **v3'te değişenler:** Görevler döndürüldü: eski Seyyidziya görevleri (altyapı, kit, auth, takım liderliği) → **Ferruh**; eski Ferruh görevleri (stok, rezervasyon, eşzamanlılık) → **Emircan**; eski Emircan görevleri (ilan modülü) → **Seyyidziya**.
> **v2'de değişenler:** (1) Yusuf ↔ (ilan modülü sahibi) görevleri değişti. (2) Herkes **birbirini beklemeden** çalışabilsin diye bütün ortak sözleşme (tablolar, arayüzler, event'ler, demo veri ID'leri) **bu dosyanın içine kod olarak** yazıldı (Ek A–D). 1. gün Ferruh bunları kopyala-yapıştır ile repoya koyar; ondan sonra kimse kimseyi beklemez.
>
> **Nasıl okunur:** Herkes Bölüm 0–10'u, sonra Bölüm 11'deki **kendi bölümünü**, sonra Ek A–D'yi okusun.

---

## İçindekiler

0. [Hızlı Özet: Kim Ne Yapıyor?](#0-hızlı-özet-kim-ne-yapıyor)
1. [Bağımsız Çalışma Modeli (EN ÖNEMLİ BÖLÜM)](#1-bağımsız-çalışma-modeli-en-önemli-bölüm)
2. [Proje Tanımı ve Kapsam](#2-proje-tanımı-ve-kapsam)
3. [Hocanın İstedikleri — Teslim Kontrol Listesi](#3-hocanın-istedikleri--teslim-kontrol-listesi)
4. [Teknoloji Yığını](#4-teknoloji-yığını)
5. [Repo ve Klasör Yapısı (Sahiplik Haritası)](#5-repo-ve-klasör-yapısı-sahiplik-haritası)
6. [Veri Modeli (Tablolar ve Sahipleri)](#6-veri-modeli-tablolar-ve-sahipleri)
7. [Durum Makineleri ve İş Kuralları](#7-durum-makineleri-ve-iş-kuralları)
8. [API Sözleşmesi](#8-api-sözleşmesi)
9. [Modüller Arası İletişim](#9-modüller-arası-iletişim)
10. [Tasarım Desenleri](#10-tasarım-desenleri)
11. [Ortak Kodlama, Git ve Çakışma Önleme Kuralları](#11-ortak-kodlama-git-ve-çakışma-önleme-kuralları)
12. [KİŞİ BAZLI GÖREVLER](#12-kişi-bazlı-görevler)
13. [Herkesin Ortak Görevleri](#13-herkesin-ortak-görevleri)
14. [Zaman Planı](#14-zaman-planı)
15. [Test Planı](#15-test-planı)
16. [Gereksinimler (FR/NFR)](#16-gereksinimler-frnfr)
17. [Endüstri Ziyareti / Paydaş Görüşmesi](#17-endüstri-ziyareti--paydaş-görüşmesi)
18. [AI Kullanım Kaydı](#18-ai-kullanım-kaydı)
19. [Doküman Şablonları](#19-doküman-şablonları)
20. [Demo Senaryosu](#20-demo-senaryosu)
21. [Sunum Planı (Hafta 15)](#21-sunum-planı-hafta-15)
22. [Riskler](#22-riskler)
23. [Definition of Done](#23-definition-of-done)
24. [Ek A — Veritabanı Şeması (tam SQL)](#ek-a--veritabanı-şeması-tam-sql)
25. [Ek B — Java Sözleşme Kodu (arayüzler, DTO'lar, event'ler)](#ek-b--java-sözleşme-kodu)
26. [Ek C — Stub'lar ve Geliştirici Kimlik Doğrulaması](#ek-c--stublar-ve-geliştirici-kimlik-doğrulaması)
27. [Ek D — Demo Verisi (sabit ID'ler)](#ek-d--demo-verisi-sabit-idler)
28. [Ek E — Frontend Sözleşmesi](#ek-e--frontend-sözleşmesi)

---

## 0. Hızlı Özet: Kim Ne Yapıyor?

| Kişi | Ana Sorumluluk | Backend paketi | Frontend klasörü | Ek rol | Tasarım deseni |
|---|---|---|---|---|---|
| **Ferruh** | Altyapı + **1. Gün Kiti** + Auth/JWT + Kullanıcı/Şirket + Admin kullanıcı yönetimi + Audit + Dosya yükleme | `config/`, `common/`, `contracts/`, `auth/`, `user/`, `audit/`, `file/` | `src/app/`, `src/shared/`, `features/auth/`, `features/admin-users/` | Takım lideri, CI/Docker, mimari doküman, README | Facade/Service Layer, Repository, Chain of Responsibility (security filtreleri) |
| **Yusuf** | Gereksinimler & paydaşlar + Dashboard/raporlar + Ana sayfa + Uçtan uca & güvenlik testleri | `dashboard/` | `features/dashboard/`, `features/home/` | **SRS & endüstri ziyareti lideri, test raporu editörü, AI-log birleştirici, sunum koordinatörü** | Builder (test verisi), Template Method (rapor/CSV) |
| **Polat** | Arama/filtre/karşılaştırma + Kayıtlı arama & eşleşme + Bildirim merkezi | `search/`, `notification/` | `features/search/`, `features/notification/` | Ziyarette Yusuf'a yardım | **Observer**, **Specification**, **Factory** |
| **Emircan** | **Stok (miktar) + Rezervasyon + Eşzamanlılık** + süre dolma | `stock/`, `reservation/` | `features/reservation/` | Eşzamanlılık testi ve demosu | Pessimistic Lock + State kuralları |
| **Furkan** | Satış anlaşması + teslimat + tamamlama + komisyon | `agreement/`, `commission/` | `features/agreement/`, `features/commission/` | Tasarım dokümanında desen bölümü editörü | **Strategy**, State (işlem) |
| **Seyyidziya** | İlan modülü: spesifikasyon, oluştur/düzenle/yayınla/geri çek, fotoğraf/belge, ilan detay sayfası | `listing/` | `features/listing/` | Sınıf diyagramı (listing) | **State** (ilan yaşam döngüsü) |

**Altın kural:** Bir dosya hangi klasördeyse onu sadece o klasörün sahibi değiştirir.

---

## 1. Bağımsız Çalışma Modeli (EN ÖNEMLİ BÖLÜM)

### 1.1 Problem
Normalde rezervasyon (Emircan) ilan koduna (Seyyidziya), bildirim (Polat) rezervasyon/anlaşma koduna, dashboard (Yusuf) herkesin koduna, herkes de auth koduna (Ferruh) bağımlıdır → biri gecikirse herkes bekler.

### 1.2 Çözüm: 6 kural

| # | Kural | Nasıl bağımsızlık sağlar |
|---|---|---|
| **K1** | **Bütün tablolar 1. gün oluşur.** Tam SQL şeması Ek A'da. Ferruh 1. gün her kişinin migration klasörüne o kişinin başlangıç dosyasını koyar. | Emircan'ın integration testi, Seyyidziya'nın listing kodu yazılmadan `listings` tablosuna SQL ile satır ekleyebilir. |
| **K2** | **Bütün modüller arası arayüzler, DTO'lar ve event'ler 1. gün repoda.** Kod Ek B'de, birebir kopyalanır. | Herkes başkasının arayüzüne karşı kod yazar; imza baştan sabit. |
| **K3** | **Her arayüzün 1. gün çalışan bir JDBC stub'ı var** (Ek C). Stub, sahibinin klasöründedir; sahibi gerçek implementasyonu yazınca stub'ı **siler**. | Emircan `ListingQueryService`'i çağırdığında Seyyidziya henüz yazmamış olsa bile stub gerçek DB'den okur → uygulama da testler de çalışır. |
| **K4** | **Geliştirici kimlik doğrulaması (`X-Dev-User-Id` header'ı)** `dev` ve `test` profillerinde 1. günden çalışır (Ek C.3). | Kimse Ferruh'un JWT/login'ini beklemez; testlerde `asUser(4, BUYER)` yeterli. |
| **K5** | **Sabit ID'li demo verisi** (Ek D): her kişi **kendi tablolarının** seed SQL'ini kendi yazar, ID'ler dosyada önceden belirlenmiştir. | Herkesin ekranı ilk günden gerçekçi veriyle dolu; kimse başkasının seed'ini beklemez. |
| **K6** | **Frontend'de ortak tipler ve placeholder bileşenler 1. gün hazır** (Ek E); her feature kendi `mocks.ts` dosyasıyla backend'siz çalışabilir. | Seyyidziya ilan detay sayfasına Emircan'ın `<ReservePanel>`'ini koyar; Emircan içini istediği zaman doldurur. |

### 1.3 Tek bağımlılık: 1. Gün Kiti (Ferruh, ~1 gün)
1. gün sadece Ferruh'un kitine bağlısınız. O gün **diğer herkes**: ortamını kurar (JDK, Node, Docker), bu dokümanı okur, kendi UML taslağını ve `docs/requirements/modules/<isim>.md` dosyasını yazmaya başlar. Kit `develop`'a merge olduktan sonra **hiç kimse kimseyi beklemez.**

### 1.4 Sözleşme değişikliği kuralı
Ek A–E'deki bir imza/kolon değişecekse:
1. GitHub Issue aç (etiket: `contract-change`), etkilenen kişileri etiketle.
2. **Sadece ekleme** yapılabilir (yeni metot, yeni nullable kolon, yeni event alanı yerine yeni event). Mevcut imzayı silmek/değiştirmek yasak → kimsenin kodu kırılmaz.
3. Değişikliği **sözleşmenin sahibi** yapar (Bölüm 9.1 tablosu), aynı PR'da stub'ı da günceller.

### 1.5 Entegrasyon günleri
Bağımsız çalışılsa da her **sprint sonunda 1 entegrasyon günü** var: herkes `develop`'u çeker, stub'ları silinmiş gerçek implementasyonlarla uçtan uca akışı dener (Bölüm 14).

---

## 2. Proje Tanımı ve Kapsam

### 2.1 Problem
Müteahhitler ve yapı malzemesi tedarikçilerinin elinde proje sonrası veya fazla alımdan kalan malzeme kalıyor; başka firmalar aynı spesifikasyonda malzemeye ihtiyaç duyuyor. Bugün bu iş "fotoğraf + telefon numarası" ile yürüyor: miktar, durum, konum, fiyat ve uygunluk net değil; aynı malzemeyi iki alıcı aynı anda "aldım" sanabiliyor.

### 2.2 Çözüm
SurplusLoop; satıcının **yapılandırılmış ilan** açtığı, alıcının **arayıp filtreleyip belirli bir miktarı rezerve ettiği**, tarafların **satış anlaşmasını kaydettiği** ve işlemin **belgelenmiş teslimat → tamamlanma** ile kapandığı bir pazaryeridir. Platform envanterin sahibi değildir; işlemi koordine eder ve **yapılandırılabilir komisyon** hesaplar.

### 2.3 Malzeme kategorisi: Nervürlü inşaat demiri (rebar)
| Alan | Değerler |
|---|---|
| Çap (mm) | 8, 10, 12, 14, 16, 18, 20, 22, 25, 28, 32 |
| Çelik sınıfı | `B420C`, `B500C` |
| Boy tipi | `STANDARD_12M`, `CUT_PIECES` (+ ortalama boy m) |
| Durum | `NEW_UNUSED`, `SURPLUS_CLEAN`, `LIGHT_SURFACE_RUST`, `BENT_OR_CUT` |
| Sertifika | `hasMillCertificate` + PDF |
| Miktar | ton (3 ondalık) |
| Fiyat | TL/ton (2 ondalık) |
| Konum | il, ilçe, adres, (ops.) enlem/boylam |
| Sahiplik | sahip şirket + sahiplik beyanı + (ops.) fatura/irsaliye PDF |

Spesifikasyon alanları `RebarSpecification` (`@Embeddable`) içinde → yeni kategori eklemek kolay.

### 2.4 Roller
`SELLER` (ilan açar), `BUYER` (arar, rezerve eder, satın alır), `ADMIN` (kullanıcı askıya alma, komisyon, platform dashboard). Bir kullanıcı hem SELLER hem BUYER olabilir.

### 2.5 Ana iş akışı
```
Satıcı ilan oluşturur (DRAFT) → yayınlar (PUBLISHED → ekranda "Müsait")
   → kayıtlı araması eşleşen alıcılara bildirim
Alıcı arar → detay → X ton rezerve eder (Reservation PENDING; stok: reserved += X)
   → satıcı kabul (ACCEPTED) / ret (REJECTED → stok geri)
   → süre dolarsa EXPIRED (stok geri)
Satıcı kabul edilmiş rezervasyondan anlaşma önerir (PROPOSED)
   → alıcı onaylar (AGREED; rezervasyon CONVERTED; stok: reserved → sold; komisyon snapshot)
   → teslimat planlanır (DELIVERY_SCHEDULED) → kanıtla teslim (DELIVERED)
   → alıcı onaylar (COMPLETED; komisyon FINAL)
Stok tamamen satılınca ilan CLOSED ("Satıldı")
```

### 2.6 Kapsam dışı
Gerçek ödeme, gerçek kargo entegrasyonu, kısmi teslimat, iade, birden fazla kategori, mobil uygulama (responsive web yeterli), gerçek e-posta (MailHog ile simüle).

---

## 3. Hocanın İstedikleri — Teslim Kontrol Listesi

| # | İstenen | Sorumlu | Katkı | Nerede |
|---|---|---|---|---|
| 1 | Herkes anlamlı katkı + tüm sistemi anlama | Herkes | — | Git geçmişi, Bölüm 13 |
| 2 | Paydaş gereksinim toplama | **Yusuf** | Polat + herkes 1 görüşme | `docs/requirements/stakeholder-findings.md` |
| 3 | Endüstri ziyareti (+5 bonus), izinli | **Yusuf** | Polat | `docs/industry-visit/` |
| 4 | Bulguların gereksinimlere etkisi | **Yusuf** | Herkes kendi modülü | SRS bölüm 2 |
| 5 | AI kullanım kaydı + LLM sınırlamaları | **Yusuf** (birleştirme) | Herkes kendi logu | `docs/ai-log/` |
| 6 | Uçtan uca çalışan sistem | **Ferruh** (entegrasyon) | Herkes | Kod |
| 7 | OOP dil + framework | — | — | Java 21, Spring Boot, React |
| 8 | Kurulum/çalıştırma talimatı | **Ferruh** | Yusuf (kontrol) | `README.md` |
| 9 | UML: use-case, class, sequence (min.) | Yusuf (use-case), Ferruh (genel class), herkes (kendi sequence) | Herkes | `docs/uml/` |
| 10 | 2–3+ tasarım deseni | Seyyidziya, Polat, Furkan (+Ferruh, Yusuf) | — | Design doc |
| 11 | OOP, SOLID, modülerlik | Herkes | Ferruh (review) | Kod + Design doc |
| 12 | Git + katkı kaydı | Herkes | Ferruh | GitHub |
| 13 | Unit + integration test (normal + hata) | Herkes kendi modülü | **Yusuf** (e2e, rapor) | `backend/src/test/` |
| 14 | Güvenlik + veri doğrulama | Ferruh (altyapı) | Herkes | Kod + test raporu |
| 15 | Test raporu | **Yusuf** | Herkes kendi tablosu | `docs/test-report.md` |
| 16 | Ofiste demo + bireysel katkı | Herkes | — | Bölüm 21 |
| 17 | Hafta 15 ~10 dk sunum | **Yusuf** (koordinasyon) | Herkes konuşur | Bölüm 21 |

---

## 4. Teknoloji Yığını

| Katman | Teknoloji |
|---|---|
| Backend | **Java 21**, **Spring Boot 3.3.x** (Web, Data JPA, Security, Validation, Mail), Maven wrapper |
| DB | **PostgreSQL 16** (Docker), **Flyway** |
| Auth | JWT (jjwt 0.12.x) + BCrypt; dev/test'te ek olarak `X-Dev-User-Id` header'ı |
| API doküman | springdoc-openapi (`/swagger-ui.html`) |
| Test | JUnit 5, Mockito, AssertJ, MockMvc, **Testcontainers (PostgreSQL)**, JaCoCo |
| Frontend | **React 18 + TypeScript + Vite**, MUI v5, React Router, Axios, TanStack Query, react-hook-form + zod, dayjs, Recharts |
| Diğer | Docker Compose (postgres + mailhog), GitHub Actions CI, PlantUML |

**Herkes kurar:** JDK 21 (Temurin), Node.js 20 LTS, Docker Desktop, Git, IntelliJ IDEA (veya VS Code), PlantUML eklentisi.

---

## 5. Repo ve Klasör Yapısı (Sahiplik Haritası)

```
surplusloop/
├── README.md, docker-compose.yml, .editorconfig            [Ferruh]
├── .github/ (ci.yml, CODEOWNERS, PR şablonu)               [Ferruh]
├── backend/
│   ├── pom.xml                                             [Ferruh]
│   └── src/
│       ├── main/java/com/surplusloop/
│       │   ├── SurplusLoopApplication.java                 [Ferruh]
│       │   ├── config/                                     [Ferruh]
│       │   ├── common/                                     [Ferruh]  BaseEntity, exception'lar, ApiError, PageResponse
│       │   ├── contracts/                                  [Ek B — sahibi tabloda; değişiklik Bölüm 1.4]
│       │   │   ├── user/        → Ferruh
│       │   │   ├── audit/       → Ferruh
│       │   │   ├── file/        → Ferruh
│       │   │   ├── listing/     → Seyyidziya
│       │   │   ├── stock/       → Emircan
│       │   │   ├── reservation/ → Emircan
│       │   │   ├── agreement/   → Furkan
│       │   │   ├── commission/  → Furkan
│       │   │   ├── notification/→ Polat
│       │   │   └── events/      → her event'in yayıncısı
│       │   ├── auth/, user/, audit/, file/                 [Ferruh]
│       │   ├── listing/                                    [Seyyidziya]
│       │   ├── search/, notification/                      [Polat]
│       │   ├── stock/, reservation/                        [Emircan]
│       │   ├── agreement/, commission/                     [Furkan]
│       │   └── dashboard/                                  [Yusuf]
│       ├── main/resources/
│       │   ├── application.yml, application-dev.yml        [Ferruh]
│       │   ├── application-test.yml                        [Ferruh]
│       │   ├── db/migration/<isim>/                        [her kişi kendi klasörü]
│       │   ├── db/views/                                   R__ (repeatable) view dosyaları: R__polat_*.sql [Polat], R__yusuf_*.sql [Yusuf]
│       │   └── db/dev-seed/                                R__seed_<sıra>_<isim>.sql [her kişi kendi dosyası]
│       └── test/
│           ├── java/com/surplusloop/
│           │   ├── support/                                [Ferruh — 1. gün kiti] AbstractIntegrationTest
│           │   ├── <modül>/                                [modül sahibi]
│           │   └── e2e/                                    [Yusuf]
│           └── resources/sql/<isim>/                       [her kişi kendi test fixture SQL'leri]
├── frontend/
│   ├── package.json, vite.config.ts                        [Ferruh]
│   └── src/
│       ├── app/, shared/                                   [Ferruh]  (shared/contracts.ts — Ek E)
│       └── features/
│           ├── auth/, admin-users/                         [Ferruh]
│           ├── listing/                                    [Seyyidziya]
│           ├── search/, notification/                      [Polat]
│           ├── reservation/                                [Emircan]
│           ├── agreement/, commission/                     [Furkan]
│           └── dashboard/, home/                           [Yusuf]
└── docs/
    ├── requirements/ (SRS.md, stakeholder-findings.md)     [Yusuf]
    │   └── modules/<isim>.md                               [herkes kendi]
    ├── design/ (design-document.md, architecture.md)       [Ferruh]
    │   ├── concurrency.md                                  [Emircan]
    │   └── patterns/<desen>.md                             [desen sahibi]
    ├── uml/<isim>-*.puml                                   [herkes kendi — dosya adı isimle başlar]
    ├── test-report.md                                      [Yusuf]
    ├── test-report/<isim>.md                               [herkes kendi]
    ├── ai-log/<isim>.md, ai-log/screenshots/<isim>/        [herkes kendi]
    ├── ai-log/AI-USE-LOG.md                                [Yusuf]
    ├── industry-visit/, presentation/                      [Yusuf]
    └── PLAN.md                                             [bu dosya — Ferruh]
```

### 5.1 Backend modülü iç yapısı (herkes aynı)
```
<modul>/
├── api/             Controller + dto/ (request/response)
├── application/     Servis interface + Impl, mapper, event listener'lar
├── domain/          Entity, enum, state/strategy sınıfları, domain kuralları
└── infrastructure/  Repository'ler, dış adaptörler
```
- Controller sadece HTTP ↔ DTO; iş mantığı serviste. Entity API'den dönmez.
- Başka modülün **sadece `contracts/` paketini** import edebilirsin. `listing.domain.Listing` gibi başkasının iç sınıfını import etmek **yasak** (review'da reddedilir). → Bu kural bağımsızlığın garantisi.

### 5.2 Frontend feature yapısı
```
features/<modul>/
├── api.ts       axios çağrıları (VITE_USE_MOCKS=true ise mocks.ts'den döner)
├── mocks.ts     sahte veri (Ek D ID'leriyle uyumlu)
├── types.ts     modüle özel tipler (ortak tipler shared/contracts.ts'te)
├── routes.tsx   export const <modul>Routes: RouteObject[]
├── pages/
└── components/
```
- Başka feature'dan **sadece Ek E'de listelenen export edilmiş bileşenler** import edilebilir.

### 5.3 Frontend route listesi
| Route | Sayfa | Rol | Sahip |
|---|---|---|---|
| `/` | Ana sayfa | Herkes | Yusuf |
| `/login`, `/register`, `/profile` | Giriş, kayıt, profil | — | Ferruh |
| `/admin/users` | Kullanıcı yönetimi | ADMIN | Ferruh |
| `/listings/new`, `/listings/:id/edit` | İlan formu | SELLER | Seyyidziya |
| `/listings/:id` | İlan detayı | Herkes | Seyyidziya |
| `/my/listings` | İlanlarım | SELLER | Seyyidziya |
| `/search` | Arama | Herkes | Polat |
| `/my/saved-searches` | Kayıtlı aramalar | BUYER | Polat |
| `/notifications` | Bildirimler | Giriş | Polat |
| `/my/reservations` | Rezervasyonlarım | BUYER | Emircan |
| `/my/incoming-reservations` | Gelen rezervasyonlar | SELLER | Emircan |
| `/agreements/new?reservationId=` | Anlaşma önerisi | SELLER | Furkan |
| `/agreements/:id` | Anlaşma detayı | Taraflar/ADMIN | Furkan |
| `/my/transactions` | İşlemlerim | Giriş | Furkan |
| `/admin/commission` | Komisyon ayarları | ADMIN | Furkan |
| `/dashboard` | Satıcı/alıcı panosu | Giriş | Yusuf |
| `/admin/dashboard` | Platform panosu | ADMIN | Yusuf |

---

## 6. Veri Modeli (Tablolar ve Sahipleri)

> Tam SQL **Ek A**'da. Burada sadece sahiplik ve kurallar.

### 6.1 Ortak kurallar
- Para `NUMERIC(14,2)` ↔ `BigDecimal` (scale 2, HALF_UP). Miktar (ton) `NUMERIC(12,3)` ↔ `BigDecimal` (scale 3).
- Enum'lar `VARCHAR` (`@Enumerated(EnumType.STRING)`). Zaman `TIMESTAMPTZ` ↔ `Instant`.
- Hibernate `ddl-auto: validate` → tabloları **sadece Flyway** oluşturur.
- Başkasının tablosuna **kod içinden yazmak yasak**; sadece onun `contracts/` servisini çağır. (İstisna: test fixture SQL'leri ve dev seed — Bölüm 1.2 K5.) Başkasının tablosundan **okumak** için de kontrat servisini kullan; rapor/arama için ise kendi **VIEW**'ini yaz (Polat, Yusuf).

### 6.2 Tablo sahipliği
| Tablo | Sahip | Açıklama |
|---|---|---|
| `companies`, `users`, `user_roles` | Ferruh | Kullanıcı ve şirket |
| `status_history` | Ferruh | Değiştirilemez durum geçmişi (sadece INSERT) |
| `stored_files` | Ferruh | Yüklenen dosyalar (foto, PDF, teslimat kanıtı) |
| `listings`, `listing_photos`, `listing_documents` | Seyyidziya | İlan ve spesifikasyon (**miktar YOK** — stok Emircan'da) |
| `listing_stocks` | **Emircan** | İlan başına toplam/rezerve/satılan ton + **kilitlenen satır** |
| `reservations` | Emircan | Rezervasyonlar |
| `saved_searches`, `notifications` | Polat | |
| `sale_agreements`, `deliveries`, `commission_configs`, `commission_records` | Furkan | |
| VIEW `v_listing_search` | Polat | listings + listing_stocks + companies birleşimi (arama) |
| VIEW `v_dash_*` | Yusuf | Dashboard sorguları |

### 6.3 Neden stok ayrı tablo ve Emircan'da?
Projenin ana zorluğu "aynı miktarı iki alıcının aynı anda rezerve etmemesi". Kilitlenen satır (`listing_stocks`), miktar kuralları ve rezervasyon aynı kişide olunca:
- Emircan, Seyyidziya'nın listing kodunu hiç beklemeden eşzamanlılık çözümünü yazar ve test eder.
- Seyyidziya ilanın **içeriğiyle** (spesifikasyon, foto, yaşam döngüsü) ilgilenir; miktar için sadece `StockService.initialize/changeTotal/get` çağırır.
- Tek sorumluluk ilkesi (SRP) — Design doc'ta örnek olarak anlatılır.

### 6.4 Flyway kuralları
| Kişi | Klasör | Versiyon aralığı |
|---|---|---|
| Ferruh | `db/migration/ferruh/` | `V1_01`–`V1_99` |
| Seyyidziya | `db/migration/seyyidziya/` | `V2_01`–`V2_99` |
| Polat | `db/migration/polat/` | `V3_01`–`V3_99` |
| Emircan | `db/migration/emircan/` | `V4_01`–`V4_99` |
| Furkan | `db/migration/furkan/` | `V5_01`–`V5_99` |
| Yusuf | `db/migration/yusuf/` | `V6_01`–`V6_99` (muhtemelen hiç gerekmez) |

- `V*_01__init_*.sql` dosyaları 1. gün kitinde Ek A'dan gelir. Sonraki değişiklikler `V*_02`, `V*_03`...
- Push edilmiş migration **asla değiştirilmez**. `out-of-order: true` açık.
- **View'ler** `db/views/R__<isim>_<ad>.sql` (repeatable — tüm tablolar oluştuktan sonra çalışır; değiştirince yeniden oluşur, `CREATE OR REPLACE VIEW` kullan).
- **Dev seed** `db/dev-seed/R__seed_<sıra>_<isim>.sql` — sadece `dev` profilinde yüklenir (Ek D). Sıra: `10_ferruh`, `20_seyyidziya`, `30_emircan`, `40_furkan`, `50_polat`.
- Lokal DB bozulursa: `docker compose down -v && docker compose up -d`.

---

## 7. Durum Makineleri ve İş Kuralları

### 7.1 İlan yaşam döngüsü — **Seyyidziya** (State deseni)
İlan iki boyutlu düşünülür: **yaşam döngüsü** (Seyyidziya, `listings.lifecycle`) ve **stok** (Emircan, `listing_stocks`). Kullanıcının gördüğü durum (`displayStatus`) ikisinden hesaplanır.

```
          publish()                withdraw()
  DRAFT ───────────► PUBLISHED ───────────────► WITHDRAWN
                        │  ▲                        │
                        │  └──── republish() ───────┘
                        │
                        └── ListingSoldOutEvent (Emircan yayınlar) ──► CLOSED
```
| Lifecycle | İzinli | Yasak |
|---|---|---|
| `DRAFT` | düzenle (her alan), foto/belge, yayınla, sil | — |
| `PUBLISHED` | açıklama/fiyat/min sipariş düzenle, toplam miktarı değiştir (`StockService.changeTotal`), geri çek | spesifikasyon (çap/sınıf) değiştirme, silme |
| `WITHDRAWN` | republish (stokta available > 0 ise), düzenle | — |
| `CLOSED` | hiçbir şey (salt okunur) | her şey |

**Yayınlama ön şartları:** başlık, spesifikasyon, fiyat, şehir dolu; `ownershipDeclared = true`; en az 1 fotoğraf; `minOrderTon ≤ totalTon` (`StockService.get` ile).
**Geri çekme şartı:** `stock.reservedTon == 0` (aktif rezervasyon varsa 409 `HAS_ACTIVE_RESERVATIONS`).

**`displayStatus` hesaplama** (`ListingStatusResolver`, Seyyidziya):
| Koşul (sırayla) | displayStatus |
|---|---|
| lifecycle = DRAFT | `DRAFT` |
| lifecycle = WITHDRAWN | `WITHDRAWN` |
| lifecycle = CLOSED veya sold = total | `SOLD` |
| available = 0 ve reserved > 0 | `RESERVED` |
| diğer | `AVAILABLE` |

### 7.2 Stok kuralları — **Emircan**
`available = total − reserved − sold`. DB'de `CHECK (reserved + sold <= total)` ve `CHECK (reserved >= 0 AND sold >= 0)`.
| İşlem | Çağıran | Etki |
|---|---|---|
| `initialize(listingId, total)` | Seyyidziya (ilan oluşturulunca) | satır oluştur |
| `changeTotal(listingId, newTotal)` | Seyyidziya | `newTotal ≥ reserved + sold` değilse 409 `TOTAL_BELOW_COMMITTED` |
| reserve / release | Emircan (içeride) | reserved ± q |
| `ReservationLifecycleService.markConverted` | Furkan | reserved −= q, sold += q (Emircan'ın kodu yapar) |
| `revertSale(listingId, q)` | Furkan (AGREED iptalinde) | sold −= q |
| sold == total olduğunda | Emircan | `ListingSoldOutEvent` yayınlar → Seyyidziya lifecycle'ı CLOSED yapar |

**Her miktar değişikliği önce satırı kilitler** (`SELECT ... FOR UPDATE`, Bölüm 10.2).

### 7.3 Rezervasyon — **Emircan**
```
                accept() (satıcı)            markConverted() (Furkan'ın AGREED işleminde)
 PENDING ────────────────────► ACCEPTED ───────────────────────────► CONVERTED
   │ reject()/cancel()/süre       │ cancel()/süre
   ▼                              ▼
 REJECTED / CANCELLED / EXPIRED (stok iade)
```
| Kural | Hata kodu |
|---|---|
| R1 Kendi ilanını rezerve edemez | 403 `OWN_LISTING` |
| R2 `minOrder ≤ q ≤ available` | 409 `BELOW_MIN_ORDER` / `INSUFFICIENT_QUANTITY` |
| R3 İlan PUBLISHED olmalı | 409 `LISTING_NOT_AVAILABLE` |
| R4 Aynı alıcı + aynı ilan → tek aktif (PENDING/ACCEPTED) | 409 `DUPLICATE_ACTIVE_RESERVATION` |
| R5 Askıdaki kullanıcı rezerve edemez | 403 `ACCOUNT_SUSPENDED` |
| R6 Süre: PENDING 24 saat, ACCEPTED 72 saat (`application.yml`) | zamanlayıcı → EXPIRED |
| R7 Geçersiz durum geçişi | 409 `INVALID_STATE_TRANSITION` |

### 7.4 Satış anlaşması — **Furkan** (State)
```
 PROPOSED ─confirm() alıcı─► AGREED ─scheduleDelivery() satıcı─► DELIVERY_SCHEDULED ─recordDelivery() satıcı+kanıt─► DELIVERED ─complete() alıcı─► COMPLETED
    │ cancel()                 │ cancel()                           │ cancel()
    ▼                          ▼                                    ▼
 CANCELLED                 CANCELLED (stok revertSale, komisyon VOIDED)
```
| Geçiş | Yan etki |
|---|---|
| oluştur → PROPOSED | sadece ACCEPTED rezervasyondan (`getAcceptedForAgreement`); komisyon önizleme |
| → AGREED | **tek transaction:** `reservationLifecycle.markConverted(id)` + komisyon snapshot + `CommissionRecord(ESTIMATED)` |
| PROPOSED → CANCELLED | rezervasyon ACCEPTED kalır |
| AGREED/DELIVERY_SCHEDULED → CANCELLED | `stockService.revertSale` + komisyon VOIDED, gerekçe zorunlu |
| → COMPLETED | komisyon FINAL |
| DELIVERED/COMPLETED → iptal | yok (409) |

### 7.5 Komisyon — **Furkan** (Strategy)
| Strateji | Parametre | Hesap |
|---|---|---|
| `PERCENTAGE` | `{"rate":0.03}` | tutar × 0.03 |
| `TIERED` | `{"tiers":[{"upTo":100000,"rate":0.04},{"upTo":500000,"rate":0.03},{"upTo":null,"rate":0.02}]}` | tutarın düştüğü dilimin oranı |
| `FIXED_PLUS_PERCENTAGE` | `{"fixed":250,"rate":0.015}` | 250 + tutar × 0.015 |

Varsayılan: PERCENTAGE 0.03, ödeyen SELLER. Aynı anda tek aktif config. AGREED anında snapshot → sonradan config değişse eski işlem değişmez.

---

## 8. API Sözleşmesi

### 8.1 Genel kurallar
- Taban `/api`, JSON camelCase. `Authorization: Bearer <JWT>` (dev/test'te alternatif: `X-Dev-User-Id` + `X-Dev-Roles`, Ek C.3).
- Yetki: **metot seviyesinde** `@PreAuthorize("hasRole('SELLER')")` → kimse `SecurityConfig`'e dokunmaz. Açık yollar: `/api/auth/**`, `GET /api/listings/**`, `GET /api/search/**`, `GET /api/files/**`, `GET /api/commission/preview`, swagger.
- Sahiplik kontrolü serviste → `ForbiddenException`.
- Sayfalama: `?page=0&size=20&sort=...` → `PageResponse<T>{content,page,size,totalElements,totalPages}`.
- Hata formatı (`GlobalExceptionHandler`):
```json
{ "timestamp":"2026-12-20T10:15:30Z", "status":409, "code":"INSUFFICIENT_QUANTITY",
  "message":"Requested 5.000 t but only 3.200 t is available.",
  "path":"/api/listings/1001/reservations", "fieldErrors":[] }
```
| Exception | HTTP |
|---|---|
| Bean Validation / `ValidationException` | 400 |
| `UnauthorizedException` | 401 |
| `ForbiddenException` | 403 |
| `NotFoundException` | 404 |
| `ConflictException(code)` | 409 |
| `ObjectOptimisticLockingFailureException` | 409 `CONCURRENT_MODIFICATION` |

### 8.2 Ferruh — Auth, User, Audit, File
| Metot | Yol | Rol |
|---|---|---|
| POST | `/api/auth/register` | misafir |
| POST | `/api/auth/login` → `{token, user}` | misafir |
| GET/PUT | `/api/users/me` | giriş |
| PUT | `/api/users/me/password` | giriş |
| GET | `/api/admin/users?q=` | ADMIN |
| PATCH | `/api/admin/users/{id}/status` | ADMIN |
| GET | `/api/audit/{entityType}/{entityId}` | taraf/ADMIN |
| POST | `/api/files` (multipart) → `StoredFileInfo` | giriş |
| GET | `/api/files/{id}` | herkes (belgeler: giriş) |

### 8.3 Seyyidziya — Listing
| Metot | Yol | Rol |
|---|---|---|
| POST | `/api/listings` (DRAFT; body'de `totalQuantityTon` → `StockService.initialize`) | SELLER |
| PUT | `/api/listings/{id}` | sahibi |
| DELETE | `/api/listings/{id}` (sadece DRAFT) | sahibi |
| POST | `/api/listings/{id}/publish` · `/withdraw` · `/republish` | sahibi |
| GET | `/api/listings/{id}` → `ListingDetailResponse` (spesifikasyon + stok + displayStatus + fotoğraflar + belgeler + satıcı + `allowedActions[]`) | herkes |
| GET | `/api/listings/mine?displayStatus=` | SELLER |
| GET | `/api/listings/latest?limit=6` | herkes |
| GET | `/api/listings/meta` (enum listeleri) | herkes |
| POST/DELETE | `/api/listings/{id}/photos[/{photoId}]` (max 8) | sahibi |
| POST | `/api/listings/{id}/documents` (`docType`) | sahibi |

### 8.4 Polat — Search, Saved Search, Notification
| Metot | Yol | Rol |
|---|---|---|
| GET | `/api/search/listings?q=&diameterMm=16&diameterMm=20&steelGrade=&condition=&lengthType=&city=&district=&minAvailableTon=&maxUnitPrice=&hasMillCertificate=&sort=price_asc|price_desc|newest|quantity_desc&page=&size=` (sadece displayStatus AVAILABLE) | herkes |
| POST/GET | `/api/saved-searches` (max 10/kullanıcı) | BUYER |
| PATCH/DELETE | `/api/saved-searches/{id}` | sahibi |
| GET | `/api/notifications?unreadOnly=` | giriş |
| GET | `/api/notifications/unread-count` | giriş |
| PATCH | `/api/notifications/{id}/read` · `/api/notifications/read-all` | giriş |

### 8.5 Emircan — Stock, Reservation
| Metot | Yol | Rol |
|---|---|---|
| GET | `/api/stocks/{listingId}` → `StockSnapshot` | herkes |
| POST | `/api/listings/{listingId}/reservations` `{quantityTon, buyerNote}` | BUYER |
| GET | `/api/reservations/mine?status=` | BUYER |
| GET | `/api/reservations/incoming?status=&listingId=` | SELLER |
| GET | `/api/reservations/{id}` | taraflar |
| POST | `/api/reservations/{id}/accept` | ilan sahibi |
| POST | `/api/reservations/{id}/reject` `{reason}` | ilan sahibi |
| POST | `/api/reservations/{id}/cancel` `{reason}` | taraflar |

### 8.6 Furkan — Agreement, Commission
| Metot | Yol | Rol |
|---|---|---|
| POST | `/api/reservations/{id}/agreement` | ilan sahibi |
| GET | `/api/agreements/{id}` | taraflar/ADMIN |
| GET | `/api/agreements/mine?role=SELLER|BUYER&status=` | giriş |
| POST | `/api/agreements/{id}/confirm` | alıcı |
| POST | `/api/agreements/{id}/schedule-delivery` `{scheduledDate, carrierName, vehiclePlate}` | satıcı |
| POST | `/api/agreements/{id}/deliver` `{deliveredQuantityTon, receiverName, proofFileId, notes}` | satıcı |
| POST | `/api/agreements/{id}/complete` | alıcı |
| POST | `/api/agreements/{id}/cancel` `{reason}` | taraflar |
| GET | `/api/commission/preview?amount=` | herkes |
| GET/POST | `/api/admin/commission-config` | ADMIN |
| GET | `/api/admin/commissions?status=&from=&to=` | ADMIN |

### 8.7 Yusuf — Dashboard
| Metot | Yol | Rol |
|---|---|---|
| GET | `/api/dashboard/seller` | SELLER |
| GET | `/api/dashboard/buyer` | BUYER |
| GET | `/api/admin/dashboard` | ADMIN |
| GET | `/api/admin/reports/transactions.csv?from=&to=` | ADMIN |

---

## 9. Modüller Arası İletişim

### 9.1 Kontrat servisleri (kod Ek B'de, stub'lar Ek C'de)
| Arayüz (`contracts/...`) | Sahibi | Kim çağırır |
|---|---|---|
| `CurrentUserProvider` | Ferruh | Herkes |
| `UserQueryService` | Ferruh | Seyyidziya, Emircan, Polat, Furkan, Yusuf |
| `AuditService` | Ferruh | Seyyidziya, Emircan, Furkan |
| `FileStorageService` | Ferruh | Seyyidziya, Furkan |
| `ListingQueryService` | Seyyidziya | Emircan, Polat, Furkan, Ferruh (audit taraf kontrolü) |
| `StockService` | Emircan | Seyyidziya, Furkan, Polat (eşleşmede available) |
| `ReservationLifecycleService` | Emircan | Furkan, Ferruh |
| `AgreementQueryService` | Furkan | Ferruh |
| `CommissionCalculator` | Furkan | Furkan |
| `NotificationType` (enum) | Polat | Polat |

### 9.2 Domain event'leri (Observer) — `contracts/events/`
Dinleyiciler `@TransactionalEventListener(phase = AFTER_COMMIT)` kullanır → işlem rollback olursa bildirim gitmez.

| Event | Yayıncı | Dinleyen |
|---|---|---|
| `ListingPublishedEvent` | Seyyidziya | Polat (eşleşme) |
| `ListingWithdrawnEvent` | Seyyidziya | — (opsiyonel) |
| `ListingSoldOutEvent` | Emircan | Seyyidziya (CLOSED), Polat (opsiyonel) |
| `UserSuspendedEvent` | Ferruh | Polat |
| `ReservationCreatedEvent`, `ReservationAcceptedEvent`, `ReservationRejectedEvent`, `ReservationCancelledEvent`, `ReservationExpiredEvent` | Emircan | Polat |
| `AgreementProposedEvent`, `AgreementConfirmedEvent`, `DeliveryScheduledEvent`, `DeliveryRecordedEvent`, `TransactionCompletedEvent`, `TransactionCancelledEvent` | Furkan | Polat |

**Bağımsız test:** Dinleyici yazan kişi testinde event'i `applicationEventPublisher.publishEvent(new ...)` ile kendisi yayınlar → yayıncının kodunu beklemez.

### 9.3 Frontend paylaşılan bileşenler (Ek E)
| Bileşen | Sahibi | Kim yerleştirir |
|---|---|---|
| `<NotificationBell/>` | Polat | Navbar (Ferruh, kitte yerleşik) |
| `<ReservePanel listing={ListingDetail}/>` | Emircan | İlan detay (Seyyidziya) |
| `<CommissionPreview amount={number}/>` | Furkan | İlan detay (Seyyidziya), anlaşma formu (Furkan) |
| `<ListingCard listing={ListingSummary}/>` | Seyyidziya | Arama (Polat), ana sayfa (Yusuf) |
| `<StatusTimeline entityType entityId/>`, `<StatusChip/>`, `<MoneyText/>`, `<TonText/>` | Ferruh | Herkes |

Kitte hepsi **çalışan basit placeholder** olarak gelir; sahibi istediği zaman içini doldurur, props değişmez.

---

## 10. Tasarım Desenleri

| # | Desen | Sahibi | Nerede | Neden |
|---|---|---|---|---|
| 1 | **State** | Seyyidziya | `listing/domain/state/`: `ListingLifecycleState` (interface: `edit`, `publish`, `withdraw`, `republish`, `close`, `delete`, `editableFields()`), `DraftState`, `PublishedState`, `WithdrawnState`, `ClosedState`, `ListingStateFactory` | Davranış yaşam döngüsüne göre değişiyor; `switch` yerine her durum kendi kurallarını taşır (Open/Closed). |
| 2 | **Strategy** | Furkan | `commission/domain/`: `CommissionStrategy`, `PercentageCommissionStrategy`, `TieredCommissionStrategy`, `FixedPlusPercentageCommissionStrategy`, `CommissionStrategyResolver` | Komisyon yöntemi koda dokunmadan admin panelinden değişir. |
| 3 | **Observer** | Polat (dinleyici) + Seyyidziya/Emircan/Furkan/Ferruh (yayıncı) | Spring event'leri + `NotificationEventListener`, `ListingMatchListener`, Seyyidziya'nın `ListingSoldOutListener`'ı | Modüller birbirini tanımadan haberleşir; bağımsız çalışmanın da temeli. |
| 4 | **Specification** | Polat | `search/infrastructure/ListingSearchSpecifications` + `SearchCriteriaMatcher` (arama ve eşleşme aynı kriterleri kullanır) | Dinamik, birleştirilebilir, ayrı test edilebilir filtreler. |
| 5 | **Factory** | Polat | `NotificationChannelFactory` → `InAppNotificationChannel`, `EmailNotificationChannel` | Yeni kanal (SMS) eklemek kolay. |
| 6 | State (işlem) | Furkan | `AgreementTransitionPolicy` (geçiş tablosu + kim yapabilir) | Geçiş kuralları tek yerde. |
| 7 | Chain of Responsibility | Ferruh | Security filter zinciri: `DevHeaderAuthenticationFilter` → `JwtAuthenticationFilter` | Her filtre bir kimlik yöntemini dener, olmazsa sonrakine geçer. |
| 8 | Builder / Template Method | Yusuf | `ReportExporter` (abstract `export()` iskeleti → `CsvTransactionExporter`), test verisi builder'ları | Rapor formatı eklemek kolay; test tekrarını azaltır. |

### 10.1 SOLID (Design doc — herkes kendi örneğini yazar)
- **S:** Listing içeriği (Seyyidziya) ve stok (Emircan) ayrı modüllerde; Controller/Service/Repository ayrımı.
- **O:** Yeni komisyon stratejisi, bildirim kanalı, lifecycle durumu → yeni sınıf, mevcut kod değişmez.
- **L:** Tüm `CommissionStrategy` ve `ListingLifecycleState` implementasyonları birbirinin yerine geçer.
- **I:** `ListingQueryService` (okuma) ile `StockService` (miktar) ayrı; Polat yazma metotlarını görmez.
- **D:** Modüller `contracts/` arayüzlerine bağımlı; stub ↔ gerçek implementasyon değişimi bunun canlı kanıtı.

### 10.2 Eşzamanlılık çözümü (Emircan)
```java
// reservation/application/ReservationServiceImpl.java
@Transactional
public ReservationResponse create(Long listingId, CreateReservationRequest req) {
    Long buyerId = currentUser.currentUserId();
    ListingSummary listing = listingQuery.getSummary(listingId);          // contract (stub veya gerçek)
    ListingStock stock = stockRepository.findByListingIdForUpdate(listingId) // SELECT ... FOR UPDATE
            .orElseThrow(() -> new NotFoundException("Stock not found"));
    // ↓ aynı ilan için ikinci istek, ilki commit/rollback olana kadar burada BEKLER
    rules.validate(listing, stock, buyerId, req.quantityTon());          // R1–R5, available kilitli satırdan
    stock.reserve(req.quantityTon());
    Reservation r = reservationRepository.save(Reservation.pending(listing, buyerId, req, clock, ttl));
    audit.record(EntityType.RESERVATION, r.getId(), null, "PENDING", buyerId, null);
    events.publishEvent(new ReservationCreatedEvent(r.getId(), listingId, buyerId, listing.sellerId(), r.getQuantityTon()));
    return mapper.toResponse(r, listing);
}
```
```java
// stock/infrastructure/ListingStockRepository.java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@QueryHints(@QueryHint(name = "jakarta.persistence.lock.timeout", value = "3000"))
@Query("select s from ListingStock s where s.listingId = :listingId")
Optional<ListingStock> findByListingIdForUpdate(@Param("listingId") Long listingId);
```
**3 katmanlı savunma:** (1) pessimistic lock; (2) `@Version` optimistic lock; (3) DB `CHECK (reserved + sold <= total)`.
**Kanıt testi:** 10 tonluk stok, 10 paralel alıcı × 3 ton → tam 3 başarı, 7 × 409, `reserved = 9.000`.

---

## 11. Ortak Kodlama, Git ve Çakışma Önleme Kuralları

### 11.1 Branch'ler
- `main` (korumalı; sprint sonu tag'leri), `develop` (korumalı; PR ile).
- `feature/<isim>/<konu>`, `fix/<isim>/<konu>`, `docs/<isim>/<konu>`, `test/<isim>/<konu>`.

### 11.2 Akış
```bash
git checkout develop && git pull
git checkout -b feature/<isim>/<konu>
# çalış, küçük commit'ler
git fetch origin && git rebase origin/develop
cd backend && ./mvnw verify && cd ../frontend && npm run lint && npm run build
git push -u origin feature/<isim>/<konu>
# PR → develop, şablonu doldur, 1 onay + CI yeşil → "Create a merge commit"
```
- PR < 400 satır ideal, en geç 2 günde bir push. Kendi PR'ını kendin merge etme.

### 11.3 Reviewer eşleşmesi
| PR sahibi | Reviewer | Neden |
|---|---|---|
| Ferruh | Yusuf | Yusuf güvenlik testlerini yazıyor |
| Yusuf | Ferruh | |
| Polat | Furkan | Furkan'ın event'lerini Polat dinliyor |
| Furkan | Polat | |
| Emircan | Seyyidziya | Stok ↔ ilan ilişkisi |
| Seyyidziya | Emircan | |

### 11.4 Commit mesajı
`<tip>(<modül>): <açıklama>` — tip: `feat|fix|test|docs|refactor|chore`; modül: `auth|user|audit|file|listing|stock|reservation|search|notification|agreement|commission|dashboard|contracts|infra|frontend|docs`.
Herkes **kendi hesabından** commit atar (`git config user.name/user.email`). Pair programming'de `Co-authored-by:` satırı.

### 11.5 Paylaşılan dosyalar (sadece Ferruh; istek için Issue, etiket `shared-file`, 24 saatte karşılanır)
`pom.xml`, `package.json`, `application*.yml`, `SecurityConfig`, `GlobalExceptionHandler`, `common/*`, `app/*`, `shared/*`, `docker-compose.yml`, `ci.yml`. Kitte bilinen tüm bağımlılıklar baştan eklenir.

### 11.6 `CODEOWNERS`
```
/backend/src/main/java/com/surplusloop/listing/            @seyyidziya-gh
/backend/src/main/java/com/surplusloop/contracts/listing/  @seyyidziya-gh
/backend/src/main/java/com/surplusloop/stock/              @emircan-gh
/backend/src/main/java/com/surplusloop/reservation/        @emircan-gh
/backend/src/main/java/com/surplusloop/contracts/stock/    @emircan-gh
/backend/src/main/java/com/surplusloop/contracts/reservation/ @emircan-gh
/backend/src/main/java/com/surplusloop/search/             @polat-gh
/backend/src/main/java/com/surplusloop/notification/       @polat-gh
/backend/src/main/java/com/surplusloop/agreement/          @furkan-gh
/backend/src/main/java/com/surplusloop/commission/         @furkan-gh
/backend/src/main/java/com/surplusloop/dashboard/          @yusuf-gh
/backend/src/test/java/com/surplusloop/e2e/                @yusuf-gh
/frontend/src/features/listing/                            @seyyidziya-gh
/frontend/src/features/reservation/                        @emircan-gh
/frontend/src/features/search/  /frontend/src/features/notification/  @polat-gh
/frontend/src/features/agreement/ /frontend/src/features/commission/  @furkan-gh
/frontend/src/features/dashboard/ /frontend/src/features/home/        @yusuf-gh
/docs/requirements/ /docs/test-report.md /docs/ai-log/AI-USE-LOG.md   @yusuf-gh
*                                                          @ferruh-gh
```
(GitHub kullanıcı adlarını Ferruh doldurur.)

### 11.7 Kod standartları
- Kod İngilizce, arayüz metinleri Türkçe.
- Constructor injection; entity'de `@Data` yok; `System.out` yok → `@Slf4j`; sihirli sayı yok.
- Frontend: `any` yok; API çağrısı sadece `features/<modul>/api.ts`'de.
- AI yardımlı bloklara: `// AI-assisted: docs/ai-log/<isim>.md#AI-<isim>-NN`.

### 11.8 İletişim
GitHub Projects Kanban (`Backlog → To Do → In Progress → Review → Done`) + grup sohbeti + haftada 2 kısa toplantı (15 dk).

---

## 12. KİŞİ BAZLI GÖREVLER

> Her bölüm: **Sorumluluk → Backend → Frontend → Testler → Doküman/UML → Sunum → Kabul kriterleri.**
> Herkes ilk gün kitten sonra **kimseyi beklemeden** kendi listesine başlar. Başka modülün gerçek implementasyonu yoksa stub (Ek C) zaten çalışıyordur; unit testte Mockito kullan.

---

### 12.1 FERRUH — Takım Lideri · 1. Gün Kiti · Auth/User · Audit · File

**Sorumluluk:** Herkesi bağımsız yapan 1. gün kitini kurar; kimlik doğrulama, kullanıcı/şirket, admin kullanıcı yönetimi, değiştirilemez durum geçmişi, dosya yükleme; entegrasyon ve README.

#### A) 1. GÜN KİTİ (en geç 1. günün sonunda `develop`'ta — herkes bunu bekliyor)
- [ ] GitHub repo, ekip, `main` + `develop` branch protection, `CODEOWNERS`, PR şablonu (Ne yapıldı / Nasıl test edildi / Ekran görüntüsü / AI kullanıldı mı?), Issue şablonları, Kanban panosu.
- [ ] `docker-compose.yml`: `postgres:16` (db `surplusloop`, kullanıcı/şifre `surplus`/`surplus`, 5432, volume), `mailhog` (1025/8025).
- [ ] Spring Boot iskeleti + **tüm bağımlılıklar** (Web, JPA, Security, Validation, Mail, PostgreSQL, Flyway, Lombok, springdoc, jjwt, MapStruct, Testcontainers, spring-security-test, JaCoCo plugin).
- [ ] `application.yml`:
  ```yaml
  spring:
    jpa.hibernate.ddl-auto: validate
    flyway:
      locations: classpath:db/migration/ferruh,classpath:db/migration/seyyidziya,classpath:db/migration/polat,classpath:db/migration/emircan,classpath:db/migration/furkan,classpath:db/migration/yusuf,classpath:db/views
      out-of-order: true
  surplusloop:
    storage.path: ./uploads
    reservation: { pending-ttl-hours: 24, accepted-ttl-hours: 72, expiry-check-ms: 60000 }
    notification.email-enabled: false
    jwt: { secret: ${JWT_SECRET:change-me-to-a-32-byte-minimum-secret-key!!}, expiration-hours: 8 }
  ```
  `application-dev.yml`: flyway locations'a `classpath:db/dev-seed` eklenir. `application-test.yml`: Testcontainers JDBC URL.
- [ ] **Ek A**'daki SQL'leri ilgili kişilerin klasörlerine dosya olarak koy (`ferruh/V1_01__init_users_audit_files.sql`, `seyyidziya/V2_01__init_listings.sql`, `polat/V3_01__init_search_notification.sql`, `emircan/V4_01__init_stock_reservation.sql`, `furkan/V5_01__init_agreement_commission.sql`, `yusuf/.gitkeep`), `db/views/.gitkeep`, `db/dev-seed/.gitkeep`.
- [ ] **Ek B**'deki tüm `contracts/` kodunu birebir ekle (derlendiğini kontrol et).
- [ ] **Ek C**'deki stub'ları **sahiplerinin paketlerine** koy (`listing/application/ListingQueryServiceStub.java` vb.) + `DevHeaderAuthenticationFilter` + `CurrentUserProvider` impl.
- [ ] `common/`: `BaseEntity`, exception sınıfları, `ApiError`, `GlobalExceptionHandler`, `PageResponse<T>`, `ClockConfig` (`Clock` bean).
- [ ] `config/SecurityConfig` (stateless, CORS `http://localhost:5173`, açık yollar Bölüm 8.1, `@EnableMethodSecurity`), `OpenApiConfig` (Bearer + `X-Dev-User-Id` header şemaları), `@EnableScheduling`, `@EnableAsync`.
- [ ] Test altyapısı `test/.../support/AbstractIntegrationTest` (Ek C.4) + `ContextLoadsIT` (uygulama ve tüm migration'lar açılıyor mu).
- [ ] Frontend iskeleti (Vite React TS + MUI, router, react-query, axios, react-hook-form, zod, dayjs, recharts), `shared/contracts.ts` (Ek E), `shared/api/client.ts` (JWT veya dev header interceptor), `shared/auth/AuthContext.tsx` + **DevUserSwitcher** (dev modunda navbar'da demo kullanıcılar arası geçiş dropdown'ı — Ek D kullanıcıları), `app/router.tsx` (tüm feature `routes.tsx`'leri import edilmiş), `app/navConfig.ts` (Bölüm 5.3), `Layout`, `Navbar` (`<NotificationBell/>` yerleşik), `ProtectedRoute`.
- [ ] Ek E'deki tüm **placeholder bileşenler** sahiplerinin klasörlerinde (`features/reservation/components/ReservePanel.tsx` vb.) + her feature'a boş `routes.tsx`, `api.ts`, `mocks.ts`, `types.ts`.
- [ ] `shared/components/`: `StatusChip`, `ConfirmDialog`, `PageHeader`, `EmptyState`, `LoadingSpinner`, `MoneyText`, `TonText`, `FileUploadButton`, `StatusTimeline` (placeholder).
- [ ] `ci.yml`: backend `./mvnw -B verify`, frontend `npm ci && npm run lint && npm run build`.
- [ ] README v0 (kurulum) + 30 dk ekip kurulum toplantısı: herkes `docker compose up -d`, backend (`dev` profili) ve frontend'i açıp DevUserSwitcher ile kullanıcı değiştirebiliyor mu?

#### B) Backend (kitten sonra)
- [ ] Kendi seed'in: `db/dev-seed/R__seed_10_ferruh.sql` (Ek D şirket ve kullanıcıları; `ON CONFLICT DO NOTHING`; sequence'leri 10000'e çek).
- [ ] Entity: `Company`, `User`, `UserStatus`; `UserQueryServiceStub`'ı sil → `UserQueryServiceImpl`.
- [ ] `JwtService`, `JwtAuthenticationFilter` (Dev filtresinden sonra zincirde), `UserDetailsServiceImpl`.
- [ ] `AuthService`: register (e-posta unique, şifre min 8 + harf + rakam, vergi no 10 hane, roller BUYER/SELLER, ADMIN kayıtla alınamaz), login (askıda → 403 `ACCOUNT_SUSPENDED`; yanlış → 401, hangi alanın yanlış olduğu söylenmez), 5 başarısız denemede 5 dk kilit (in-memory).
- [ ] `UserController` (`/me`, şifre), `AdminUserController` (arama, askıya al/aktifleştir — kendini askıya alamaz; `UserSuspendedEvent`).
- [ ] `audit/`: `StatusHistory` entity, `AuditServiceImpl` (stub'ı sil), `GET /api/audit/{type}/{id}` — taraf kontrolü: LISTING → `ListingQueryService.getSummary().sellerId()`, RESERVATION → `ReservationLifecycleService.isParty`, AGREEMENT → `AgreementQueryService.isParty`.
- [ ] `file/`: `StoredFile` entity, `LocalFileStorageService` (stub'ı sil; UUID dosya adı; `image/jpeg`, `image/png`, `application/pdf`; max 5 MB; **magic bytes kontrolü**), `FileController`.

#### C) Frontend
- [ ] `features/auth/`: `LoginPage`, `RegisterPage` (şirket bilgileri + rol checkbox'ları + zod), `ProfilePage` (profil, şirket, şifre sekmeleri).
- [ ] `features/admin-users/AdminUsersPage` (tablo, arama, askıya al + ConfirmDialog).
- [ ] `shared/components/StatusTimeline` (final: `/api/audit/...` → dikey zaman çizelgesi).
- [ ] Gerçek login gelince `AuthContext` JWT ile çalışır; DevUserSwitcher sadece `import.meta.env.DEV` iken görünür.

#### D) Testler (≥ 14; `TC-AUTH`, `TC-USR`, `TC-AUD`, `TC-FILE`)
- Unit: `JwtServiceTest` (geçerli, süresi dolmuş, bozuk imza), `AuthServiceTest` (kayıt OK, e-posta tekrar 409, zayıf şifre 400, askıda login 403, yanlış şifre 401, 5 deneme kilidi), `LocalFileStorageServiceTest` (exe 400, 6 MB 400, sahte uzantı 400).
- Integration: `AuthControllerIT` (register → login → /me), `SecurityIT` (token yok 401, BUYER admin uç 403, bozuk JSON 400 ApiError), `AuditControllerIT` (taraf olmayan 403), `FileControllerIT`.

#### E) Doküman / UML
- [ ] `docs/design/architecture.md` (katmanlı modüler monolit diyagramı, **contracts + stub modeli**, güvenlik/JWT akışı, event akışı).
- [ ] `docs/design/design-document.md` editörü (şablon Bölüm 19.2), SOLID ve güvenlik bölümleri.
- [ ] `docs/uml/ferruh-class-overall.puml` (herkesin sınıf diyagramlarından genel diyagram), `ferruh-class-auth.puml`, `ferruh-seq-login-jwt.puml`, `ferruh-er-diagram.puml` (Ek A'dan).
- [ ] README final (Bölüm 19.4), `docs/requirements/modules/ferruh.md`.

#### F) Sunum: mimari, bağımsız çalışma modeli (contracts + stub), güvenlik, Git süreci.

#### ✅ Kabul kriterleri
- [ ] Kit 1. gün sonunda `develop`'ta; herkes uygulamayı açıp dev kullanıcılarla gezebiliyor.
- [ ] Kayıt/giriş/rol bazlı menü çalışıyor; askıdaki kullanıcı giremiyor.
- [ ] Her hata standart `ApiError`; CI her PR'da çalışıyor.
- [ ] README ile sıfırdan kurulum ≤ 15 dk.

---

### 12.2 YUSUF — Gereksinimler & Paydaşlar · Dashboard · Ana Sayfa · E2E & Güvenlik Testleri · AI Log · Sunum

**Sorumluluk:** Hocanın "süreç" beklentilerinin sahibi: paydaş görüşmeleri/endüstri ziyareti, SRS, use-case diyagramı, test raporu, AI-log birleştirme, sunum. Kodda: dashboard/raporlar, ana sayfa, uçtan uca ve güvenlik testleri.
**Bağımsızlığın:** Dashboard yalnızca okuma yapar ve **kendi VIEW'lerini** (`db/views/R__yusuf_*.sql`) kullanır; tablolar 1. günden var, demo verisi Ek D'de sabit. E2E testleri en sona kalır ama altyapısını baştan yazarsın.

#### A) 1. hafta — Gereksinim çalışması (kodla paralel)
- [ ] 1. gün: Hocaya (Mustafa hoca) endüstri ziyareti planını ve gerekirse alternatifi sor.
- [ ] Bölüm 17 planı: **en az 1 ziyaret** (demir deposu/tedarikçi veya şantiye) + **en az 3 görüşme/anket**. Herkese 1 görüşme dağıt.
- [ ] İzin formu (Bölüm 17.3), anket (Google Forms — sorular Bölüm 17.2).
- [ ] `docs/requirements/stakeholder-findings.md` (bulgu → gereksinim eşleme tablosu).
- [ ] `docs/requirements/SRS.md` v1 (Bölüm 16'dan başlat, `modules/*.md` dosyalarına link).
- [ ] `docs/uml/yusuf-usecase-overall.puml` (Bölüm 16.3).
- [ ] `docs/ai-log/README.md` (format, Bölüm 18) → 1. gün herkese duyur.

#### B) Backend — Dashboard (`dashboard/`)
- [ ] `db/views/R__yusuf_dashboard_views.sql` (`CREATE OR REPLACE VIEW`):
  - `v_dash_seller_listings` (seller_id, lifecycle, total/reserved/sold ton — listings ⋈ listing_stocks)
  - `v_dash_agreements` (seller_id, buyer_id, status, total_amount_try, commission_amount_try, commission_status, agreed_at, completed_at — sale_agreements ⋈ commission_records)
  - `v_dash_monthly` (ay, işlem adedi, hacim, komisyon — son 12 ay)
  - `v_dash_city_distribution`, `v_dash_diameter_demand` (rezervasyon alan çaplar)
- [ ] `@Immutable` read-only entity'ler veya `JdbcTemplate` ile `DashboardQueryRepository`.
- [ ] `DashboardServiceImpl` + `DashboardController` (Bölüm 8.7):
  - Satıcı: aktif ilan sayısı, toplam/rezerve/satılan ton, bekleyen rezervasyon, tamamlanan işlem sayısı ve cirosu, ödenen komisyon, son 5 işlem.
  - Alıcı: aktif rezervasyonlar, devam eden işlemler, tamamlanan alımlar (ton, TL), kayıtlı arama sayısı, okunmamış bildirim.
  - Admin: kullanıcı/şirket sayısı, displayStatus bazında ilan sayısı, GMV, komisyon geliri (FINAL/ESTIMATED), aylık grafik verisi, şehir dağılımı, en çok rezerve edilen çaplar, ortalama "yayından ilk rezervasyona kadar geçen süre".
- [ ] **Template Method:** `abstract class ReportExporter<T>` (`export()` = `writeHeader()` → `rows().forEach(writeRow)` → `writeFooter()`), `CsvTransactionExporter` (UTF-8 BOM, Türkçe karakter) → `/api/admin/reports/transactions.csv`.

#### C) Frontend
- [ ] `features/home/HomePage.tsx`: tanıtım, arama kutusu (→ `/search?q=`), son 6 ilan (`<ListingCard>` — `/api/listings/latest`; backend yoksa `mocks.ts`), "Nasıl çalışır?" 4 adım.
- [ ] `features/dashboard/DashboardPage.tsx` (role göre; hem SELLER hem BUYER ise iki sekme): KPI kartları, son işlemler tablosu, kısayollar.
- [ ] `features/dashboard/AdminDashboardPage.tsx`: KPI kartları, aylık işlem çizgi grafiği, displayStatus çubuk grafiği, şehir dağılımı (Recharts), CSV indir.

#### D) Testler (≥ 12; `TC-DSH`, `TC-E2E`, `TC-SEC`)
- [ ] `test/resources/sql/yusuf/dashboard-fixture.sql` (kendi senaryon için tüm tablolara satır).
- [ ] `DashboardServiceIT` (fixture ile KPI'lar doğru), `DashboardControllerIT` (BUYER → admin dashboard 403), `CsvTransactionExporterTest`.
- [ ] `e2e/FullMarketplaceFlowIT` (son sprintte, tüm gerçek implementasyonlarla): satıcı kaydı → ilan → foto → yayın → alıcı kayıtlı arama → eşleşme bildirimi → arama → rezerve → kabul → anlaşma → onay → teslimat planla → teslim → tamamla → stok sold, ilan CLOSED/SOLD, komisyon FINAL, dashboard güncel, audit kayıtları var.
- [ ] `e2e/ErrorScenariosIT`: askıya alınan alıcı akış ortasında işlem yapamaz; süresi dolan rezervasyondan anlaşma önerilemez; iptal edilen anlaşma sonrası miktar tekrar rezerve edilebilir.
- [ ] `e2e/SecurityValidationIT`: arama parametresinde `' OR 1=1--` → normal sonuç; her modül için 1 IDOR denemesi (başkasının kaynağı → 403/404); 10 MB dosya → 400; JWT'siz → 401.
- [ ] (Opsiyonel) Playwright ile 1 tarayıcı senaryosu.

#### E) Dokümanlar (editör)
- [ ] `docs/test-report.md` (Bölüm 19.3): herkesin `test-report/<isim>.md` tabloları, JaCoCo ekran görüntüsü, concurrency test çıktısı, bulunan hatalar.
- [ ] `docs/ai-log/AI-USE-LOG.md`: birleşik tablo + **LLM faydaları ve sınırlamaları** (halüsinasyon, yanlış kod, güvenlik, önyargı, aşırı bağımlılık — her biri için projeden gerçek örnek iste).
- [ ] `docs/industry-visit/summary.md` + `evidence/`.
- [ ] `docs/presentation/` slaytlar + demo scripti + soru-cevap listesi + **yedek demo videosu**.
- [ ] `docs/uml/yusuf-seq-dashboard.puml`, `docs/requirements/modules/yusuf.md`.

#### F) Sunum: açılış (problem, paydaş bulguları, gereksinimler) ve kapanış (test sonuçları, AI kullanımı, dersler).

#### ✅ Kabul kriterleri
- [ ] SRS v1, paydaş bulguları, use-case diyagramı 1. sprint sonunda repoda.
- [ ] Dashboard'lar demo verisiyle dolu ve doğru.
- [ ] `FullMarketplaceFlowIT` yeşil.
- [ ] Test raporu, AI log, sunum ve yedek video zamanında hazır.

---

### 12.3 POLAT — Arama · Karşılaştırma · Kayıtlı Arama & Eşleşme · Bildirim Merkezi

**Sorumluluk:** Alıcıların ilanları tutarlı biçimde arayıp karşılaştırması; kayıtlı arama + yeni ilanda eşleşme bildirimi; sistemdeki **tüm bildirimlerin** üretilmesi.
**Bağımsızlığın:** Arama **kendi VIEW'in** üzerinden (`v_listing_search`), Seyyidziya'nın entity'sine dokunmadan. Bildirimler için event'ler Ek B'de hazır; testlerde event'leri kendin yayınlarsın.

#### A) Backend — Arama (`search/`)
- [ ] `db/views/R__polat_search_view.sql`:
  ```sql
  CREATE OR REPLACE VIEW v_listing_search AS
  SELECT l.id, l.seller_id, c.name AS seller_company_name, l.title, l.description,
         l.diameter_mm, l.steel_grade, l.length_type, l.avg_length_m, l.material_condition,
         l.has_mill_certificate, l.city, l.district, l.unit_price_try, l.min_order_ton,
         l.lifecycle, l.published_at,
         s.total_ton, s.reserved_ton, s.sold_ton,
         (s.total_ton - s.reserved_ton - s.sold_ton) AS available_ton,
         (SELECT p.file_id FROM listing_photos p WHERE p.listing_id = l.id ORDER BY p.sort_order LIMIT 1) AS cover_photo_file_id
  FROM listings l
  JOIN listing_stocks s ON s.listing_id = l.id
  JOIN companies c ON c.id = l.company_id;
  ```
- [ ] `search/domain/ListingSearchRow` (`@Entity @Immutable @Table(name="v_listing_search")`) + `ListingSearchRepository extends JpaRepository<ListingSearchRow, Long>, JpaSpecificationExecutor<ListingSearchRow>`.
- [ ] **Specification:** `ListingSearchSpecifications` — `isSearchable()` (lifecycle = PUBLISHED ve available_ton > 0, her zaman), `textContains`, `diameterIn`, `gradeIs`, `conditionIn`, `lengthTypeIs`, `cityIs`, `districtIs`, `minAvailable`, `maxPrice`, `hasCertificate`.
- [ ] `ListingSearchCriteria` (record), `ListingSearchService`, `ListingSearchController` (validasyon: negatif fiyat/geçersiz çap → 400; `size` ≤ 50; sıralama eşlemesi).

#### B) Backend — Kayıtlı arama & eşleşme
- [ ] `SavedSearch` entity + CRUD (sahiplik, max 10, en az 1 kriter).
- [ ] `SearchCriteriaMatcher.matches(criteria, ListingSummary, StockSnapshot)` → Specification ile **aynı kurallar** (tek kaynak — Design doc'ta vurgula).
- [ ] `ListingMatchListener` (`@TransactionalEventListener(AFTER_COMMIT)` + `@Async`): `ListingPublishedEvent` → `ListingQueryService.getSummary` + `StockService.get` → aktif kayıtlı aramalarla eşleştir → `LISTING_MATCH` bildirimi. İlan sahibine gitmez; aynı ilan + kullanıcıya ikinci kez gitmez.

#### C) Backend — Bildirim merkezi (`notification/`)
- [ ] `Notification` entity, repository, `NotificationServiceImpl`.
- [ ] **Factory:** `NotificationChannel` (`send`), `InAppNotificationChannel`, `EmailNotificationChannel` (MailHog; hata olursa log, işlemi bozma), `NotificationChannelFactory.channelsFor(type)`.
- [ ] **Observer:** `NotificationEventListener` — Bölüm 9.2'deki **tüm** event'ler → doğru alıcı, Türkçe başlık/mesaj, frontend linki. Mesajlar `NotificationMessageTemplates`'te.
- [ ] `NotificationController` (Bölüm 8.4).
- [ ] Seed: `db/dev-seed/R__seed_50_polat.sql` (Ek D kayıtlı aramalar ve bildirimler).

#### D) Frontend
- [ ] `features/search/SearchPage.tsx`: filtre paneli (çap chip'leri, sınıf, durum, boy, şehir, min ton, max fiyat, sertifika), arama kutusu + sıralama, `<ListingCard>` grid, sayfalama; **filtreler URL'de**; "Bu aramayı kaydet" (BUYER).
- [ ] `components/CompareDrawer.tsx`: en fazla 3 ilan yan yana (çap, sınıf, durum, müsait ton, TL/ton, şehir, sertifika).
- [ ] `features/search/SavedSearchesPage.tsx` (liste, aktif/pasif, sil, "Çalıştır").
- [ ] `features/notification/components/NotificationBell.tsx` (okunmamış rozeti, 30 sn polling, son 5 menüsü), `NotificationsPage.tsx`.

#### E) Testler (≥ 16; `TC-SRC`, `TC-NTF`)
- Unit: `SearchCriteriaMatcherTest`, `NotificationChannelFactoryTest`, `NotificationEventListenerTest` (her event → doğru alıcı/tip), `ListingMatchListenerTest` (sahibe gitmez, pasife gitmez, tekrar gitmez).
- Integration: `ListingSearchIT` (`test/resources/sql/polat/search-fixture.sql` ile 10 ilan → filtre/sıralama doğru; DRAFT/WITHDRAWN/stoksuz gelmez), `SavedSearchControllerIT` (11. kayıt 409, başkasınınki 403), `NotificationControllerIT`, `NotificationFlowIT` (event yayınla → bildirim DB'de).

#### F) Doküman / UML
- [ ] `docs/uml/polat-class-search-notification.puml`, `polat-seq-listing-match.puml`.
- [ ] `docs/design/patterns/observer.md`, `specification.md`, `factory.md`.
- [ ] `docs/requirements/modules/polat.md`. Ziyarette alıcı soruları (Bölüm 17.2).

#### G) Sunum: arama + karşılaştırma, kayıtlı arama → otomatik bildirim (canlı), Observer/Specification/Factory.

#### ✅ Kabul kriterleri
- [ ] Filtreler birlikte çalışıyor, URL'de saklanıyor; sadece müsait ilanlar geliyor.
- [ ] Eşleşme bildirimi bir kez ve doğru kişiye gidiyor.
- [ ] Tüm rezervasyon/anlaşma/askıya alma event'leri bildirim üretiyor.
- [ ] `notification/` ve `search/` sadece `contracts/` import ediyor.

---

### 12.4 EMİRCAN — Stok · Rezervasyon · Eşzamanlılık · Süre Dolma

**Sorumluluk:** Projenin ana teknik zorluğu: aynı miktarın iki alıcı tarafından aynı anda rezerve edilmesini engellemek. Stok tablosu ve kuralları, rezervasyon yaşam döngüsü, süre dolma zamanlayıcısı, alıcı/satıcı rezervasyon ekranları.
**Bağımsızlığın:** Kilitlenen satır (`listing_stocks`) senin tablonda; ilan bilgisini `ListingQueryService` (stub DB'den okur) ile alırsın. Seyyidziya'yı hiç beklemezsin.

#### A) Backend — Stok (`stock/`)
- [ ] `ListingStock` entity (`listing_id` PK, `total_ton`, `reserved_ton`, `sold_ton`, `version`), domain metotları: `availableTon()`, `reserve(q)`, `release(q)`, `commitSale(q)` (reserved→sold), `revertSale(q)`, `changeTotal(newTotal)`, `isSoldOut()`. Kural ihlali → `ConflictException` (kodlar Bölüm 7.2–7.3).
- [ ] `ListingStockRepository.findByListingIdForUpdate` (Bölüm 10.2).
- [ ] `StockServiceImpl` (stub'ı sil): `initialize`, `changeTotal`, `get`, `getAll`, `revertSale` — miktar değiştiren her metot **önce kilitler**, `Propagation.REQUIRED`. Satış sonrası `isSoldOut()` ise `ListingSoldOutEvent`.
- [ ] `StockController` (`GET /api/stocks/{listingId}`).

#### B) Backend — Rezervasyon (`reservation/`)
- [ ] `Reservation` entity: `Reservation.pending(...)`, `accept(clock, ttl)`, `reject(reason)`, `cancel(byUserId, reason)`, `expire()`, `markConverted()` — geçersiz durumda 409.
- [ ] `ReservationRules` (R1–R5 ayrı metotlar, ayrı hata kodları).
- [ ] `ReservationServiceImpl.create` (Bölüm 10.2 birebir); partial unique index ihlali → 409 `DUPLICATE_ACTIVE_RESERVATION`.
- [ ] `accept` (ilan sahibi, PENDING, süresi dolmamış), `reject` (gerekçe; kilitle + release), `cancel` (alıcı: PENDING/ACCEPTED; satıcı: ACCEPTED; kilitle + release).
- [ ] `ReservationExpiryScheduler` (`@Scheduled(fixedDelayString="${surplusloop.reservation.expiry-check-ms}")`) → her rezervasyon **ayrı transaction**; actor SYSTEM; `ReservationExpiredEvent`.
- [ ] `ReservationLifecycleServiceImpl` (stub'ı sil): `getAcceptedForAgreement` (ACCEPTED değil/süresi dolmuş → 409), `markConverted` (`Propagation.MANDATORY`; stoğu kilitle → `commitSale` → CONVERTED → soldOut kontrolü), `isParty`.
- [ ] Her geçişte `AuditService.record` ve ilgili event.
- [ ] `ReservationController` (Bölüm 8.5); response'ta ilan özeti, `expiresAt`, `allowedActions[]`.
- [ ] Seed: `db/dev-seed/R__seed_30_emircan.sql` (Ek D stokları ve rezervasyonları).

#### C) Frontend (`features/reservation/`)
- [ ] `components/ReservePanel.tsx` (final; props Ek E): müsait/min sipariş, miktar input'u (0.001 adım), anlık tutar, not, "Rezerve et"; **409'da** sunucu mesajı + ilan/stok verisini yeniden çek; giriş yok / kendi ilanı / BUYER değil durumları.
- [ ] `pages/MyReservationsPage.tsx` (sekmeler, **geri sayım**, iptal).
- [ ] `pages/IncomingReservationsPage.tsx` (ilana göre gruplu; kabul/ret (gerekçe); ACCEPTED'de **"Anlaşma öner"** → `/agreements/new?reservationId=`).

#### D) Testler (≥ 20; `TC-STK`, `TC-RSV`) — en kritik testler
- Unit: `ListingStockTest` (sınırlar: tam available OK, +0.001 → 409; changeTotal altına inme), `ReservationRulesTest`, `ReservationTest` (geçişler), `ReservationServiceImplTest` (önce kilit sonra reserve; reject → release).
- Integration (`test/resources/sql/emircan/*.sql` fixture'ları ile): `ReservationControllerIT` (201, min altı, fazla, kendi ilanı 403, ikinci aktif 409, yetkiler), `StockServiceIT` (DB CHECK gerçekten reddediyor mu).
- **`ReservationConcurrencyIT`** (gerçek PostgreSQL):
  ```java
  ExecutorService pool = Executors.newFixedThreadPool(10);
  CountDownLatch start = new CountDownLatch(1);
  // 10 farklı alıcı (Ek D dışındaki fixture kullanıcıları), her biri 3 ton, aynı anda başlar
  // Beklenen: 3 başarı, 7 × 409, reserved = 9.000, available = 1.000
  ```
  + 2 alıcı × 6 ton / 10 ton → tam 1 başarı; + iptal ile yeni rezervasyon aynı anda.
- `ReservationExpirySchedulerIT` (sabit `Clock` ileri → EXPIRED, stok iade, event).
- `ReservationLifecycleIT` (markConverted transaction dışında çağrılırsa hata; içinde stok doğru).

#### E) Doküman / UML
- [ ] `docs/uml/emircan-seq-reservation-concurrency.puml` (iki paralel istek, kilit bekleme, biri 409 — sunumun yıldızı), `emircan-state-reservation.puml`, `emircan-class-stock-reservation.puml`.
- [ ] `docs/design/concurrency.md` (problem, alternatifler: sadece optimistic lock, `SERIALIZABLE`, `synchronized` — neden yetersiz; seçilen çözüm; test çıktısı).
- [ ] `docs/requirements/modules/emircan.md`.

#### F) Sunum: "Aynı demiri iki kişi alamaz" — canlı demo + test çıktısı + sequence diyagramı.

#### ✅ Kabul kriterleri
- [ ] Concurrency testi 20 kez üst üste yeşil; `reserved + sold > total` hiçbir senaryoda olmuyor.
- [ ] Süresi dolan rezervasyonlar düşüyor, stok iade ediliyor, iki tarafa bildirim event'i gidiyor.
- [ ] Alıcı/satıcı tüm rezervasyon işlemlerini ekrandan yapabiliyor.

---

### 12.5 FURKAN — Satış Anlaşması · Teslimat · Tamamlama · Komisyon

**Sorumluluk:** Kabul edilmiş rezervasyonu satış anlaşmasına çevirme, belgelenmiş teslimat, işlemi tamamlama; yapılandırılabilir komisyon (Strategy); admin komisyon ekranı.
**Bağımsızlığın:** Rezervasyonu `ReservationLifecycleService` ile, stoğu `StockService` ile, dosyayı `FileStorageService` ile kullanırsın — üçünün de stub'ı 1. günden çalışıyor. Test fixture'ında `reservations` tablosuna ACCEPTED satırı SQL ile eklersin.

#### A) Backend — Komisyon (`commission/`)
- [ ] **Strategy:** `CommissionStrategy` (`type()`, `calculate(BigDecimal)`, `validateParameters(JsonNode)`), 3 implementasyon (`@Component`), `CommissionStrategyResolver` (`Map<Type, Strategy>` enjekte → yeni strateji = yeni sınıf).
- [ ] Yuvarlama scale 2 HALF_UP; ≤ 0 tutar 400; TIERED doğrulama (artan dilimler, son `upTo: null`, oran 0–0.2).
- [ ] `CommissionCalculatorImpl` (stub'ı sil), `CommissionAdminController` (yeni config → eskisi pasif, tek transaction), `CommissionPreviewController`.

#### B) Backend — Anlaşma & Teslimat (`agreement/`)
- [ ] `SaleAgreement` entity + `AgreementStatus` + `AgreementTransitionPolicy` (geçiş tablosu + rol: SELLER/BUYER/EITHER).
- [ ] `AgreementServiceImpl`:
  - `propose(reservationId, req)`: `getAcceptedForAgreement` → ilan sahibi mi → aktif anlaşma var mı (409) → tutar → komisyon önizleme → PROPOSED → `AgreementProposedEvent`.
  - `confirm(id)` (alıcı, **tek `@Transactional`**): `reservationLifecycle.markConverted` → komisyon hesapla + snapshot → `CommissionRecord(ESTIMATED)` → AGREED → audit → `AgreementConfirmedEvent`. Herhangi bir adım hata → hepsi geri alınır.
  - `scheduleDelivery` (satıcı; tarih ≥ bugün; plaka regex), `recordDelivery` (satıcı; `proofFileId` `FileStorageService.exists` ile; miktar = anlaşma miktarı, değilse 400), `complete` (alıcı; komisyon FINAL; `TransactionCompletedEvent`), `cancel` (gerekçe; AGREED/DELIVERY_SCHEDULED → `stockService.revertSale` + VOIDED; DELIVERED sonrası 409).
- [ ] `AgreementQueryServiceImpl` (stub'ı sil): `isParty`.
- [ ] `AgreementController` (Bölüm 8.6); `AgreementResponse` (taraflar, ilan özeti, tutarlar, komisyon, teslimat, `allowedActions[]`).
- [ ] Seed: `db/dev-seed/R__seed_40_furkan.sql` (Ek D anlaşmalar, teslimatlar, komisyon config ve kayıtları).

#### C) Frontend
- [ ] `features/agreement/AgreementProposePage.tsx` (rezervasyon özeti, birim fiyat, teslim yöntemi, koşullu adres, tarih, şartlar, canlı toplam + komisyon).
- [ ] `features/agreement/AgreementDetailPage.tsx` (Stepper: Önerildi → Anlaşıldı → Teslimat planlandı → Teslim edildi → Tamamlandı; taraflar; tutar/komisyon kartı; teslimat kartı + kanıt linki; `allowedActions` butonları + dialog'lar — teslimatta önce `POST /api/files`, sonra `deliver`; `<StatusTimeline entityType="AGREEMENT">`).
- [ ] `features/agreement/MyTransactionsPage.tsx` (Satışlarım/Alımlarım, filtre).
- [ ] `features/commission/AdminCommissionPage.tsx` (aktif config, strateji seçimine göre dinamik form, önizleme hesaplayıcı, geçmiş config'ler, kayıt tablosu).
- [ ] `features/commission/components/CommissionPreview.tsx` (final; props Ek E).

#### D) Testler (≥ 20; `TC-AGR`, `TC-COM`)
- Unit: strateji sınır değer testleri (parametrik; 100.000 / 100.000,01), `CommissionStrategyResolverTest`, `AgreementTransitionPolicyTest` (tüm geçiş × rol), `AgreementServiceImplTest` (ACCEPTED değil 409, satıcı değil 403, DELIVERED sonrası iptal 409).
- Integration (`test/resources/sql/furkan/*.sql`): `AgreementFlowIT` (propose → complete; her adımda stok ve komisyon durumu), `AgreementRollbackIT` (markConverted hata → hiçbir şey değişmemiş), `AgreementCancelIT` (sold geri, VOIDED), `CommissionAdminIT` (config değişince eski işlem komisyonu aynı — **snapshot**; ADMIN değil 403).

#### E) Doküman / UML
- [ ] `docs/uml/furkan-seq-agreement-to-completion.puml`, `furkan-state-agreement.puml`, `furkan-class-agreement-commission.puml`.
- [ ] `docs/design/patterns/strategy.md`; **desen bölümünün editörü** (herkesin `patterns/*.md`'sini tek formatta birleştirir).
- [ ] `docs/requirements/modules/furkan.md`.

#### F) Sunum: rezervasyondan teslimata işlem akışı, belgelenmiş teslimat, Strategy ile komisyon (canlı: oran değişir, eski işlem aynı kalır).

#### ✅ Kabul kriterleri
- [ ] Bir rezervasyon uçtan uca COMPLETED'a gidiyor; her adım zaman çizelgesinde.
- [ ] Admin stratejiyi UI'dan değiştiriyor; yeni hesap uygulanıyor, eskiler değişmiyor.
- [ ] İptalde stok geri dönüyor; rollback testi yeşil.

---

### 12.6 SEYYİDZİYA — İlan Modülü · Spesifikasyon · Fotoğraf/Belge · İlan Detay Sayfası · State

**Sorumluluk:** Satıcının yapılandırılmış ilan oluşturması, düzenlemesi, fotoğraf/belge eklemesi, yayınlaması, geri çekmesi; ilan yaşam döngüsü (State deseni); `displayStatus` hesaplama; ilan detay sayfası (diğerlerinin bileşenlerini barındıran ana sayfa).
**Bağımsızlığın:** Miktarı Emircan'ın `StockService`'ine, dosyaları Ferruh'un `FileStorageService`'ine bırakırsın — ikisinin de stub'ı 1. günden çalışıyor. Detay sayfasındaki `<ReservePanel>` ve `<CommissionPreview>` placeholder olarak hazır.

#### A) Backend (`listing/`)
- [ ] `Listing` entity, `RebarSpecification` (`@Embeddable`), enum'lar (`SteelGrade`, `LengthType`, `MaterialCondition`, `ListingLifecycle` — contracts'ta, `RebarDiameter`), `ListingPhoto`, `ListingDocument` (`DocType`: `MILL_CERTIFICATE`, `OWNERSHIP_PROOF`, `OTHER`).
- [ ] **State deseni** (`listing/domain/state/`): `ListingLifecycleState` (`edit`, `publish`, `withdraw`, `republish`, `close`, `delete`, `Set<String> editableFields()`), `DraftState`, `PublishedState`, `WithdrawnState`, `ClosedState`, `ListingStateFactory.of(lifecycle)`. Geçersiz işlem → 409 `INVALID_STATE_TRANSITION`. Her geçişte audit.
- [ ] `ListingStatusResolver` (Bölüm 7.1 tablosu).
- [ ] `ListingServiceImpl`:
  - `create` (DRAFT; sahip = current user + şirketi; aynı transaction'da `stockService.initialize(id, totalQuantityTon)`)
  - `update` (sahiplik + state'in `editableFields`; toplam değişirse `stockService.changeTotal`)
  - `delete` (sadece DRAFT), `publish` (ön şartlar Bölüm 7.1; `publishedAt`; `ListingPublishedEvent`), `withdraw` (`stock.reservedTon() == 0` değilse 409 `HAS_ACTIVE_RESERVATIONS`; `ListingWithdrawnEvent`), `republish` (available > 0)
  - `getDetail` (DRAFT/WITHDRAWN sadece sahip/admin, değilse 404), `mine`, `latest`, `meta`
- [ ] `ListingSoldOutListener`: `ListingSoldOutEvent` → lifecycle CLOSED.
- [ ] `ListingQueryServiceImpl` (stub'ı sil): `getSummary`, `isPublished`.
- [ ] Fotoğraf (max 8, sahip, `FileStorageService.store` → `listing_photos`) ve belge (PDF) uçları.
- [ ] DTO'lar: `CreateListingRequest`/`UpdateListingRequest` (Bean Validation + özel `@ValidDiameter`), `ListingDetailResponse` (Ek E `ListingDetail` ile birebir), `ListingSummary` (contracts).
- [ ] Seed: `db/dev-seed/R__seed_20_seyyidziya.sql` (Ek D ilanları, şirket/satıcı eşlemesiyle; fotoğraflar için `stored_files`'a örnek satır + `uploads/seed/` altına 3–4 demo görsel).

#### B) Frontend (`features/listing/`)
- [ ] `pages/ListingFormPage.tsx` (oluştur/düzenle, 4 adımlı Stepper): ① Spesifikasyon (dropdown'lar `/api/listings/meta`) ② Miktar & fiyat (toplam ton, min sipariş, TL/ton, otomatik toplam değer) ③ Konum & sahiplik (il/ilçe, adres, beyan, belge) ④ Fotoğraflar → "Taslak kaydet" / "Yayınla". Düzenlemede state'in izin vermediği alanlar disabled.
- [ ] `pages/ListingDetailPage.tsx`: galeri, `SpecTable`, **QuantityBar** (müsait / rezerve / satılan), fiyat, konum, satıcı şirketi, belgeler; sağda `<ReservePanel listing={detail}/>` ve `<CommissionPreview amount={...}/>`; sahibine `allowedActions` butonları + `<StatusTimeline entityType="LISTING">`.
- [ ] `pages/MyListingsPage.tsx` (displayStatus sekmeleri, miktar özeti, hızlı işlemler).
- [ ] `components/ListingCard.tsx` (final; props Ek E), `QuantityBar`, `SpecTable`, `PhotoUploader`.

#### C) Testler (≥ 18; `TC-LST`)
- Unit: `ListingStateTest` (her state × her işlem — parametrik), `ListingStatusResolverTest` (tüm kombinasyonlar), `ListingServiceImplTest` (ön şart eksik 409, başkasının ilanı 403, rezervasyonlu geri çekme 409, create'te `stockService.initialize` çağrılıyor — Mockito), `ListingSoldOutListenerTest`.
- Integration (`test/resources/sql/seyyidziya/*.sql`): `ListingControllerIT` (oluştur → foto → yayınla → detay; DRAFT'ı başkası 404; validasyon 400'leri), `ListingLifecycleIT` (yayınla → geri çek → yeniden yayınla; `ListingPublishedEvent` yayınlandı mı — `@RecordApplicationEvents`).

#### D) Doküman / UML
- [ ] `docs/uml/seyyidziya-class-listing.puml`, `seyyidziya-state-listing.puml` (UML state machine), `seyyidziya-seq-create-publish-listing.puml`.
- [ ] `docs/design/patterns/state.md`.
- [ ] `docs/requirements/modules/seyyidziya.md` (FR-LST detayları + validasyon tablosu).

#### E) Sunum: yapılandırılmış ilan (neden serbest metin değil), State deseni, içerik/stok ayrımı (SRP).

#### ✅ Kabul kriterleri
- [ ] Satıcı 4 adımda fotoğraflı ilan açıp yayınlayabiliyor; eksikte yayın engelleniyor.
- [ ] displayStatus stok değişimiyle doğru güncelleniyor (Müsait ↔ Rezerve → Satıldı).
- [ ] Kodda lifecycle için `switch/if` zinciri yok (State deseni).
- [ ] İlan detay sayfası Emircan'ın ve Furkan'ın bileşenleriyle çalışıyor.

---

## 13. Herkesin Ortak Görevleri

- [ ] Kendi modülü: backend + frontend + seed + unit & integration test (normal + hata).
- [ ] Kendi **sequence diyagramı** ve sınıf diyagramı parçası (`docs/uml/<isim>-*.puml`).
- [ ] `docs/requirements/modules/<isim>.md` (FR: açıklama, ön koşul, ana akış, alternatif/hata akışı, kabul kriteri).
- [ ] `docs/test-report/<isim>.md` (Bölüm 19.3 formatı).
- [ ] `docs/ai-log/<isim>.md` + ekran görüntüleri — AI'ı kullandığın gün yaz.
- [ ] **AI kuralı (hoca):** AI sadece küçük parçaları yazmak/düzeltmek için; kodun çoğu sizin; her satırı açıklayabilmelisiniz; kişisel/gizli veri AI'a girilmez.
- [ ] 1 paydaş görüşmesi/anket → Yusuf'a.
- [ ] Code review (Bölüm 11.3), 24 saat içinde, en az 1 anlamlı yorum.
- [ ] **Stub silme:** Kendi arayüzünün gerçek implementasyonunu merge ettiğin PR'da stub'ı sil ve gruba haber ver.
- [ ] **Çapraz anlatım** (final öncesi): herkes başkasının modülünü 3 dk anlatır — Ferruh→Emircan, Seyyidziya→Furkan, Polat→Ferruh, Emircan→Yusuf, Furkan→Polat, Yusuf→Seyyidziya.
- [ ] Design doc: kendi modülünün ½–1 sayfalık açıklaması + 1 SOLID örneği (+ desenin varsa `patterns/*.md`).
- [ ] Sunumda kendi bölümü + Bölüm 21.3 sorularına hazırlık.

---

## 14. Zaman Planı

> Takvimi Hafta 15'e göre siz yerleştirin. Süre kısaysa Sprint 2 ve 3'ü birleştirin; **Sprint 4'ü kısaltmayın.**

### Gün 1 — Kit
| Kim | İş |
|---|---|
| Ferruh | 1. Gün Kiti (Bölüm 12.1-A) |
| Diğer herkes | Ortam kurulumu, bu dokümanı okuma, kendi `modules/<isim>.md` + UML taslakları, AI-log dosyası. Yusuf: hocaya ziyaret planı, anket |
| Gün sonu | Kit merge → 30 dk kurulum toplantısı |

### Sprint 1 — Herkes paralel, kendi modülünün çekirdeği
| Kim | Çıktı |
|---|---|
| Ferruh | Kendi seed'i, register/login/JWT, `UserQueryServiceImpl`, `AuditServiceImpl`, `FileStorageService` |
| Yusuf | Görüşmeler/ziyaret, SRS v1, use-case diyagramı, dashboard view'leri + satıcı/alıcı dashboard backend |
| Polat | Search view + Specification + SearchPage; Notification entity/controller + listener (event'leri testte kendi yayınlar) |
| Emircan | ListingStock + kilit + `StockServiceImpl`; Reservation create/accept/reject/cancel; **concurrency testi**; ReservePanel |
| Furkan | Komisyon stratejileri + admin config + preview; Agreement entity + propose/confirm |
| Seyyidziya | Listing entity + State deseni + CRUD/publish/withdraw + `ListingQueryServiceImpl`; form sayfası |
| **Entegrasyon günü** | Stub'ların bir kısmı silinmiş haliyle: ilan aç → yayınla → ara → rezerve et → kabul |

### Sprint 2 — Akışın tamamı
| Kim | Çıktı |
|---|---|
| Ferruh | Admin kullanıcı yönetimi, audit endpoint + taraf kontrolü, StatusTimeline, profil sayfası |
| Yusuf | Admin dashboard + grafikler + CSV, ana sayfa, `FullMarketplaceFlowIT` iskeleti |
| Polat | Kayıtlı arama + eşleşme, tüm bildirim mesajları, Bell/NotificationsPage, karşılaştırma |
| Emircan | Expiry scheduler, `ReservationLifecycleServiceImpl`, MyReservations/Incoming sayfaları |
| Furkan | Teslimat/tamamlama/iptal, Detail/Propose/MyTransactions sayfaları, AdminCommissionPage |
| Seyyidziya | Foto/belge, detay sayfası, MyListings, SoldOut listener, seed görselleri |
| **Entegrasyon günü** | **Uçtan uca akış tamamen çalışıyor, tüm stub'lar silinmiş** |

### Sprint 3 — Sertleştirme
Herkes: eksik hata senaryoları, validasyon, sahiplik kontrolleri, test hedefleri, UI cilası (boş/yükleniyor/hata durumları), kendi UML ve modül dokümanı. Yusuf: E2E + güvenlik testleri, test raporu v1, AI-log v1. Ferruh: genel class diyagramı, architecture.md, README v1, temiz kurulum testi. **Sonunda feature freeze.**

### Sprint 4 — Doküman, prova, teslim
Herkes: hata düzeltme, dokümanların son hali, çapraz anlatım. Ferruh: design doc final, README final, `v1.0-final` tag. Furkan: desen bölümü final. Yusuf: SRS/test raporu/AI log final, slaytlar, yedek video. **2 tam prova.**

### Kim kimi bekliyor?
| | Gün 1 sonrası bekleme |
|---|---|
| Herkes → Ferruh | Sadece 1. Gün Kiti. Sonra JWT bile beklenmez (dev header). |
| Emircan → Seyyidziya | Yok (`ListingQueryServiceStub` DB'den okur; stok Emircan'ın) |
| Seyyidziya → Emircan | Yok (`StockServiceStub` DB'ye yazar/okur) |
| Furkan → Emircan | Yok (`ReservationLifecycleServiceStub` + fixture SQL) |
| Polat → herkes | Yok (event'leri testte kendisi yayınlar; arama kendi VIEW'i) |
| Yusuf → herkes | Dashboard yok (kendi VIEW'leri + fixture). Sadece E2E testi Sprint 2 sonunu bekler — planlı. |

---

## 15. Test Planı

### 15.1 Seviyeler
| Seviye | Araç | Kim |
|---|---|---|
| Unit | JUnit 5 + Mockito + AssertJ | Herkes |
| Integration | MockMvc + Testcontainers + kişi başı fixture SQL (`@Sql("/sql/<isim>/...")`) | Herkes |
| Concurrency | Testcontainers + ExecutorService | Emircan |
| E2E (API) + Güvenlik | MockMvc tam akış | Yusuf |
| Frontend (ops.) | Vitest + RTL | İsteyen |
| Manuel kabul | Demo senaryosu | Herkes |

### 15.2 Her modülde zorunlu senaryolar
Mutlu yol · Validasyon (400 + fieldErrors) · Kimliksiz (401) · Yetkisiz/başkasının kaynağı (403) · Bulunamadı (404) · İş kuralı (409 + doğru `code`) · Sınır değer.

### 15.3 Fixture kuralı
- Her kişi kendi `test/resources/sql/<isim>/` klasörünü kullanır. Test fixture'ları **Ek D ID'lerini kullanmaz**; ID aralığı: Ferruh 100–199, Seyyidziya 200–299, Polat 300–399, Emircan 400–499, Furkan 500–599, Yusuf 600–699 (tüm tablolarda). → Testler birbirini bozmaz.
- `AbstractIntegrationTest` her testten sonra tabloları `TRUNCATE ... RESTART IDENTITY CASCADE` ile temizler.

### 15.4 Hedefler
| Kişi | Min test |
|---|---|
| Ferruh | 14 |
| Yusuf | 12 |
| Polat | 16 |
| Emircan | 20 |
| Furkan | 20 |
| Seyyidziya | 18 |
| **Toplam** | **≥ 100** |
Satır kapsamı ≥ %60, servis katmanı ≥ %75 (JaCoCo).

```bash
cd backend
./mvnw test                                  # unit
./mvnw verify                                # unit + integration + JaCoCo
./mvnw -Dtest=ReservationConcurrencyIT test
```

---

## 16. Gereksinimler (FR/NFR)

### 16.1 Fonksiyonel
| ID | Gereksinim | Öncelik | Sahip |
|---|---|---|---|
| FR-AUTH-01 | Şirket bilgileriyle kayıt, BUYER/SELLER rol seçimi | Must | Ferruh |
| FR-AUTH-02 | Giriş; askıdaki kullanıcı giremez | Must | Ferruh |
| FR-AUTH-03 | Profil/şirket güncelleme | Should | Ferruh |
| FR-ADM-01 | Admin kullanıcı askıya alma/aktifleştirme | Must | Ferruh |
| FR-AUD-01 | Her durum değişikliği kim/ne zaman/gerekçe ile silinemez kayıt | Must | Ferruh |
| FR-FILE-01 | Güvenli dosya yükleme (tip/boyut/içerik) | Must | Ferruh |
| FR-LST-01 | Spesifikasyon, sahiplik, miktar, durum, konum, fiyat içeren yapılandırılmış ilan | Must | Seyyidziya |
| FR-LST-02 | İlana fotoğraf ve belge ekleme | Must | Seyyidziya |
| FR-LST-03 | Taslak kaydetme, ön şartlar sağlanınca yayınlama | Must | Seyyidziya |
| FR-LST-04 | Müsait/rezerve/satıldı/yayından kalktı durumunun gösterimi | Must | Seyyidziya |
| FR-LST-05 | Geri çekme ve yeniden yayınlama | Should | Seyyidziya |
| FR-STK-01 | Toplam/rezerve/satılan miktarların tutarlı tutulması | Must | Emircan |
| FR-RSV-01 | min sipariş ≤ q ≤ müsait aralığında rezervasyon | Must | Emircan |
| FR-RSV-02 | Aynı miktarın eşzamanlı çift rezervasyonunun engellenmesi | Must | Emircan |
| FR-RSV-03 | Kabul/ret/iptal (gerekçeli) | Must | Emircan |
| FR-RSV-04 | Süresi dolan rezervasyonların otomatik düşmesi | Must | Emircan |
| FR-SRC-01 | Çap, sınıf, durum, boy, şehir, min miktar, max fiyat, sertifika filtreleri + sıralama | Must | Polat |
| FR-SRC-02 | 3 ilana kadar yan yana karşılaştırma | Should | Polat |
| FR-SRC-03 | Arama kriterlerini kaydetme | Should | Polat |
| FR-NTF-01 | Kayıtlı aramayla eşleşen yeni ilanda bildirim | Should | Polat |
| FR-NTF-02 | Rezervasyon/işlem durum değişikliklerinde bildirim | Must | Polat |
| FR-AGR-01 | Kabul edilmiş rezervasyondan anlaşma önerme, alıcı onayı | Must | Furkan |
| FR-AGR-02 | Teslimat planlama ve kanıtla kaydetme | Must | Furkan |
| FR-AGR-03 | Alıcı onayıyla işlemi tamamlama | Must | Furkan |
| FR-AGR-04 | Teslimattan önce gerekçeli iptal, miktarın geri dönmesi | Should | Furkan |
| FR-COM-01 | Yapılandırılabilir komisyon hesaplama ve gösterme | Must | Furkan |
| FR-COM-02 | Admin komisyon değişikliği; geçmiş işlemler etkilenmez | Must | Furkan |
| FR-DSH-01 | Satıcı/alıcı özet panosu | Should | Yusuf |
| FR-DSH-02 | Admin platform istatistikleri + CSV | Should | Yusuf |

### 16.2 Fonksiyonel olmayan
| ID | Gereksinim | Sahip |
|---|---|---|
| NFR-SEC-01 | BCrypt, JWT, rol + sahiplik kontrolü; dev header sadece dev/test profilinde | Ferruh |
| NFR-SEC-02 | Sunucu tarafı validasyon her uçta | Herkes |
| NFR-DATA-01 | `reserved + sold ≤ total` her koşulda | Emircan |
| NFR-DATA-02 | Durum geçmişi değiştirilemez | Ferruh |
| NFR-PERF-01 | 1.000 ilanla arama < 1 sn | Polat |
| NFR-USE-01 | Türkçe, responsive arayüz | Herkes |
| NFR-MAINT-01 | Yeni kategori/strateji/kanal mevcut kodu değiştirmeden | Herkes |
| NFR-TEST-01 | Kapsam ≥ %60 (servis ≥ %75) | Yusuf |
| NFR-PORT-01 | Docker + README ile ≤ 15 dk kurulum | Ferruh |

### 16.3 Use-case listesi (Yusuf)
- **Satıcı:** Kayıt/Giriş · İlan oluştur · Foto/belge ekle · Yayınla · Düzenle · Geri çek · Rezervasyon kabul/ret · Anlaşma öner · Teslimat planla · Teslimatı kaydet · İşlemi iptal et · Panoyu gör
- **Alıcı:** Kayıt/Giriş · Ara/filtrele · Karşılaştır · Aramayı kaydet · Rezerve et · Rezervasyon iptal · Anlaşmayı onayla · Teslim aldım · Bildirimler · Panoyu gör
- **Admin:** Kullanıcı askıya al · Komisyon ayarla · Platform panosu · CSV indir
- **Sistem:** Süresi dolanları düşür · Eşleşme bildirimi gönder
- `<<include>>`: Rezerve et → Müsait miktarı doğrula; Anlaşmayı onayla → Komisyon hesapla. `<<extend>>`: Aramayı kaydet → Ara.

---

## 17. Endüstri Ziyareti / Paydaş Görüşmesi

### 17.1 Kimlerle
| Paydaş | Sorumlu |
|---|---|
| İnşaat demiri tedarikçisi / demir deposu (ziyaret) | Yusuf + Polat |
| Müteahhit / şantiye şefi | Seyyidziya, Emircan |
| İnşaat firması satınalmacısı | Furkan |
| Küçük ölçekli usta / alıcı | Ferruh |

Ziyaret mümkün değilse Yusuf 1. gün hocaya alternatif sorar (çevrimiçi görüşme + anket).

### 17.2 Sorular (15–20 dk)
**Satıcı tarafı (Yusuf):** 1) Proje sonunda ne kadar, hangi çapta, hangi durumda fazla demir kalıyor? 2) Şu an nasıl değerlendiriyorsunuz? 3) Bir alıcıya söz verip başkasına sattığınız oldu mu? 4) İlanda alıcının mutlaka görmesi gerekenler? 5) Rezervasyonu ne kadar tutarsınız? 6) Teslimat kimde, hangi belgeyle? 7) Makul komisyon modeli?
**Alıcı tarafı (Polat):** 8) Hangi kriterlere göre ararsınız, en önemlisi? 9) Uygunluğa nasıl karar verirsiniz? 10) Uygun ilanda haberdar olmak ister misiniz, hangi kanaldan? 11) Anlaşma sonrası neyin kayıt altında olmasını istersiniz? 12) Fazla malzemede yaşadığınız sorunlar?
**Kapanış:** 13) Böyle bir platformu kullanır mıydınız? Ne ikna eder / vazgeçirir?

### 17.3 İzin ve etik
Amaç anlatılır; kayıt/fotoğraf yalnızca izinle; isimler dokümanda anonim ("Tedarikçi A"); yüz/plaka/tabela izinsiz çekilmez; kişisel veriler AI'a girilmez; mümkünse kısa yazılı izin formu.

### 17.4 Çıktı tablosu
| # | Paydaş | Yöntem | Tarih | Bulgu | Etkilenen gereksinim |
|---|---|---|---|---|---|
| 1 | Tedarikçi A | Ziyaret | | "Aynı demiri iki müşteriye söz verdik" | FR-RSV-01, FR-RSV-02 |
| 2 | Müteahhit B | Telefon | | "Sertifikasız demir alamayız" | FR-LST-01, FR-SRC-01 |

---

## 18. AI Kullanım Kaydı

### 18.1 Kurallar
Her kullanım aynı gün: araç, model/versiyon, tarih, amaç, prompt, yanıt özeti, kullanılan miktar, doğrulama yöntemi + ekran görüntüsü (`docs/ai-log/screenshots/<isim>/`). Kod üstüne `// AI-assisted: ...`.

### 18.2 `docs/ai-log/<isim>.md` şablonu
```markdown
## AI-<isim>-01
- **Tarih:** 2026-12-22
- **Araç / Model:** <araç> — <arayüzde görünen model adı/versiyonu>
- **Amaç:** TieredCommissionStrategy'de dilim sınırı hatası
- **Prompt:** "<tam metin>"
- **Yanıt özeti:** <2-3 cümle>
- **Kullanım:** 4 satırlık karşılaştırma düzeltmesi
- **Doğrulama:** sınır değer testi eklendi, geçti
- **Sorun/sınırlama:** ilk öneri double kullanıyordu → BigDecimal'e çevrildi
- **Ekran görüntüsü:** screenshots/furkan/2026-12-22-01.png
- **Kod konumu:** commission/domain/TieredCommissionStrategy.java#L34-L38
```

### 18.3 Birleşik log (Yusuf)
Tablo (ID, kişi, tarih, araç/model, amaç, miktar, doğrulama) + en az 1 sayfa tartışma: faydalar; halüsinasyon, yanlış kod, güvenlik riski, önyargı, aşırı bağımlılık — her biri için projeden gerçek örnek ve ekip önlemleri.

---

## 19. Doküman Şablonları

### 19.1 SRS (Yusuf)
1. Giriş (amaç, kapsam, tanımlar) 2. Paydaşlar ve gereksinim toplama (bulgu → gereksinim) 3. Genel tanım (roller, varsayımlar, kısıtlar, kapsam dışı) 4. Fonksiyonel gereksinimler 5. Use-case diyagramı + en az 5 tam use-case açıklaması 6. NFR 7. Veri gereksinimleri (ER) 8. İzlenebilirlik matrisi (FR ↔ UC ↔ Modül ↔ Test ID)

### 19.2 Tasarım dokümanı (Ferruh editör)
1. Mimari (modüler monolit, contracts + stub modeli) 2. Teknoloji gerekçeleri 3. Modüller (herkes ½–1 sayfa) 4. UML (class genel + modül, 6+ sequence, 3 state, use-case, ER) 5. Desenler (Furkan editör) 6. Eşzamanlılık (Emircan) 7. Güvenlik 8. OOP & SOLID 9. Hata yönetimi & validasyon 10. Sınırlamalar & gelecek çalışma

### 19.3 Test raporu (Yusuf)
1. Strateji 2. Ortam 3. Test case tabloları:

| TC ID | FR | Tür | Senaryo | Ön koşul | Adımlar | Beklenen | Gerçek | Durum | Sınıf#metot |
|---|---|---|---|---|---|---|---|---|---|
| TC-RSV-07 | FR-RSV-02 | Concurrency | 10 alıcı × 3 ton, 10 tonluk stok | İlan PUBLISHED | 10 paralel istek | 3 başarı, 7 × 409, reserved=9.000 | Aynı | ✅ | ReservationConcurrencyIT#tenBuyers |

4. Özet + kapsam 5. Bulunan hatalar 6. Güvenlik testleri 7. Sınırlı alanlar

### 19.4 README (Ferruh)
Proje tanımı · Ekran görüntüleri · Gereksinimler · Kurulum (`docker compose up -d`; `cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`; `cd frontend && npm ci && npm run dev`) · Yapılandırma · Demo hesapları · Kullanım kılavuzu · Testler · Swagger · Proje yapısı · Ekip ve modül sahipleri · Doküman linkleri.

---

## 20. Demo Senaryosu (~5 dk)

Demo öncesi: `docker compose down -v` → temiz DB + dev seed.
1. **(Yusuf)** Ana sayfa → problem.
2. **(Polat)** alici1: "Ø16 B500C, İzmir, min 5 ton" ara → kaydet.
3. **(Seyyidziya)** satici1: yeni ilan Ø16, B500C, 12 m, `SURPLUS_CLEAN`, sertifikalı, 10 ton, min 2, 21.500 TL/ton, İzmir → foto → yayınla.
4. **(Polat)** alici1'in zili yanar → eşleşme → ilana git.
5. **(Emircan)** alici1 ve alici2 aynı anda 6'şar ton → biri başarılı, diğeri "Yalnızca 4.000 ton müsait"; miktar çubuğu 6 rezerve / 4 müsait.
6. **(Emircan)** satici1 → kabul.
7. **(Furkan)** anlaşma öner (21.000) → komisyon önizleme → alici1 onay → teslimat planla → irsaliye fotoğrafıyla teslim → alici1 tamamla → zaman çizelgesi.
8. **(Furkan)** admin → TIERED → yeni önizleme farklı, tamamlanan işlem aynı.
9. **(Yusuf)** admin dashboard → grafikler, CSV.
10. **(Ferruh)** admin → kullanıcı askıya al → giriş yapamıyor; Swagger'da 401/403.

Yedek: ekran kaydı videosu.

---

## 21. Sunum Planı (Hafta 15)

### 21.1 Genel sunum (~10 dk)
| Süre | Konu | Konuşan |
|---|---|---|
| 0:00–1:30 | Problem, paydaş bulguları, ziyaret, gereksinimler | Yusuf |
| 1:30–3:00 | Mimari, bağımsız modül modeli, güvenlik, Git | Ferruh |
| 3:00–4:00 | Yapılandırılmış ilan + State | Seyyidziya |
| 4:00–5:00 | Arama + eşleşme + Observer/Specification | Polat |
| 5:00–6:15 | **Eşzamanlı rezervasyon** | Emircan |
| 6:15–7:15 | İşlem akışı + Strategy komisyon | Furkan |
| 7:15–9:15 | Canlı demo (herkes kendi adımı) | Hepsi |
| 9:15–10:00 | Testler, AI kullanımı, dersler | Yusuf |

### 21.2 Ofiste detaylı demo
Herkes: kendi kodunu IDE'de açıp her satırı açıklayabilmeli; `git log --author="<isim>" --oneline`; kendi testlerini çalıştırmalı; AI log kayıtlarını ve ilgili kodu göstermeli.

### 21.3 Olası sorular (herkes hazır olsun)
1. İki alıcı aynı anda rezerve ederse ne olur? Neden pessimistic lock? 2. Neden `synchronized` yetmez? 3. Süre dolunca ne olur, zamanlayıcı çökerse? 4. Komisyon değişince eski işlemler neden değişmiyor? 5. State yerine switch kullansaydınız? 6. Bildirim hatası rezervasyonu bozar mı? (AFTER_COMMIT) 7. Yeni kategori eklemek için ne değişir? 8. Hangi SOLID nerede? 9. Başkasının ilanını düzenlemeye çalışırsam? 10. Hangi kodu AI yazdı, nasıl doğruladınız? 11. Paydaş görüşmesi neyi değiştirdi? 12. En önemli testiniz? 13. Entity'leri neden API'den döndürmüyorsunuz? 14. Para için neden BigDecimal? 15. Stub'lar neydi, neden kullandınız? 16. Dev header güvenlik açığı mı? (sadece dev/test profilinde, prod'da kapalı)

---

## 22. Riskler

| Risk | Önlem | Sorumlu |
|---|---|---|
| 1. Gün Kiti gecikir | Ek A–E hazır kod; gecikirse Seyyidziya + Emircan kitin backend kısmına yardım eder | Ferruh |
| Sözleşme sonradan değişmek zorunda kalır | Bölüm 1.4: sadece ekleme; Issue + sahibi değiştirir | Sözleşme sahibi |
| Stub silinmeden kalır | Sprint 2 sonu entegrasyon gününde `grep -r "Stub" src/main` = boş olmalı | Ferruh |
| Merge çakışmaları | Klasör sahipliği, CODEOWNERS, küçük PR | Herkes |
| Bir üye katkı yapamaz | Haftalık toplantıda erken fark; reviewer'ı destek olur; hocaya erken bildirim | Ferruh |
| Ziyaret olmaz | 1. gün hocaya alternatif | Yusuf |
| Testcontainers çalışmaz | Docker Desktop 1. gün kontrol; CI'da her zaman çalışır | Ferruh |
| Demo hatası | Temiz DB + seed, 2 prova, yedek video | Yusuf |
| AI'a aşırı bağımlılık | "Açıklayamıyorsan merge etme" kuralı | Herkes |
| Doküman son güne kalır | DoD'ye dahil | Herkes |

---

## 23. Definition of Done

- [ ] Kod kendi klasöründe; başka modülden sadece `contracts/` import edilmiş.
- [ ] Unit + integration testler (mutlu yol + en az 1 hata senaryosu) yeşil.
- [ ] Sunucu tarafı validasyon + yetki/sahiplik kontrolü var.
- [ ] Frontend'de yükleniyor/hata/boş durumları var.
- [ ] PR şablonu dolu, 1 onay, CI yeşil, `develop`'a merge.
- [ ] AI kullanıldıysa loglandı.
- [ ] İlgili doküman/UML güncel.
- [ ] Gerçek implementasyon geldiyse stub silindi.

---

## Ek A — Veritabanı Şeması (tam SQL)

> 1. Gün Kiti'nde Ferruh bu blokları **ilgili kişinin klasörüne** dosya olarak koyar. Dosya o andan itibaren o kişinindir.

### A.1 `db/migration/ferruh/V1_01__init_users_audit_files.sql`
```sql
CREATE TABLE companies (
  id            BIGSERIAL PRIMARY KEY,
  name          VARCHAR(150) NOT NULL,
  tax_number    VARCHAR(10)  NOT NULL UNIQUE,
  city          VARCHAR(50)  NOT NULL,
  phone         VARCHAR(20)  NOT NULL,
  company_type  VARCHAR(30)  NOT NULL CHECK (company_type IN ('CONTRACTOR','SUPPLIER','OTHER')),
  created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
  updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE users (
  id             BIGSERIAL PRIMARY KEY,
  email          VARCHAR(120) NOT NULL UNIQUE,
  password_hash  VARCHAR(100) NOT NULL,
  full_name      VARCHAR(100) NOT NULL,
  company_id     BIGINT REFERENCES companies(id),
  status         VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','SUSPENDED')),
  created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
  updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE user_roles (
  user_id  BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role     VARCHAR(20) NOT NULL CHECK (role IN ('BUYER','SELLER','ADMIN')),
  PRIMARY KEY (user_id, role)
);

CREATE TABLE stored_files (
  id             BIGSERIAL PRIMARY KEY,
  original_name  VARCHAR(255) NOT NULL,
  content_type   VARCHAR(100) NOT NULL,
  size_bytes     BIGINT       NOT NULL,
  storage_path   VARCHAR(500) NOT NULL,
  uploaded_by    BIGINT REFERENCES users(id),
  uploaded_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE status_history (
  id             BIGSERIAL PRIMARY KEY,
  entity_type    VARCHAR(30)  NOT NULL CHECK (entity_type IN ('LISTING','RESERVATION','AGREEMENT')),
  entity_id      BIGINT       NOT NULL,
  from_status    VARCHAR(30),
  to_status      VARCHAR(30)  NOT NULL,
  actor_user_id  BIGINT REFERENCES users(id),      -- NULL = SYSTEM
  note           VARCHAR(500),
  occurred_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_status_history_entity ON status_history(entity_type, entity_id, occurred_at);

-- status_history değiştirilemez: UPDATE/DELETE engeli
CREATE OR REPLACE FUNCTION prevent_history_change() RETURNS trigger AS $$
BEGIN RAISE EXCEPTION 'status_history is append-only'; END; $$ LANGUAGE plpgsql;
CREATE TRIGGER trg_status_history_immutable BEFORE UPDATE OR DELETE ON status_history
  FOR EACH ROW EXECUTE FUNCTION prevent_history_change();
```
> Not: Testlerde `TRUNCATE` trigger'ı tetiklemez, temizlik çalışır.

### A.2 `db/migration/seyyidziya/V2_01__init_listings.sql`
```sql
CREATE TABLE listings (
  id                    BIGSERIAL PRIMARY KEY,
  seller_id             BIGINT        NOT NULL REFERENCES users(id),
  company_id            BIGINT        NOT NULL REFERENCES companies(id),
  title                 VARCHAR(120)  NOT NULL,
  description           TEXT,
  diameter_mm           INT           NOT NULL CHECK (diameter_mm IN (8,10,12,14,16,18,20,22,25,28,32)),
  steel_grade           VARCHAR(10)   NOT NULL CHECK (steel_grade IN ('B420C','B500C')),
  length_type           VARCHAR(20)   NOT NULL CHECK (length_type IN ('STANDARD_12M','CUT_PIECES')),
  avg_length_m          NUMERIC(5,2),
  material_condition    VARCHAR(30)   NOT NULL CHECK (material_condition IN ('NEW_UNUSED','SURPLUS_CLEAN','LIGHT_SURFACE_RUST','BENT_OR_CUT')),
  has_mill_certificate  BOOLEAN       NOT NULL DEFAULT FALSE,
  min_order_ton         NUMERIC(12,3) NOT NULL CHECK (min_order_ton > 0),
  unit_price_try        NUMERIC(14,2) NOT NULL CHECK (unit_price_try > 0),
  city                  VARCHAR(50)   NOT NULL,
  district              VARCHAR(50)   NOT NULL,
  address_line          VARCHAR(250),
  latitude              NUMERIC(9,6),
  longitude             NUMERIC(9,6),
  ownership_declared    BOOLEAN       NOT NULL DEFAULT FALSE,
  lifecycle             VARCHAR(20)   NOT NULL DEFAULT 'DRAFT' CHECK (lifecycle IN ('DRAFT','PUBLISHED','WITHDRAWN','CLOSED')),
  published_at          TIMESTAMPTZ,
  version               BIGINT        NOT NULL DEFAULT 0,
  created_at            TIMESTAMPTZ   NOT NULL DEFAULT now(),
  updated_at            TIMESTAMPTZ   NOT NULL DEFAULT now(),
  CONSTRAINT chk_cut_length CHECK (length_type <> 'CUT_PIECES' OR (avg_length_m BETWEEN 0.5 AND 12))
);
CREATE INDEX ix_listings_lifecycle ON listings(lifecycle);
CREATE INDEX ix_listings_search ON listings(diameter_mm, steel_grade, city);
CREATE INDEX ix_listings_price ON listings(unit_price_try);
CREATE INDEX ix_listings_seller ON listings(seller_id);

CREATE TABLE listing_photos (
  id          BIGSERIAL PRIMARY KEY,
  listing_id  BIGINT NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
  file_id     BIGINT NOT NULL REFERENCES stored_files(id),
  sort_order  INT    NOT NULL DEFAULT 0
);

CREATE TABLE listing_documents (
  id          BIGSERIAL PRIMARY KEY,
  listing_id  BIGINT      NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
  file_id     BIGINT      NOT NULL REFERENCES stored_files(id),
  doc_type    VARCHAR(30) NOT NULL CHECK (doc_type IN ('MILL_CERTIFICATE','OWNERSHIP_PROOF','OTHER'))
);
```

### A.3 `db/migration/polat/V3_01__init_search_notification.sql`
```sql
CREATE TABLE saved_searches (
  id                    BIGSERIAL PRIMARY KEY,
  buyer_id              BIGINT       NOT NULL REFERENCES users(id),
  name                  VARCHAR(80)  NOT NULL,
  diameter_mm           INT,
  steel_grade           VARCHAR(10),
  material_condition    VARCHAR(30),
  length_type           VARCHAR(20),
  city                  VARCHAR(50),
  min_quantity_ton      NUMERIC(12,3),
  max_unit_price_try    NUMERIC(14,2),
  has_mill_certificate  BOOLEAN,
  active                BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at            TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_saved_searches_active ON saved_searches(active);

CREATE TABLE notifications (
  id            BIGSERIAL PRIMARY KEY,
  recipient_id  BIGINT       NOT NULL REFERENCES users(id),
  type          VARCHAR(40)  NOT NULL,
  title         VARCHAR(150) NOT NULL,
  message       VARCHAR(500) NOT NULL,
  link          VARCHAR(200),
  ref_key       VARCHAR(80),          -- tekrar bildirimi önlemek için (ör. 'MATCH:1001:4')
  is_read       BOOLEAN      NOT NULL DEFAULT FALSE,
  created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_notifications_recipient ON notifications(recipient_id, is_read, created_at DESC);
CREATE UNIQUE INDEX ux_notifications_ref ON notifications(recipient_id, ref_key) WHERE ref_key IS NOT NULL;
```

### A.4 `db/migration/emircan/V4_01__init_stock_reservation.sql`
```sql
CREATE TABLE listing_stocks (
  listing_id    BIGINT        PRIMARY KEY REFERENCES listings(id) ON DELETE CASCADE,
  total_ton     NUMERIC(12,3) NOT NULL CHECK (total_ton > 0 AND total_ton <= 1000),
  reserved_ton  NUMERIC(12,3) NOT NULL DEFAULT 0,
  sold_ton      NUMERIC(12,3) NOT NULL DEFAULT 0,
  version       BIGINT        NOT NULL DEFAULT 0,
  updated_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
  CONSTRAINT chk_stock_non_negative CHECK (reserved_ton >= 0 AND sold_ton >= 0),
  CONSTRAINT chk_stock_not_oversold CHECK (reserved_ton + sold_ton <= total_ton)
);

CREATE TABLE reservations (
  id                   BIGSERIAL PRIMARY KEY,
  listing_id           BIGINT        NOT NULL REFERENCES listings(id),
  buyer_id             BIGINT        NOT NULL REFERENCES users(id),
  seller_id            BIGINT        NOT NULL REFERENCES users(id),
  quantity_ton         NUMERIC(12,3) NOT NULL CHECK (quantity_ton > 0),
  unit_price_snapshot  NUMERIC(14,2) NOT NULL,
  buyer_note           VARCHAR(500),
  status               VARCHAR(20)   NOT NULL CHECK (status IN ('PENDING','ACCEPTED','REJECTED','CANCELLED','EXPIRED','CONVERTED')),
  expires_at           TIMESTAMPTZ,
  decided_at           TIMESTAMPTZ,
  decision_reason      VARCHAR(500),
  version              BIGINT        NOT NULL DEFAULT 0,
  created_at           TIMESTAMPTZ   NOT NULL DEFAULT now(),
  updated_at           TIMESTAMPTZ   NOT NULL DEFAULT now(),
  CONSTRAINT chk_not_own_listing CHECK (buyer_id <> seller_id)
);
CREATE UNIQUE INDEX ux_active_reservation ON reservations(listing_id, buyer_id) WHERE status IN ('PENDING','ACCEPTED');
CREATE INDEX ix_reservations_expiry ON reservations(status, expires_at);
CREATE INDEX ix_reservations_buyer ON reservations(buyer_id);
CREATE INDEX ix_reservations_seller ON reservations(seller_id);
```

### A.5 `db/migration/furkan/V5_01__init_agreement_commission.sql`
```sql
CREATE TABLE commission_configs (
  id               BIGSERIAL PRIMARY KEY,
  strategy_type    VARCHAR(30) NOT NULL CHECK (strategy_type IN ('PERCENTAGE','TIERED','FIXED_PLUS_PERCENTAGE')),
  parameters_json  TEXT        NOT NULL,
  payer            VARCHAR(10) NOT NULL CHECK (payer IN ('SELLER','BUYER','SPLIT')),
  active           BOOLEAN     NOT NULL DEFAULT FALSE,
  valid_from       TIMESTAMPTZ NOT NULL DEFAULT now(),
  created_by       BIGINT REFERENCES users(id)
);
CREATE UNIQUE INDEX ux_commission_single_active ON commission_configs(active) WHERE active;

-- Varsayılan config (dev seed değil, her ortamda gerekli)
INSERT INTO commission_configs (strategy_type, parameters_json, payer, active)
VALUES ('PERCENTAGE', '{"rate":0.03}', 'SELLER', TRUE);

CREATE TABLE sale_agreements (
  id                        BIGSERIAL PRIMARY KEY,
  reservation_id            BIGINT        NOT NULL REFERENCES reservations(id),
  listing_id                BIGINT        NOT NULL REFERENCES listings(id),
  seller_id                 BIGINT        NOT NULL REFERENCES users(id),
  buyer_id                  BIGINT        NOT NULL REFERENCES users(id),
  quantity_ton              NUMERIC(12,3) NOT NULL,
  unit_price_try            NUMERIC(14,2) NOT NULL CHECK (unit_price_try > 0),
  total_amount_try          NUMERIC(14,2) NOT NULL,
  delivery_method           VARCHAR(20)   NOT NULL CHECK (delivery_method IN ('SELLER_DELIVERS','BUYER_PICKUP')),
  delivery_address          VARCHAR(250),
  planned_delivery_date     DATE          NOT NULL,
  terms                     TEXT,
  status                    VARCHAR(25)   NOT NULL CHECK (status IN ('PROPOSED','AGREED','DELIVERY_SCHEDULED','DELIVERED','COMPLETED','CANCELLED')),
  commission_strategy       VARCHAR(30),
  commission_params_snapshot TEXT,
  commission_amount_try     NUMERIC(14,2),
  cancel_reason             VARCHAR(500),
  agreed_at                 TIMESTAMPTZ,
  completed_at              TIMESTAMPTZ,
  version                   BIGINT        NOT NULL DEFAULT 0,
  created_at                TIMESTAMPTZ   NOT NULL DEFAULT now(),
  updated_at                TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_active_agreement ON sale_agreements(reservation_id) WHERE status <> 'CANCELLED';
CREATE INDEX ix_agreements_parties ON sale_agreements(seller_id, buyer_id, status);

CREATE TABLE deliveries (
  id                      BIGSERIAL PRIMARY KEY,
  agreement_id            BIGINT        NOT NULL UNIQUE REFERENCES sale_agreements(id),
  scheduled_date          DATE,
  carrier_name            VARCHAR(100),
  vehicle_plate           VARCHAR(15),
  delivered_at            TIMESTAMPTZ,
  delivered_quantity_ton  NUMERIC(12,3),
  proof_file_id           BIGINT REFERENCES stored_files(id),
  receiver_name           VARCHAR(100),
  notes                   VARCHAR(500)
);

CREATE TABLE commission_records (
  id                     BIGSERIAL PRIMARY KEY,
  agreement_id           BIGINT        NOT NULL UNIQUE REFERENCES sale_agreements(id),
  base_amount_try        NUMERIC(14,2) NOT NULL,
  commission_amount_try  NUMERIC(14,2) NOT NULL,
  strategy_type          VARCHAR(30)   NOT NULL,
  parameters_json        TEXT          NOT NULL,
  payer                  VARCHAR(10)   NOT NULL,
  status                 VARCHAR(10)   NOT NULL CHECK (status IN ('ESTIMATED','FINAL','VOIDED')),
  calculated_at          TIMESTAMPTZ   NOT NULL DEFAULT now()
);
```

---

## Ek B — Java Sözleşme Kodu

> Paket kökü `com.surplusloop.contracts`. 1. Gün Kiti'nde **birebir** eklenir. Değişiklik kuralı Bölüm 1.4.

### B.1 `contracts.user` (sahibi Ferruh)
```java
package com.surplusloop.contracts.user;

public enum Role { BUYER, SELLER, ADMIN }

public interface CurrentUserProvider {
    Long currentUserId();                 // giriş yoksa UnauthorizedException
    java.util.Set<Role> currentRoles();
    boolean hasRole(Role role);
    boolean isAuthenticated();
}

public record UserSummary(Long id, String fullName, String email,
                          Long companyId, String companyName, String city,
                          java.util.Set<Role> roles, boolean active) {}

public interface UserQueryService {
    UserSummary getSummary(Long userId);  // yoksa NotFoundException
    boolean isActive(Long userId);
}
```

### B.2 `contracts.audit` (Ferruh)
```java
package com.surplusloop.contracts.audit;

public enum EntityType { LISTING, RESERVATION, AGREEMENT }

public interface AuditService {
    /** actorUserId null => SYSTEM. Çağıranın transaction'ına katılır. */
    void record(EntityType type, Long entityId, String fromStatus, String toStatus, Long actorUserId, String note);
}
```

### B.3 `contracts.file` (Ferruh)
```java
package com.surplusloop.contracts.file;

public record StoredFileInfo(Long id, String originalName, String contentType, long sizeBytes) {}

public interface FileStorageService {
    StoredFileInfo store(org.springframework.web.multipart.MultipartFile file, Long uploaderId); // tip/boyut hatası => ValidationException
    org.springframework.core.io.Resource load(Long fileId);
    StoredFileInfo getInfo(Long fileId);
    boolean exists(Long fileId);
}
```

### B.4 `contracts.listing` (Seyyidziya)
```java
package com.surplusloop.contracts.listing;

import java.math.BigDecimal;
import java.time.Instant;

public enum ListingLifecycle { DRAFT, PUBLISHED, WITHDRAWN, CLOSED }
public enum ListingDisplayStatus { DRAFT, AVAILABLE, RESERVED, SOLD, WITHDRAWN }

public record ListingSummary(
        Long id, Long sellerId, Long companyId, String sellerCompanyName,
        String title, int diameterMm, String steelGrade, String lengthType,
        String materialCondition, boolean hasMillCertificate,
        String city, String district,
        BigDecimal unitPriceTry, BigDecimal minOrderTon,
        ListingLifecycle lifecycle, Long coverPhotoFileId, Instant publishedAt) {}

public interface ListingQueryService {
    ListingSummary getSummary(Long listingId);   // yoksa NotFoundException
    boolean isPublished(Long listingId);
}
```

### B.5 `contracts.stock` (Emircan)
```java
package com.surplusloop.contracts.stock;

import java.math.BigDecimal;

public record StockSnapshot(Long listingId, BigDecimal totalTon, BigDecimal reservedTon, BigDecimal soldTon) {
    public BigDecimal availableTon() { return totalTon.subtract(reservedTon).subtract(soldTon); }
}

public interface StockService {
    /** İlan oluşturulurken (Seyyidziya). Aynı transaction. */
    void initialize(Long listingId, BigDecimal totalTon);
    /** Kilitler; newTotal < reserved + sold ise ConflictException("TOTAL_BELOW_COMMITTED"). */
    void changeTotal(Long listingId, BigDecimal newTotalTon);
    StockSnapshot get(Long listingId);
    java.util.Map<Long, StockSnapshot> getAll(java.util.Collection<Long> listingIds);
    /** Kilitler; AGREED iptalinde (Furkan): sold -= q. */
    void revertSale(Long listingId, BigDecimal quantityTon);
}
```

### B.6 `contracts.reservation` (Emircan)
```java
package com.surplusloop.contracts.reservation;

import java.math.BigDecimal;
import java.time.Instant;

public record ReservationSummary(Long id, Long listingId, Long buyerId, Long sellerId,
                                 BigDecimal quantityTon, BigDecimal unitPriceSnapshot,
                                 String status, Instant expiresAt) {}

public interface ReservationLifecycleService {
    /** ACCEPTED ve süresi dolmamış değilse ConflictException("RESERVATION_NOT_ACCEPTED"). */
    ReservationSummary getAcceptedForAgreement(Long reservationId);
    /** Propagation.MANDATORY. Stoğu kilitler, reserved -> sold, rezervasyon CONVERTED. */
    void markConverted(Long reservationId);
    boolean isParty(Long reservationId, Long userId);
}
```

### B.7 `contracts.agreement` ve `contracts.commission` (Furkan)
```java
package com.surplusloop.contracts.agreement;
public interface AgreementQueryService {
    boolean isParty(Long agreementId, Long userId);
}

package com.surplusloop.contracts.commission;
import java.math.BigDecimal;
public record CommissionResult(BigDecimal amountTry, String strategyType, String parametersJson, String payer) {}
public interface CommissionCalculator {
    CommissionResult calculate(BigDecimal baseAmountTry);   // <= 0 ise ValidationException
}
```

### B.8 `contracts.notification` (Polat)
```java
package com.surplusloop.contracts.notification;
public enum NotificationType {
    LISTING_MATCH,
    RESERVATION_CREATED, RESERVATION_ACCEPTED, RESERVATION_REJECTED, RESERVATION_CANCELLED, RESERVATION_EXPIRED,
    AGREEMENT_PROPOSED, AGREEMENT_CONFIRMED, DELIVERY_SCHEDULED, DELIVERY_RECORDED,
    TRANSACTION_COMPLETED, TRANSACTION_CANCELLED,
    ACCOUNT_SUSPENDED
}
```

### B.9 `contracts.events` (her event'in sahibi = yayıncı)
```java
package com.surplusloop.contracts.events;

import java.math.BigDecimal;
import java.time.LocalDate;

// Seyyidziya
public record ListingPublishedEvent(Long listingId, Long sellerId) {}
public record ListingWithdrawnEvent(Long listingId, Long sellerId) {}
// Emircan
public record ListingSoldOutEvent(Long listingId) {}
public record ReservationCreatedEvent(Long reservationId, Long listingId, Long buyerId, Long sellerId, BigDecimal quantityTon) {}
public record ReservationAcceptedEvent(Long reservationId, Long listingId, Long buyerId, Long sellerId) {}
public record ReservationRejectedEvent(Long reservationId, Long listingId, Long buyerId, String reason) {}
public record ReservationCancelledEvent(Long reservationId, Long listingId, Long cancelledByUserId, Long notifyUserId, String reason) {}
public record ReservationExpiredEvent(Long reservationId, Long listingId, Long buyerId, Long sellerId) {}
// Furkan
public record AgreementProposedEvent(Long agreementId, Long sellerId, Long buyerId) {}
public record AgreementConfirmedEvent(Long agreementId, Long sellerId, Long buyerId) {}
public record DeliveryScheduledEvent(Long agreementId, Long buyerId, LocalDate scheduledDate) {}
public record DeliveryRecordedEvent(Long agreementId, Long buyerId) {}
public record TransactionCompletedEvent(Long agreementId, Long sellerId, Long buyerId) {}
public record TransactionCancelledEvent(Long agreementId, Long cancelledByUserId, Long notifyUserId, String reason) {}
// Ferruh
public record UserSuspendedEvent(Long userId) {}
```
(Java'da her public record ayrı dosyadır — yukarıdakiler ayrı `.java` dosyaları olarak eklenir.)

---

## Ek C — Stub'lar ve Geliştirici Kimlik Doğrulaması

### C.1 Stub kuralı
- Her kontrat arayüzünün 1. gün **JdbcTemplate ile çalışan basit bir implementasyonu** vardır, **sahibinin paketinde**, adı `...Stub`, `@Service` ile işaretli.
- Sahibi gerçek implementasyonu (`...Impl`) eklediği PR'da stub'ı **siler** (iki bean olursa uygulama açılmaz — bu bilinçli bir uyarıdır).
- Stub'lar iş kuralı içermez; sadece "çalışan en basit davranış".

### C.2 Stub kodları (kit — Ferruh ekler)
```java
// listing/application/ListingQueryServiceStub.java  (sahibi Seyyidziya — gerçek gelince sil)
@Service @RequiredArgsConstructor
public class ListingQueryServiceStub implements ListingQueryService {
    private final JdbcTemplate jdbc;
    public ListingSummary getSummary(Long id) {
        try {
            return jdbc.queryForObject("""
                SELECT l.*, c.name AS company_name,
                       (SELECT p.file_id FROM listing_photos p WHERE p.listing_id=l.id ORDER BY p.sort_order LIMIT 1) AS cover
                FROM listings l JOIN companies c ON c.id = l.company_id WHERE l.id = ?""",
                (rs, i) -> new ListingSummary(rs.getLong("id"), rs.getLong("seller_id"), rs.getLong("company_id"),
                    rs.getString("company_name"), rs.getString("title"), rs.getInt("diameter_mm"),
                    rs.getString("steel_grade"), rs.getString("length_type"), rs.getString("material_condition"),
                    rs.getBoolean("has_mill_certificate"), rs.getString("city"), rs.getString("district"),
                    rs.getBigDecimal("unit_price_try"), rs.getBigDecimal("min_order_ton"),
                    ListingLifecycle.valueOf(rs.getString("lifecycle")),
                    (Long) rs.getObject("cover"),
                    rs.getTimestamp("published_at") == null ? null : rs.getTimestamp("published_at").toInstant()),
                id);
        } catch (EmptyResultDataAccessException e) { throw new NotFoundException("Listing " + id + " not found"); }
    }
    public boolean isPublished(Long id) { return getSummary(id).lifecycle() == ListingLifecycle.PUBLISHED; }
}
```
```java
// stock/application/StockServiceStub.java  (sahibi Emircan — gerçek gelince sil)
@Service @RequiredArgsConstructor
public class StockServiceStub implements StockService {
    private final JdbcTemplate jdbc;
    public void initialize(Long id, BigDecimal total) {
        jdbc.update("INSERT INTO listing_stocks(listing_id,total_ton) VALUES (?,?)", id, total);
    }
    public void changeTotal(Long id, BigDecimal total) {
        jdbc.update("UPDATE listing_stocks SET total_ton=? WHERE listing_id=?", total, id);
    }
    public StockSnapshot get(Long id) {
        try {
            return jdbc.queryForObject("SELECT * FROM listing_stocks WHERE listing_id=?",
                (rs, i) -> new StockSnapshot(id, rs.getBigDecimal("total_ton"), rs.getBigDecimal("reserved_ton"), rs.getBigDecimal("sold_ton")), id);
        } catch (EmptyResultDataAccessException e) { throw new NotFoundException("Stock " + id + " not found"); }
    }
    public Map<Long, StockSnapshot> getAll(Collection<Long> ids) {
        return ids.stream().collect(Collectors.toMap(i -> i, this::get));
    }
    public void revertSale(Long id, BigDecimal q) {
        jdbc.update("UPDATE listing_stocks SET sold_ton = sold_ton - ? WHERE listing_id=?", q, id);
    }
}
```
```java
// reservation/application/ReservationLifecycleServiceStub.java  (Emircan)
@Service @RequiredArgsConstructor
public class ReservationLifecycleServiceStub implements ReservationLifecycleService {
    private final JdbcTemplate jdbc;
    private ReservationSummary find(Long id) {
        return jdbc.queryForObject("SELECT * FROM reservations WHERE id=?", (rs, i) -> new ReservationSummary(
            rs.getLong("id"), rs.getLong("listing_id"), rs.getLong("buyer_id"), rs.getLong("seller_id"),
            rs.getBigDecimal("quantity_ton"), rs.getBigDecimal("unit_price_snapshot"), rs.getString("status"),
            rs.getTimestamp("expires_at") == null ? null : rs.getTimestamp("expires_at").toInstant()), id);
    }
    public ReservationSummary getAcceptedForAgreement(Long id) {
        ReservationSummary r = find(id);
        if (!"ACCEPTED".equals(r.status())) throw new ConflictException("RESERVATION_NOT_ACCEPTED", "Reservation is not accepted");
        return r;
    }
    @Transactional(propagation = Propagation.MANDATORY)
    public void markConverted(Long id) {
        ReservationSummary r = find(id);
        jdbc.update("UPDATE listing_stocks SET reserved_ton = reserved_ton - ?, sold_ton = sold_ton + ? WHERE listing_id=?",
                r.quantityTon(), r.quantityTon(), r.listingId());
        jdbc.update("UPDATE reservations SET status='CONVERTED' WHERE id=?", id);
    }
    public boolean isParty(Long id, Long userId) {
        ReservationSummary r = find(id);
        return userId.equals(r.buyerId()) || userId.equals(r.sellerId());
    }
}
```
Diğer stub'lar (aynı mantıkla, kısa):
| Stub | Paket (sahibi) | Davranış |
|---|---|---|
| `UserQueryServiceStub` | `user/application` (Ferruh) | `users ⋈ companies ⋈ user_roles` okur |
| `AuditServiceStub` | `audit/application` (Ferruh) | `status_history`'ye INSERT |
| `FileStorageServiceStub` | `file/application` (Ferruh) | dosyayı `./uploads/`'a UUID ile yazar, `stored_files`'a INSERT; kontrol yok |
| `AgreementQueryServiceStub` | `agreement/application` (Furkan) | `sale_agreements`'tan seller/buyer kontrolü |
| `CommissionCalculatorStub` | `commission/application` (Furkan) | sabit %3, `PERCENTAGE`, `SELLER` |

### C.3 Geliştirici kimlik doğrulaması (kit — Ferruh)
```java
// auth/infrastructure/DevHeaderAuthenticationFilter.java
@Component
@Profile({"dev", "test"})          // PROD'DA YOK
public class DevHeaderAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
            throws ServletException, IOException {
        String userId = req.getHeader("X-Dev-User-Id");
        if (userId != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            String roles = Optional.ofNullable(req.getHeader("X-Dev-Roles")).orElse("BUYER");
            List<SimpleGrantedAuthority> auths = Arrays.stream(roles.split(","))
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r.trim())).toList();
            var auth = new UsernamePasswordAuthenticationToken(Long.valueOf(userId), null, auths);
            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(req, res);
    }
}
```
- `SecurityConfig` bu filtreyi (varsa) `UsernamePasswordAuthenticationFilter`'dan önce ekler; JWT filtresi sonradan aynı zincire eklenir.
- `CurrentUserProviderImpl`: principal `Long` ise onu döner (JWT filtresi de principal olarak userId koyar → iki yöntem aynı şekilde çalışır).
- Frontend `client.ts`: `localStorage.devUser` varsa (`{id, roles}`) header'ları ekler; JWT varsa `Authorization` ekler.

### C.4 Test altyapısı (kit — Ferruh)
```java
// test/.../support/AbstractIntegrationTest.java
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers
public abstract class AbstractIntegrationTest {
    @Container @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper json;
    @Autowired protected JdbcTemplate jdbc;

    /** Örn: mvc.perform(post("/api/...").with(asUser(4, "BUYER"))) */
    protected static RequestPostProcessor asUser(long userId, String... roles) {
        return request -> {
            request.addHeader("X-Dev-User-Id", String.valueOf(userId));
            request.addHeader("X-Dev-Roles", String.join(",", roles));
            return request;
        };
    }

    @AfterEach
    void cleanDatabase() {
        jdbc.execute("""
            TRUNCATE commission_records, deliveries, sale_agreements, reservations, listing_stocks,
                     notifications, saved_searches, listing_documents, listing_photos, listings,
                     status_history, stored_files, user_roles, users, companies RESTART IDENTITY CASCADE""");
        // varsayılan komisyon config'i geri koy
        jdbc.update("INSERT INTO commission_configs (strategy_type, parameters_json, payer, active) " +
                    "SELECT 'PERCENTAGE','{\"rate\":0.03}','SELLER',TRUE WHERE NOT EXISTS (SELECT 1 FROM commission_configs WHERE active)");
    }
}
```
Kullanım: `@Sql("/sql/emircan/reservation-fixture.sql")` + `extends AbstractIntegrationTest`.

---

## Ek D — Demo Verisi (sabit ID'ler)

> Her kişi **kendi tablolarının** satırlarını `db/dev-seed/R__seed_<sıra>_<isim>.sql` dosyasına yazar. Tüm INSERT'ler `ON CONFLICT (id) DO NOTHING`. Dosya sonunda kendi tablolarının sequence'ini `SELECT setval('<tablo>_id_seq', 10000);` ile ileri al.
> Demo şifresi her kullanıcı için `Demo1234` → BCrypt: `$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe`

### D.1 Şirketler ve kullanıcılar — Ferruh (`R__seed_10_ferruh.sql`)
| Şirket ID | Ad | Tip | Şehir | Vergi no |
|---|---|---|---|---|
| 1 | Yıldız İnşaat | CONTRACTOR | İzmir | 1111111111 |
| 2 | Ege Demir Ticaret | SUPPLIER | Manisa | 2222222222 |
| 3 | Kaya Yapı | CONTRACTOR | İzmir | 3333333333 |
| 4 | Deniz Konut | CONTRACTOR | Aydın | 4444444444 |
| 5 | Atlas Yapı | OTHER | İstanbul | 5555555555 |

| User ID | E-posta | Ad | Şirket | Roller |
|---|---|---|---|---|
| 1 | admin@surplusloop.test | Platform Admin | — | ADMIN |
| 2 | satici1@surplusloop.test | Ahmet Yıldız | 1 | SELLER |
| 3 | satici2@surplusloop.test | Mehmet Ege | 2 | SELLER |
| 4 | alici1@surplusloop.test | Ayşe Kaya | 3 | BUYER |
| 5 | alici2@surplusloop.test | Zeynep Deniz | 4 | BUYER |
| 6 | karma@surplusloop.test | Can Atlas | 5 | BUYER, SELLER |

### D.2 İlanlar — Seyyidziya (`R__seed_20_seyyidziya.sql`) · Stoklar — Emircan (`R__seed_30_emircan.sql`)
| Listing ID | Satıcı (şirket) | Başlık | Ø | Sınıf | Boy | Durum | Sert. | Şehir/İlçe | TL/ton | Min | Lifecycle | **Stok (Emircan): total / reserved / sold** |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| 1001 | 2 (1) | Ø16 B500C fazla demir — Bornova şantiyesi | 16 | B500C | 12M | SURPLUS_CLEAN | ✔ | İzmir/Bornova | 21500 | 2 | PUBLISHED | 10.000 / 0 / 0 |
| 1002 | 2 (1) | Ø12 B420C yeni, kullanılmamış | 12 | B420C | 12M | NEW_UNUSED | ✔ | İzmir/Karşıyaka | 20800 | 1 | PUBLISHED | 4.500 / 2.000 / 0 |
| 1003 | 3 (2) | Ø20 B500C depo fazlası | 20 | B500C | 12M | SURPLUS_CLEAN | ✔ | Manisa/Yunusemre | 21200 | 5 | PUBLISHED | 25.000 / 5.000 / 0 |
| 1004 | 3 (2) | Ø8 kesilmiş parçalar, hafif pas | 8 | B420C | CUT (3.5 m) | LIGHT_SURFACE_RUST | ✘ | Manisa/Şehzadeler | 15900 | 0.5 | PUBLISHED | 2.000 / 0 / 0 |
| 1005 | 6 (5) | Ø10 B500C proje artığı | 10 | B500C | 12M | SURPLUS_CLEAN | ✔ | İstanbul/Tuzla | 21000 | 1 | PUBLISHED | 6.000 / 0 / 0 |
| 1006 | 6 (5) | Ø25 B500C büyük miktar | 25 | B500C | 12M | NEW_UNUSED | ✔ | İstanbul/Pendik | 21800 | 5 | PUBLISHED | 15.000 / 0 / 5.000 |
| 1007 | 2 (1) | Ø14 bükülmüş/kesilmiş demir | 14 | B420C | CUT (4 m) | BENT_OR_CUT | ✘ | İzmir/Buca | 14500 | 0.5 | PUBLISHED | 3.250 / 0 / 0 |
| 1008 | 3 (2) | Ø16 B420C | 16 | B420C | 12M | SURPLUS_CLEAN | ✔ | Manisa/Turgutlu | 20500 | 2 | PUBLISHED | 8.000 / 0 / 4.000 |
| 1009 | 2 (1) | Ø18 B500C (taslak) | 18 | B500C | 12M | NEW_UNUSED | ✔ | İzmir/Bornova | 21300 | 2 | DRAFT | 12.000 / 0 / 0 |
| 1010 | 6 (5) | Ø32 B500C (yayından kaldırıldı) | 32 | B500C | 12M | SURPLUS_CLEAN | ✔ | İstanbul/Tuzla | 22000 | 2 | WITHDRAWN | 5.000 / 0 / 0 |
| 1011 | 3 (2) | Ø12 B500C (tükendi) | 12 | B500C | 12M | SURPLUS_CLEAN | ✔ | Manisa/Akhisar | 20900 | 1 | CLOSED | 3.000 / 0 / 3.000 |

Tüm PUBLISHED/CLOSED ilanlarda `ownership_declared = true`, `published_at` son 30 gün içinde. Seyyidziya her ilana 1 fotoğraf bağlar: `stored_files` ID 9001–9011 (`uploads/seed/rebar-1.jpg` … `rebar-4.jpg` döngüsel; Seyyidziya stored_files satırlarını kendi seed'inde ekler — tablo Ferruh'un ama seed istisnası K5).

### D.3 Rezervasyonlar — Emircan (`R__seed_30_emircan.sql`)
| ID | Listing | Alıcı | Satıcı | Ton | Fiyat | Status | expires_at |
|---|---|---|---|---|---|---|---|
| 2001 | 1003 | 4 | 3 | 5.000 | 21200 | PENDING | now() + 20 saat |
| 2002 | 1002 | 5 | 2 | 2.000 | 20800 | ACCEPTED | now() + 60 saat |
| 2003 | 1008 | 4 | 3 | 4.000 | 20500 | CONVERTED | — |
| 2004 | 1006 | 5 | 6 | 5.000 | 21800 | CONVERTED | — |
| 2005 | 1011 | 4 | 3 | 3.000 | 20900 | CONVERTED | — |
| 2006 | 1001 | 5 | 2 | 3.000 | 21500 | EXPIRED | now() − 1 gün |

### D.4 Anlaşmalar, teslimatlar, komisyon — Furkan (`R__seed_40_furkan.sql`)
| Agreement ID | Rezervasyon | Ton × TL | Toplam | Status | Teslimat | Komisyon kaydı |
|---|---|---|---|---|---|---|
| 3001 | 2003 | 4 × 20500 | 82.000,00 | COMPLETED | teslim edildi (proof file 9101) | 2.460,00 FINAL |
| 3002 | 2004 | 5 × 21500 | 107.500,00 | DELIVERY_SCHEDULED | planlı (+3 gün, "Ege Nakliyat", 35 ABC 123) | 3.225,00 ESTIMATED |
| 3003 | 2005 | 3 × 20900 | 62.700,00 | AGREED | — | 1.881,00 ESTIMATED |

(Komisyon: PERCENTAGE 0.03, SELLER. 3002'de satıcı pazarlıkla 21.500'e indirmiş.)

### D.5 Kayıtlı aramalar ve bildirimler — Polat (`R__seed_50_polat.sql`)
| ID | Alıcı | Ad | Kriter |
|---|---|---|---|
| 4001 | 4 | İzmir Ø16 B500C | Ø16, B500C, İzmir, min 5 ton |
| 4002 | 5 | Ucuz Ø12 | Ø12, max 21000 TL |

Bildirimler 5001–5006: alici1 için RESERVATION_CREATED (satıcı 3'e, 2001), RESERVATION_ACCEPTED (alici2'ye, 2002), TRANSACTION_COMPLETED (3001, alici1 ve satici2), DELIVERY_SCHEDULED (alici2, 3002), AGREEMENT_CONFIRMED (satici2, 3003) — bir kısmı okunmuş.

### D.6 Audit kayıtları
Her kişi kendi seed'inde kendi varlıklarının durum geçmişini `status_history`'ye ekler (ör. Furkan 3001 için PROPOSED → AGREED → DELIVERY_SCHEDULED → DELIVERED → COMPLETED). Zaman çizelgesi ekranları demo için dolu görünür.

---

## Ek E — Frontend Sözleşmesi

### E.1 `src/shared/contracts.ts` (kit — Ferruh)
```ts
export type Role = 'BUYER' | 'SELLER' | 'ADMIN';
export type ListingDisplayStatus = 'DRAFT' | 'AVAILABLE' | 'RESERVED' | 'SOLD' | 'WITHDRAWN';

export interface ApiError {
  timestamp: string; status: number; code: string; message: string; path: string;
  fieldErrors: { field: string; message: string }[];
}
export interface PageResponse<T> { content: T[]; page: number; size: number; totalElements: number; totalPages: number; }

export interface StockSnapshot { listingId: number; totalTon: number; reservedTon: number; soldTon: number; availableTon: number; }

export interface ListingSummary {
  id: number; sellerId: number; sellerCompanyName: string; title: string;
  diameterMm: number; steelGrade: string; lengthType: string; materialCondition: string;
  hasMillCertificate: boolean; city: string; district: string;
  unitPriceTry: number; minOrderTon: number; availableTon: number;
  displayStatus: ListingDisplayStatus; coverPhotoUrl: string | null; publishedAt: string | null;
}

export interface ListingDetail extends ListingSummary {
  description: string; avgLengthM: number | null; addressLine: string | null;
  stock: StockSnapshot;
  photos: { id: number; url: string }[];
  documents: { id: number; url: string; docType: string; name: string }[];
  allowedActions: string[];   // 'EDIT' | 'PUBLISH' | 'WITHDRAW' | 'REPUBLISH' | 'DELETE'
}

export interface CurrentUser { id: number; fullName: string; email: string; companyName: string | null; roles: Role[]; }
```

### E.2 Paylaşılan bileşen imzaları (kit placeholder'ları; props değişmez)
```tsx
// features/listing/components/ListingCard.tsx         (Seyyidziya)
export function ListingCard(props: { listing: ListingSummary; onCompareToggle?: (id: number) => void; selected?: boolean }): JSX.Element;

// features/reservation/components/ReservePanel.tsx    (Emircan)
export function ReservePanel(props: { listing: ListingDetail; onReserved?: () => void }): JSX.Element;

// features/commission/components/CommissionPreview.tsx (Furkan)
export function CommissionPreview(props: { amount: number }): JSX.Element;

// features/notification/components/NotificationBell.tsx (Polat)
export function NotificationBell(): JSX.Element;

// shared/components/StatusTimeline.tsx               (Ferruh)
export function StatusTimeline(props: { entityType: 'LISTING' | 'RESERVATION' | 'AGREEMENT'; entityId: number }): JSX.Element;
```

### E.3 Mock modu
- `.env.development`: `VITE_API_URL=http://localhost:8080/api`, `VITE_USE_MOCKS=false`.
- Backend'in henüz hazır değilse kendi `.env.development.local` dosyanda `VITE_USE_MOCKS=true` → `features/<modul>/api.ts` `mocks.ts`'den döner. Mock veriler **Ek D ID'leriyle** yazılır → backend gelince ekran aynı görünür.
- `.env.development.local` git'e girmez (`.gitignore`).

---

### Son hatırlatma (hocadan)
> **Çalışan bir uygulama yetmez.** Problemi anladığınızı göstermeli, tasarım kararlarınızı gerekçelendirmeli, sistemi uçtan uca uygulayıp test etmeli ve teslim edilen **her şeyin** sorumluluğunu almalısınız.
