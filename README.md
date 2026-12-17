# SurplusLoop — İnşaat Fazlası Malzeme Pazaryeri

Satıcının **yapılandırılmış ilan** açtığı (nervürlü inşaat demiri), alıcının arayıp **belirli bir miktarı rezerve ettiği**,
tarafların **satış anlaşmasını** kaydettiği ve işlemin **belgelenmiş teslimat → tamamlanma** ile kapandığı pazaryeri.

> README **v0** (1. Gün Kiti) — kurulum odaklı. Final sürüm Sprint 4'te (Bölüm 19.4). Proje planı: [`docs/PLAN.md`](docs/PLAN.md).

## Gereksinimler
| Araç | Sürüm |
|---|---|
| JDK | 21 (Temurin) |
| Node.js | 20 LTS |
| Docker | Docker Desktop / Docker Engine + Compose v2 |
| Git, IntelliJ IDEA (veya VS Code), PlantUML eklentisi | — |

Maven kurmanıza gerek yok: `backend/mvnw` (Maven wrapper) kullanılır.

## Kurulum (≈ 10 dk)
```bash
git clone <repo-url> surplusloop && cd surplusloop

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

Lokal DB bozulursa: `docker compose down -v && docker compose up -d`.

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
PR'da stub'ı **silin** (iki bean olursa uygulama açılmaz — bilinçli uyarı).

## Git akışı
`main` ve `develop` korumalıdır. Branch: `feature/<isim>/<konu>`. Commit: `<tip>(<modül>): <açıklama>`.
PR → `develop`, şablonu doldurun, 1 onay + CI yeşil. Ayrıntılar Bölüm 11.

## Ekip
| Kişi | Modül |
|---|---|
| Ferruh | Altyapı, 1. Gün Kiti, Auth/User, Audit, File, takım lideri |
| Yusuf | Gereksinimler, Dashboard, Ana sayfa, E2E & güvenlik testleri |
| Polat | Arama, kayıtlı arama & eşleşme, bildirimler |
| Emircan | Stok, rezervasyon, eşzamanlılık |
| Furkan | Satış anlaşması, teslimat, komisyon |
| Seyyidziya | İlan modülü |
