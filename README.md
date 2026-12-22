# SurplusLoop — İnşaat Fazlası Malzeme Pazaryeri

Satıcının **yapılandırılmış ilan** açtığı (nervürlü inşaat demiri), alıcının arayıp **belirli bir miktarı rezerve ettiği**,
tarafların **satış anlaşmasını** kaydettiği ve işlemin **belgelenmiş teslimat → tamamlanma** ile kapandığı pazaryeri.

> README **v1**. Final sürüm (ekran görüntüleri, tam kullanım kılavuzu) Sprint 4'te (Bölüm 19.4).
> Proje planı: [`docs/PLAN.md`](docs/PLAN.md) · Ayrıntılı ekip kurulum rehberi: [`docs/setup/kurulum.md`](docs/setup/kurulum.md)

## İçindekiler
[Ekran görüntüleri](#ekran-görüntüleri) · [Gereksinimler](#gereksinimler) · [Kurulum](#kurulum--10-dk) ·
[Yapılandırma](#yapılandırma) · [Demo hesapları](#demo-hesapları-ek-d--şifre-demo1234) ·
[Kullanım kılavuzu](#kullanım-kılavuzu) · [API ve Swagger](#api-ve-swagger) · [Testler](#testler) ·
[Proje yapısı](#proje-yapısı-ve-sahiplik) · [Ekip](#ekip) · [Dokümanlar](#dokümanlar)

## Ekran görüntüleri
Aşağıdakiler `VITE_USE_MOCKS=true` (örnek veri) modunda alınmıştır; gerçek veriyle aynı arayüzü gösterir.

| Ana sayfa | Satıcı panosu | Admin panosu |
|---|---|---|
| ![Ana sayfa](docs/screenshots/ana-sayfa.jpg) | ![Satıcı panosu](docs/screenshots/satici-panosu.jpg) | ![Admin panosu](docs/screenshots/admin-panosu.jpg) |

> Arama, ilan detayı + rezervasyon paneli, anlaşma zaman çizelgesi ve kullanıcı yönetimi görüntüleri modül sahipleri
> tarafından `docs/screenshots/` altına eklenecek.

## Gereksinimler
| Araç | Sürüm |
|---|---|
| JDK | 21 (Temurin) |
| Node.js | 20 LTS |
| Docker | Docker Desktop / Docker Engine + Compose v2 |
| Git, IntelliJ IDEA (veya VS Code), PlantUML eklentisi | — |

Maven kurmanıza gerek yok: `backend/mvnw` (Maven wrapper) kullanılır.

> **JDK uyarısı:** Makinenizde varsayılan JDK 21'den yeniyse (örn. 25) Lombok derlemesi `TypeTag :: UNKNOWN` hatasıyla çöker.
> Backend'i başlatmadan önce JDK 21'i seçin. macOS: `export JAVA_HOME=$(/usr/libexec/java_home -v 21)` ·
> Windows (PowerShell): `$env:JAVA_HOME="C:\Program Files\Eclipse Adoptium\jdk-21..."`.

## Kurulum (≈ 10 dk)
```bash
git clone https://github.com/ferruhyuksel/surplusloop.git && cd surplusloop

# 1) Veritabanı + MailHog
docker compose up -d          # eski kurulumlarda: docker-compose up -d

# 2) Backend (dev profili: demo verisi + X-Dev-User-Id girişi)
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev

# 3) Frontend (yeni terminal)
cd frontend
npm ci
npm run dev
```

| Servis | Adres |
|---|---|
| Frontend | http://localhost:5173 |
| Backend API | http://localhost:8080/api |
| Swagger | http://localhost:8080/swagger-ui.html |
| MailHog | http://localhost:8025 |
| PostgreSQL | `localhost:5432`, db `surplusloop`, kullanıcı/şifre `surplus`/`surplus` |

> **Temiz kurulum testi (2026-12-17):** sıfırdan klon + boş Maven önbelleğiyle backend derleme + `npm ci` + frontend
> derleme **≈ 2,5 dk** (araç kurulumu ve ilk Docker imaj indirmesi hariç). Test sayısı o günden beri arttı:
> **2026-12-21'de `./mvnw verify` → 327 test, 0 hata, 0 atlanan, JaCoCo komut kapsamı %89** (Testcontainers nedeniyle
> birkaç dakika sürer; Docker açık olmalı).

Lokal DB bozulursa: `docker compose down -v && docker compose up -d`.
Windows'ta `./mvnw` yerine `.\mvnw.cmd`. Sık karşılaşılan sorunlar: [`docs/setup/kurulum.md` §8](docs/setup/kurulum.md#8-sık-karşılaşılan-sorunlar).

## Yapılandırma
Varsayılanlar `backend/src/main/resources/application.yml`'dadır; Spring kuralıyla ortam değişkeni olarak ezilebilir
(örn. `SURPLUSLOOP_STORAGE_PATH=/data/uploads`).

| Ayar | Ortam değişkeni | Varsayılan | Açıklama |
|---|---|---|---|
| `surplusloop.jwt.secret` | `JWT_SECRET` | geliştirme anahtarı | **Prod'da zorunlu**, en az 32 byte |
| `surplusloop.jwt.expiration-hours` | `SURPLUSLOOP_JWT_EXPIRATIONHOURS` | `8` | Token ömrü |
| `surplusloop.cors.allowed-origins` | `SURPLUSLOOP_CORS_ALLOWED_ORIGINS` | `http://localhost:5173` | Frontend adresi |
| `surplusloop.storage.path` | `SURPLUSLOOP_STORAGE_PATH` | `./uploads` | Yüklenen dosyaların klasörü |
| `surplusloop.reservation.pending-ttl-hours` | — | `24` | Bekleyen rezervasyonun süresi |
| `surplusloop.reservation.accepted-ttl-hours` | — | `72` | Kabul edilmiş rezervasyonun süresi |
| `surplusloop.notification.email-enabled` | — | `false` | E-posta bildirimleri (MailHog'a gider) |
| `spring.datasource.*` | `SPRING_DATASOURCE_URL`, `…_USERNAME`, `…_PASSWORD` | `localhost:5432/surplusloop` | Veritabanı |
| Frontend `VITE_API_URL` | `frontend/.env.development` | `http://localhost:8080/api` | Backend adresi |
| Frontend `VITE_USE_MOCKS` | `frontend/.env.development.local` | `false` | Backend'siz mock modu |

Profiller: `dev` (demo verisi + dev header girişi), `test` (Testcontainers), varsayılan/prod (ikisi de yok).

## Geliştirici girişi (dev/test profili)
JWT login gelmeden herkes çalışabilsin diye `dev` ve `test` profillerinde header ile giriş yapılır (Ek C.3):
```bash
curl -H "X-Dev-User-Id: 4" -H "X-Dev-Roles: BUYER" http://localhost:8080/api/...
```
Frontend'de navbar'daki **Dev kullanıcı** menüsünden demo kullanıcılar arasında geçiş yapılır.
Bu filtre **prod profilinde yoktur**.

### Demo hesapları (Ek D — şifre `Demo1234`)
| ID | E-posta | Rol |
|---|---|---|
| 1 | admin@surplusloop.test | ADMIN |
| 2 | satici1@surplusloop.test | SELLER |
| 3 | satici2@surplusloop.test | SELLER |
| 4 | alici1@surplusloop.test | BUYER |
| 5 | alici2@surplusloop.test | BUYER |
| 6 | karma@surplusloop.test | BUYER, SELLER |

## Kullanım kılavuzu
> Akışlar modüller tamamlandıkça doldurulacak. Uçtan uca demo akışı: PLAN Bölüm 20.

**Herkes**
- **Kayıt:** *Kayıt ol* → ad, e-posta, şifre (en az 8 karakter, harf + rakam), rol (Alıcı ve/veya Satıcı) ve şirket
  bilgileri (vergi no 10 hane). Kayıttan sonra giriş yapılmış olur.
- **Giriş:** e-posta + şifre. 5 hatalı denemede hesap 5 dakika kilitlenir.
- **Profil** (sağ üst menü → *Profil*): ad, şirket adı/şehir/telefon ve şifre değiştirilebilir; e-posta ve vergi no değişmez.

**Satıcı** — ilan oluşturma, fotoğraf/belge ekleme, yayınlama; gelen rezervasyonları kabul/ret; anlaşma ve teslimat. *(TODO: Seyyidziya, Emircan, Furkan)*

**Alıcı** — arama ve filtreler, arama kaydetme ve bildirimler, miktar rezerve etme, anlaşmayı onaylama ve tamamlama. *(TODO: Polat, Emircan, Furkan)*

**Admin**
- **Kullanıcılar** (*/admin/users*): e-posta, ad veya şirkete göre arama; *Askıya al* / *Etkinleştir*. Askıya alınan
  kullanıcı giriş yapamaz, açık oturumu da hemen kapanır. Admin kendini askıya alamaz.
- **Admin panosu** (*/admin/dashboard*): kullanıcı, ilan ve işlem sayıları; aylık işlem hacmi çizgi grafiği, durum ve şehir
  dağılımı, çap bazında talep. **CSV indir** düğmesi seçilen tarih aralığındaki işlemleri `;` ayraçlı, UTF-8 (Excel uyumlu)
  dosya olarak indirir (`GET /api/admin/reports/transactions.csv?from=YYYY-MM-DD&to=YYYY-MM-DD`, yalnızca ADMIN).
- Komisyon ayarları. *(TODO: Furkan)*

**Panolar:** Satıcı ve alıcı kendi panolarını */dashboard* sayfasında görür (iki rolü olan kullanıcıda sekmeli).
Satıcı panosu aktif ilan, toplam/rezerve/satılan ton, bekleyen rezervasyon, tamamlanan işlem, ciro ve ödenen komisyonu
gösterir; alıcı panosu aktif rezervasyon ve anlaşmalarını gösterir. Veriler yalnızca okunur, `db/views/R__yusuf_*.sql`
VIEW'lerinden gelir.

Her ilan, rezervasyon ve anlaşma sayfasındaki **Durum geçmişi** kutusu, kimin neyi ne zaman değiştirdiğini gösterir
(sadece taraflar ve admin görür, kayıtlar silinemez).

## API ve Swagger
- Swagger UI: http://localhost:8080/swagger-ui.html · OpenAPI JSON: http://localhost:8080/v3/api-docs
- Swagger'da **Authorize**: `bearerAuth` alanına `/api/auth/login`'den gelen token; ya da dev profilinde
  `devUserId` + `devRoles`.
- Tüm hatalar aynı formatta döner: `{timestamp, status, code, message, path, fieldErrors[]}` (ayrıntı:
  [`docs/design/architecture.md` §4](docs/design/architecture.md#4-hata-yönetimi)).

## Kimlik doğrulama (JWT)
```bash
curl -X POST http://localhost:8080/api/auth/login -H 'Content-Type: application/json' \
     -d '{"email":"alici1@surplusloop.test","password":"Demo1234"}'
# → {"token":"eyJ...","expiresInSeconds":28800,"user":{...}}
curl -H "Authorization: Bearer eyJ..." http://localhost:8080/api/users/me
```
- Token 8 saat geçerli. Prod'da `JWT_SECRET` ortam değişkeni (en az 32 byte) **mutlaka** verilmeli.
- 5 hatalı girişte 5 dk kilit (429). Askıya alınan kullanıcının token'ı anında geçersiz olur.
- Dosya yükleme: `POST /api/files` (multipart `file`, maks. 5 MB, JPEG/PNG/PDF). İndirme: `GET /api/files/{id}`.
  Frontend'de: `shared/api/files.ts` → `uploadFile(file)`, `fileUrl(id)`, `downloadFile(id)`.
- Durum geçmişi: `GET /api/audit/{LISTING|RESERVATION|AGREEMENT}/{id}` (taraflar ve ADMIN); frontend'de `<StatusTimeline>`.

Mimari ve güvenlik ayrıntıları: [`docs/design/architecture.md`](docs/design/architecture.md).

## Testler
```bash
cd backend
./mvnw test                                   # unit (*Test)
./mvnw verify                                 # unit + integration (*IT, Testcontainers) + JaCoCo
./mvnw -Dtest=ReservationConcurrencyIT test   # tek test
```
Integration testleri Docker gerektirir (Testcontainers PostgreSQL 16). JaCoCo raporu: `backend/target/site/jacoco/index.html`.

Integration testi yazarken `AbstractIntegrationTest`'i genişletin, kendi fixture'ınızı `@Sql("/sql/<isim>/...")` ile yükleyin
ve `asUser(4, "BUYER")` ile kimlik verin. Fixture ID aralıkları Bölüm 15.3'te.

Frontend: `cd frontend && npm run lint && npm run build`.

## Mock modu (frontend)
Backend'iniz hazır değilse `frontend/.env.development.local` dosyasına `VITE_USE_MOCKS=true` yazın;
`features/<modül>/api.ts` verileri `mocks.ts`'den döner (Ek E.3). Bu dosya git'e girmez.

## Proje yapısı ve sahiplik
```
backend/src/main/java/com/surplusloop/
  config/ common/ auth/ user/ audit/ file/   Ferruh
  contracts/                                 Ek B — her paketin sahibi Bölüm 9.1'de
  listing/                                   Seyyidziya
  search/ notification/                      Polat
  stock/ reservation/                        Emircan
  agreement/ commission/                     Furkan
  dashboard/                                 Yusuf
backend/src/main/resources/db/
  migration/<isim>/   V<n>_NN__*.sql (Bölüm 6.4)    views/   R__<isim>_*.sql    dev-seed/   R__seed_<sıra>_<isim>.sql
frontend/src/
  app/ shared/        Ferruh
  features/<modül>/   modül sahibi (api.ts, mocks.ts, types.ts, routes.tsx, pages/, components/)
```
**Altın kural:** Bir dosya hangi klasördeyse onu sadece o klasörün sahibi değiştirir. Başka modülden yalnızca
`contracts/` (backend) ve Ek E bileşenleri (frontend) import edilir. Paylaşılan dosya değişikliği için `shared-file` etiketiyle Issue açın.

### Stub'lar
Her kontrat arayüzünün sahibinin paketinde bir `...Stub` implementasyonu var (Ek C). Gerçek `...Impl` sınıfınızı eklediğiniz
PR'da stub'ı **silin** (iki bean olursa uygulama açılmaz — bilinçli uyarı). Kalan stub'ları görmek için:
`scripts/check-stubs.sh` (Sprint 2 sonunda boş çıkmalı).

## Git akışı
`main` ve `develop` korumalıdır. Branch: `feature/<isim>/<konu>`. Commit: `<tip>(<modül>): <açıklama>`.
PR → `develop`, şablonu doldurun, CI yeşil olunca PR sahibi kendisi merge eder (onay gerekmez). Ayrıntılar Bölüm 11.

## Ekip
| Kişi | GitHub | Modül |
|---|---|---|
| Ferruh | [@ferruhyuksel](https://github.com/ferruhyuksel) | Altyapı, 1. Gün Kiti, Auth/User, Audit, File, takım lideri |
| Yusuf | [@yusufyazar17](https://github.com/yusufyazar17) | Gereksinimler, Dashboard, Ana sayfa, E2E & güvenlik testleri |
| Polat | [@polatustun](https://github.com/polatustun) | Arama, kayıtlı arama & eşleşme, bildirimler |
| Emircan | [@CannGk](https://github.com/CannGk) | Stok, rezervasyon, eşzamanlılık |
| Furkan | [@furkanesm](https://github.com/furkanesm) | Satış anlaşması, teslimat, komisyon |
| Seyyidziya | [@ziya702](https://github.com/ziya702) | İlan modülü |

Görev panosu: https://github.com/users/ferruhyuksel/projects/1

## Dokümanlar
| Doküman | Yol |
|---|---|
| Proje planı ve görev dağılımı | [`docs/PLAN.md`](docs/PLAN.md) |
| Kurulum rehberi (ekip) | [`docs/setup/kurulum.md`](docs/setup/kurulum.md) |
| Mimari | [`docs/design/architecture.md`](docs/design/architecture.md) |
| Tasarım dokümanı | [`docs/design/design-document.md`](docs/design/design-document.md) |
| Gereksinimler (SRS + modüller) | [`docs/requirements/`](docs/requirements/) |
| UML (PlantUML) | [`docs/uml/`](docs/uml/) |
| Test raporları | [`docs/test-report/`](docs/test-report/) |
| AI kullanım kayıtları | [`docs/ai-log/`](docs/ai-log/) |
