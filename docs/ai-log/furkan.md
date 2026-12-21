# AI Kullanım Kaydı — Furkan

Bu doküman, SurplusLoop projesinde **Komisyon (`commission/`)**, **Satış Anlaşması & Teslimat (`agreement/`)** modülleri, frontend ekranları, testler ve dokümantasyon geliştirme sürecinde kullanılan yapay zekâ (Gemini) desteğini şeffaf şekilde kayıt altına alır.

---

## AI-furkan-01 — Ödev Yönergesi ve Sorumluluk Analizi
- **Tarih:** 2026-12-20
- **Araç:** Gemini
- **Amaç / Prompt Özeti:** Proje taslağı, kurulum rehberi ve ders yönergesine göre Furkan'ın sorumluluk alanlarının (`commission/`, `agreement/`, `R__seed_40_furkan.sql`, frontend sayfaları, UML ve dokümantasyon), klasör sınırlarının ve PR kurallarının çıkarılması.
- **Alınan Destek:** Gereksinimler, modül sınırları (`com.surplusloop.contracts.*`), stub kaldırma kuralları ve test/dokümantasyon hedefleri özetlendi.
- **Doğrulama:** Repo yapısı ve takım görev dağılımı dokümanıyla birebir karşılaştırıldı.
- **Ekran Görüntüsü:** `screenshots/furkan/2026-12-20-01.png`

---

## AI-furkan-02 — Modüller Arası Entegrasyon Noktaları ve PR Planı
- **Tarih:** 2026-12-20
- **Araç:** Gemini
- **Amaç / Prompt Özeti:** Ekip arkadaşlarının bitirdiği modüllerle (`stock/`, `reservation/`, `notification/`, `audit/`, `listing/`, `dashboard/`) entegrasyon noktalarının incelenmesi ve küçük PR'lara bölünmüş geliştirme planının oluşturulması.
- **Alınan Destek:** `ReservationLifecycleService.markConverted` (`Propagation.MANDATORY`), `StockService.revertSale`, `AuditService.record`, 6 domain event ve `CommissionPreview` props (`{ amount: number }`) kontrat bağımlılıkları belirlendi; çalışma 4 PR aşamasına ayrıldı.
- **Doğrulama:** `develop` dalındaki gerçek `contracts/` arayüzleri ve mevcut servislerle kontrol edildi.
- **Ekran Görüntüsü:** `screenshots/furkan/2026-12-20-02.png`

---

## AI-furkan-03 — Linux Geliştirme Ortamı Kurulumu
- **Tarih:** 2026-12-20
- **Araç:** Gemini
- **Amaç / Prompt Özeti:** Ubuntu 22.04 üzerinde projenin gerektirdiği JDK 21, Node.js 20, Docker Compose ve Maven Wrapper (`./mvnw`) kurulum/sürüm kontrolü.
- **Alınan Destek:** Mevcut sürümleri kontrol etme ve eksik olan Java 21 + Node.js 20 (nvm) kurulum komutları alındı.
- **Doğrulama:** `java -version`, `node -v`, `docker compose ps` ve `./mvnw verify` komutları yerel makinede çalıştırılarak doğrulandı.
- **Ekran Görüntüsü:** `screenshots/furkan/2026-12-20-03.png`

---

## AI-furkan-04 — Backend Geliştirme ve `AgreementRollbackIT` Hata Ayıklama
- **Tarih:** 2026-12-20
- **Araç:** Gemini
- **Amaç / Prompt Özeti:** `commission/` (Strategy deseni: `Percentage`, `Tiered`, `FixedPlusPercentage` + snapshot) ve `agreement/` (`AgreementTransitionPolicy`, `AgreementServiceImpl`, `AgreementController`, `R__seed_40_furkan.sql`) sınıflarının ve testlerinin geliştirilmesi; entegrasyon testinde `AgreementRollbackIT` hatasının analizi.
- **Alınan Destek:** Kod ve test taslaklarının hazırlanmasında destek alındı. `AgreementRollbackIT` koşusunda 85 testten 84'ü geçip 1 test kaldığında, `markConverted` metodunun `@Transactional(MANDATORY)` kuralı nedeniyle Mockito stub kurulumunun transaction dışı çağrıya takıldığı tespit edildi. Test, mock yerine veritabanında `EXPIRED` rezervasyon oluşturup gerçek transaction içinde hata ve rollback doğrulayacak şekilde düzeltildi.
- **Doğrulama:** Testcontainers (PostgreSQL 16) üzerinde `./mvnw verify` çalıştırıldı; tüm birim ve entegrasyon testleri (85/85) yeşil geçti.
- **Ekran Görüntüsü:** `screenshots/furkan/2026-12-20-04.png`

---

## AI-furkan-05 — Frontend Ekranları, Dokümantasyon ve GitHub PR Süreci
- **Tarih:** 2026-12-20
- **Araç:** Gemini
- **Amaç / Prompt Özeti:** `CommissionPreview`, `AdminCommissionPage`, `AgreementProposePage`, `AgreementDetailPage`, `MyTransactionsPage` bileşenleri ile UML/dokümantasyon dosyalarının hazırlanması ve GitHub üzerinde `develop` dalına PR açıp reviewer (`Polat`) ekleme adımları.
- **Alınan Destek:** React/TypeScript/MUI bileşenleri, PlantUML diyagramları ve GitHub PR açma/reviewer ekleme yönergelerinde destek alındı.
- **Doğrulama:** `npm run lint && npm run build` yerel olarak doğrulandı, canlı arayüzde (`/admin/commission`, `/my/transactions`, `/agreements/3001`) akışlar test edildi ve GitHub Actions CI (`backend` + `frontend`) kontrolleri yeşil geçti.
- **Ekran Görüntüsü:** `screenshots/furkan/2026-12-20-05.png`

---

## Genel Doğrulama Özeti
- **Backend & Entegrasyon Testleri:** `./mvnw verify` (85/85 test başarılı, GitHub CI yeşil)
- **Frontend Build & Lint:** `npm run lint && npm run build` (hatasız, GitHub CI yeşil)
- **Mimari İnceleme:** `commission/` Strategy deseni, `AgreementTransitionPolicy` durum geçiş kuralları ve `confirm()` tek transaction/rollback akışı gözden geçirilerek ofis demosu için doğrulandı.
