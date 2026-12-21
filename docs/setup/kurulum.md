# SurplusLoop — Ekip Kurulum Rehberi

> Kurulum toplantısı (issue #2) için hazırlandı. Hedef: herkes **≤ 15 dk**'da projeyi kendi bilgisayarında açıp
> demo kullanıcılarla gezebilsin ve testleri çalıştırabilsin.
> Repo: https://github.com/ferruhyuksel/surplusloop · Pano: https://github.com/users/ferruhyuksel/projects/1

---

## 0. Toplantı öncesi (herkes evde yapsın)

GitHub davetini kabul edin (e-posta veya https://github.com/ferruhyuksel/surplusloop/invitations), sonra aşağıdaki
araçları kurun.

| Araç | Sürüm | Windows (PowerShell, yönetici) | macOS (Homebrew) | Ubuntu |
|---|---|---|---|---|
| JDK | **21** (Temurin) | `winget install EclipseAdoptium.Temurin.21.JDK` | `brew install --cask temurin@21` | `sudo apt install openjdk-21-jdk` |
| Node.js | **20 LTS** | `winget install OpenJS.NodeJS.LTS` *(20 veya 22 olur)* | `brew install node@20` | [nodesource](https://github.com/nodesource/distributions) veya `nvm install 20` |
| Docker | Docker Desktop / Engine + Compose v2 | `winget install Docker.DockerDesktop` | `brew install --cask docker` | `sudo apt install docker.io docker-compose-v2` |
| Git | güncel | `winget install Git.Git` | `brew install git` | `sudo apt install git` |
| IDE | IntelliJ IDEA (Community yeter) veya VS Code + PlantUML eklentisi | | | |

Maven kurmanıza **gerek yok**; repodaki `mvnw` (Maven wrapper) kendisi indirir.

**Kontrol (yeni bir terminal açın):**
```bash
java -version      # 21.x görünmeli
node -v            # v20.x (veya v22.x)
npm -v
docker version     # Server kısmı da görünmeli → Docker Desktop açık olmalı
docker compose version
git --version
```

> ⚠️ `java -version` 21 değilse: Windows'ta *Sistem → Ortam değişkenleri*nden `JAVA_HOME`'u JDK 21 klasörüne ayarlayın
> ve `Path`'te JDK 21'in `bin`'i en üstte olsun. IntelliJ'de: *File → Project Structure → SDK = 21*.

Git kimliğinizi **kendi hesabınızla** ayarlayın (katkılar buradan sayılır, Bölüm 11.4):
```bash
git config --global user.name  "Ad Soyad"
git config --global user.email "github-hesabinizdaki@eposta.com"
```

---

## 1. Projeyi indir

```bash
git clone https://github.com/ferruhyuksel/surplusloop.git
cd surplusloop
git checkout develop        # varsayılan dal zaten develop
```

---

## 2. Veritabanı ve MailHog (Docker)

Docker Desktop **açık** olmalı.
```bash
docker compose up -d
docker compose ps           # surplusloop-postgres (healthy) ve surplusloop-mailhog "running" olmalı
```
> Eski kurulumlarda komut `docker-compose up -d` (tireli) olabilir.

| Servis | Adres |
|---|---|
| PostgreSQL | `localhost:5432`, veritabanı `surplusloop`, kullanıcı/şifre `surplus` / `surplus` |
| MailHog (sahte e-posta kutusu) | http://localhost:8025 |

---

## 3. Backend (Spring Boot, `dev` profili)

```bash
cd backend
# macOS / Linux / Git Bash:
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
# Windows PowerShell / CMD:
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```
İlk çalıştırma bağımlılıkları indirdiği için 2–5 dk sürebilir. `Started SurplusLoopApplication` yazısını bekleyin.

`dev` profili şunları yapar:
- Tüm tabloları oluşturur (Flyway) ve **demo verisini** yükler (Ek D).
- `X-Dev-User-Id` header'ıyla girişi açar (login'i beklemeden çalışabilmeniz için).

**Kontrol:** http://localhost:8080/swagger-ui.html açılmalı.

---

## 4. Frontend (React + Vite)

Yeni bir terminalde:
```bash
cd frontend
npm ci
npm run dev
```
**Kontrol:** http://localhost:5173 açılmalı.

---

## 5. Çalışıyor mu? (toplantıda herkes bunu gösterecek)

1. http://localhost:5173 → sağ üstte **Dev kullanıcı** menüsünden kullanıcı değiştirin; menüler role göre değişmeli.
2. Gerçek giriş: **Çıkış** → **Giriş** → `satici1@surplusloop.test` / `Demo1234`.
3. `admin@surplusloop.test` ile girip **Kullanıcılar** sayfasını açın.
4. Kendi sayfanıza gidin: şimdilik "Bu sayfa henüz yapılmadı — sahibi: **siz**" yazmalı.
5. Swagger'da **Authorize** → `devUserId` = `4`, `devRoles` = `BUYER` → `GET /api/users/me` → 200.

### Demo hesapları (şifre hepsinde `Demo1234`)
| ID | E-posta | Rol |
|---|---|---|
| 1 | admin@surplusloop.test | ADMIN |
| 2 | satici1@surplusloop.test | SELLER |
| 3 | satici2@surplusloop.test | SELLER |
| 4 | alici1@surplusloop.test | BUYER |
| 5 | alici2@surplusloop.test | BUYER |
| 6 | karma@surplusloop.test | BUYER + SELLER |

İlan, stok, rezervasyon, anlaşma ve bildirim demo verileri (ID 1001…, 2001…, 3001…, 4001…) sahipleri kendi
`R__seed_*` dosyalarını yazınca görünecek (Ek D).

---

## 6. Testleri çalıştır

```bash
cd backend
./mvnw verify            # Windows: .\mvnw.cmd verify
```
- Integration testleri Docker kullanır (Testcontainers kendi PostgreSQL'ini açar; `docker compose`'daki DB'ye dokunmaz).
- Sonuç `BUILD SUCCESS` olmalı. Kapsam raporu: `backend/target/site/jacoco/index.html`.

Frontend kontrolü (PR açmadan önce her zaman):
```bash
cd frontend
npm run lint
npm run build
```

---

## 7. Çalışmaya başlarken (herkes)

### Kendi klasörünüz
| Kişi | Backend paketi | Frontend | Migration klasörü (versiyon) | Test fixture ID'leri |
|---|---|---|---|---|
| Seyyidziya | `listing/` | `features/listing/` | `db/migration/seyyidziya/` (`V2_xx`) | 200–299 |
| Polat | `search/`, `notification/` | `features/search/`, `features/notification/` | `polat/` (`V3_xx`) | 300–399 |
| Emircan | `stock/`, `reservation/` | `features/reservation/` | `emircan/` (`V4_xx`) | 400–499 |
| Furkan | `agreement/`, `commission/` | `features/agreement/`, `features/commission/` | `furkan/` (`V5_xx`) | 500–599 |
| Yusuf | `dashboard/` | `features/dashboard/`, `features/home/` | `yusuf/` (`V6_xx`), view'ler `db/views/R__yusuf_*.sql` | 600–699 |

**Altın kural:** Başka modülden sadece `contracts/` (backend) ve Ek E bileşenlerini (frontend) import edin.
`pom.xml`, `package.json`, `application*.yml`, `SecurityConfig`, `common/*`, `shared/*` gibi **paylaşılan dosyalar**
için `shared-file` etiketli Issue açın; Ferruh 24 saat içinde ekler.

### Stub'ınız
Kendi paketinizde bir `...Stub` sınıfı var (ör. `listing/application/ListingQueryServiceStub.java`). Gerçek `...Impl`
sınıfınızı eklediğiniz **aynı PR'da stub'ı silin**. İkisi birden kalırsa uygulama açılmaz; bu bilerek böyle yapıldı.

### Git akışı
```bash
git checkout develop && git pull
git checkout -b feature/<isim>/<konu>          # ör. feature/emircan/stock-lock
# ... küçük commit'ler:  feat(stock): ListingStock entity ve kilitli repository
git fetch origin && git rebase origin/develop
cd backend && ./mvnw verify && cd ../frontend && npm run lint && npm run build
git push -u origin feature/<isim>/<konu>
```
GitHub'da **develop'a** PR açın, şablonu doldurun, reviewer'ınızı ekleyin:

| PR sahibi | Reviewer |
|---|---|
| Ferruh | Yusuf |
| Yusuf | Ferruh |
| Polat | Furkan |
| Furkan | Polat |
| Emircan | Seyyidziya |
| Seyyidziya | Emircan |

CI yeşil olunca birleşir; onay gerekmez, **PR'ı açan kişi kendisi birleştirir.** PR'lar küçük olsun (< 400 satır).

### Integration testi yazmak
```java
@Sql("/sql/<isim>/benim-fixture.sql")           // backend/src/test/resources/sql/<isim>/
class BenimControllerIT extends AbstractIntegrationTest {
    @Test void ornek() throws Exception {
        mvc.perform(get("/api/...").with(asUser(402, "BUYER")))
           .andExpect(status().isOk());
    }
}
```
Fixture'larda kendi ID aralığınızı kullanın (yukarıdaki tablo). Her testten sonra tablolar otomatik temizlenir.

### Backend'iniz hazır değilken frontend
`frontend/.env.development.local` dosyası oluşturun (git'e girmez):
```
VITE_USE_MOCKS=true
```
`features/<modül>/api.ts` verileri `mocks.ts`'den döndürür. Örnek: `features/auth/api.ts`.

### AI kullanırsanız
Aynı gün `docs/ai-log/<isim>.md`'ye yazın (şablon: `docs/PLAN.md` Bölüm 18.2, örnek: `docs/ai-log/ferruh.md`).
Kodda: `// AI-assisted: docs/ai-log/<isim>.md#AI-<isim>-NN`. Kodun her satırını açıklayabilmelisiniz.

---

## 8. Sık karşılaşılan sorunlar

| Belirti | Çözüm |
|---|---|
| `Port 5432 is already in use` | Bilgisayarda kurulu başka bir PostgreSQL var: durdurun (Windows: *Hizmetler → postgresql → Durdur*) |
| `Port 8080` veya `5173` dolu | Açık kalan eski backend/frontend'i kapatın |
| `Could not find a valid Docker environment` (testlerde) | Docker Desktop açık değil; açıp tekrar deneyin |
| `release version 21 not supported` / `invalid target release` | Maven JDK 21'i görmüyor → `JAVA_HOME` (bkz. §0) |
| `./mvnw: Permission denied` | `chmod +x mvnw` |
| Git Bash'te `/bin/sh^M: bad interpreter` | Windows satır sonu sorunu → PowerShell'de `.\mvnw.cmd` kullanın |
| Linux'ta `permission denied ... docker.sock` | `sudo usermod -aG docker $USER`, çıkış yapıp tekrar girin |
| Flyway `checksum mismatch` / DB bozuldu | `docker compose down -v && docker compose up -d` (lokal veriyi siler) |
| Uygulama açılmıyor: `expected single matching bean but found 2` | Hem `...Stub` hem `...Impl` var → stub'ı silin |
| Frontend'de her istek 401 | Dev kullanıcı seçili değil veya backend `dev` profiliyle çalışmıyor |
| Frontend `CORS` hatası | Frontend'i 5173 dışında bir portta açmayın |
| `npm ci` hata veriyor | Node sürümünü kontrol edin (20/22); `frontend/node_modules`'u silip tekrar deneyin |

---

## 9. Kurulum toplantısı kontrol listesi

| Kişi | Davet kabul | `java -version` 21 | `docker compose up` | Backend + Swagger | Frontend + Dev kullanıcı | `./mvnw verify` yeşil | Git kimliği ayarlı |
|---|---|---|---|---|---|---|---|
| Yusuf | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| Polat | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| Emircan | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| Furkan | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |
| Seyyidziya | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ | ☐ |

**Toplantı sonunda herkes:** kendi görevlerini Bölüm 12'deki bölümünden Issue olarak açıp panoya (To Do) eklesin ve
ilk dalını açsın.

Ayrıntılar: repodaki `README.md`, `docs/PLAN.md`, `docs/design/architecture.md`.
