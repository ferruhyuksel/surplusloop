# AI Kullanım Kaydı — Yusuf

> Kural: PLAN Bölüm 18. Ekran görüntüleri `screenshots/yusuf/` altında; yalnız AI-yusuf-06 için alındı (01–05 için alınamadı).

## AI-yusuf-01
- **Tarih:** 2026-12-21
- **Araç / Model:** Claude Code (Claude desktop, Code sekmesi) — Claude Sonnet 5.5
- **Amaç:** Dashboard modülü: `v_dash_*` VIEW'leri, `DashboardQueryRepository`, `DashboardServiceImpl`, `DashboardController`, Template Method ile `ReportExporter`/`CsvTransactionExporter`.
- **Prompt:** "kanka ben bu ödevde ne yapıcam benim yerime halletmen lazım" (+ `SurplusLoop_Gorev_Dagilimi.md` ekte), ardından "Dashboard kodu".
- **Yanıt özeti:** Repo incelendi; sözleşmelere ve klasör sahipliğine uygun şekilde yalnızca `dashboard/` ve `db/views/` altında kod yazıldı; Testcontainers ile 20 test koşturuldu.
- **Kullanım:** Tüm dashboard backend kodu ve testleri AI tarafından yazıldı; Yusuf inceleyip commit edecek.
- **Doğrulama:** `./mvnw test -Dtest='Dashboard*,CsvTransaction*'` → 20/20 yeşil. KPI değerleri fixture'dan elle hesaplanıp testlere yazıldı.
- **Sorun/sınırlama:** (1) Varsayılan JDK 25 ile Lombok derlenmedi → JDK 21 kullanıldı. (2) Çevrimdışı Maven yeterli değildi, eklentiler indirildi. (3) Frontend yalnızca `tsc`/eslint ile doğrulandı, tarayıcıda gezilmedi.
- **Ekran görüntüsü:** *(alınamadı: konuşma ekran görüntüsü o gün kaydedilmedi; kayıt metni konuşma geçmişinden yazıldı. Ekran görüntülü kayıt: AI-yusuf-06)*
- **Kod konumu:** `backend/src/main/java/com/surplusloop/dashboard/`, `backend/src/main/resources/db/views/R__yusuf_dashboard_views.sql`

## AI-yusuf-02
- **Tarih:** 2026-12-21
- **Araç / Model:** Claude Code — Claude Sonnet 5.5
- **Amaç:** Frontend: `HomePage`, `DashboardPage`, `AdminDashboardPage` (Recharts), `api.ts`/`mocks.ts`/`types.ts`.
- **Prompt:** "Dashboard kodu" (aynı oturum).
- **Yanıt özeti:** MUI + TanStack Query + Recharts ile sayfalar; mock modu `VITE_USE_MOCKS`.
- **Kullanım:** Tüm dosyalar AI üretimi.
- **Doğrulama:** `npx tsc -b` ve `npx eslint --max-warnings 0` temiz. Görsel kontrol **yapılmadı**.
- **Sorun/sınırlama:** Ana sayfa arama kutusu `/search?q=`'ya gider; Polat'ın sayfası `q`'yu okuyor mu doğrulanmadı.
- **Ekran görüntüsü:** *(alınamadı: konuşma ekran görüntüsü o gün kaydedilmedi; kayıt metni konuşma geçmişinden yazıldı. Ekran görüntülü kayıt: AI-yusuf-06)*
- **Kod konumu:** `frontend/src/features/dashboard/`, `frontend/src/features/home/`

## AI-yusuf-03
- **Tarih:** 2026-12-21
- **Araç / Model:** Claude Code — Claude Sonnet 5.5
- **Amaç:** E2E ve güvenlik testleri (`FullMarketplaceFlowIT`, `ErrorScenariosIT`, `SecurityValidationIT`).
- **Prompt:** "kanka geri kalan her şeyi hallet şuan çok yorgunum beni sadece basit işler için meşgul et"
- **Yanıt özeti:** Mevcut modüllerle koşabilen 13 test yazıldı, Furkan/Polat bağımlı 2 test `@Disabled`.
- **Kullanım:** Tüm test kodu AI üretimi.
- **Doğrulama:** 15 testten 13 çalıştı ve geçti. İlk koşuda 6 test yanlış varsayımla düştü (yayın için fotoğraf zorunlu); ikinci koşuda `@Valid`'in `@PreAuthorize`'dan önce çalıştığı bulundu (test raporu bulgu #1).
- **Sorun/sınırlama:** AI başta yayın ön şartını (foto) atlamıştı — gerçek yanıtlar okunarak düzeltildi.
- **Ekran görüntüsü:** *(alınamadı: konuşma ekran görüntüsü o gün kaydedilmedi; kayıt metni konuşma geçmişinden yazıldı. Ekran görüntülü kayıt: AI-yusuf-06)*
- **Kod konumu:** `backend/src/test/java/com/surplusloop/e2e/`

## AI-yusuf-04
- **Tarih:** 2026-12-21
- **Araç / Model:** Claude Code — Claude Sonnet 5.5
- **Amaç:** Dokümanlar: SRS v1, use-case ve sıra diyagramı, modül dokümanı, paydaş/ziyaret şablonları, test raporu, birleşik AI log, sunum taslağı.
- **Prompt:** "kanka geri kalan her şeyi hallet…"
- **Yanıt özeti:** Dokümanlar PLAN şablonlarına göre yazıldı. **Paydaş bulgusu uydurulmadı**; tablolar boş bırakıldı.
- **Kullanım:** Tüm metinler AI taslağı; Yusuf okuyup kendi cümleleriyle düzeltmeli.
- **Doğrulama:** FR listesi PLAN 16.1 ile, test ID'leri gerçek test sınıflarıyla karşılaştırıldı.
- **Sorun/sınırlama:** Polat ve Furkan modülleri henüz olmadığı için izlenebilirlik satırları "hazırlanıyor".
- **Ekran görüntüsü:** *(alınamadı: konuşma ekran görüntüsü o gün kaydedilmedi; kayıt metni konuşma geçmişinden yazıldı. Ekran görüntülü kayıt: AI-yusuf-06)*
- **Kod konumu:** `docs/requirements/`, `docs/uml/yusuf-*`, `docs/test-report*`, `docs/ai-log/`, `docs/presentation/`

## AI-yusuf-05
- **Tarih:** 2026-12-21
- **Araç / Model:** Claude Code — Claude Sonnet 5.5
- **Amaç:** Furkan ve Polat modülleri `develop`'a girince TC-E2E-02 (tam akış) ve TC-E2E-07 (anlaşma hataları) testlerini gerçek gövdeyle yazmak; `@Disabled` kaldırmak; raporları güncellemek.
- **Prompt:** Ferruh'un `yusuf-kalan-gorevler.md` dosyası eklenerek "bitir kanka şu ödevi".
- **Yanıt özeti:** Gerçek uç yolları ve DTO'lar controller kodundan okundu; `E2eSupport`'a öner/onayla/teslim/bildirim yardımcıları eklendi; 1 tam akış + 4 hata testi yazıldı.
- **Kullanım:** Tüm test kodu AI üretimi; Yusuf inceleyip commit eder.
- **Doğrulama:** `./mvnw verify` → 327 test, 0 hata, 0 atlanan; JaCoCo %89,4.
- **Sorun/sınırlama:** AI, TC-E2E-07b'yi ilk yazdığında tüm stokla kurdu ve gerçek bir hata çıkardı (satılan ilan iptalden sonra `CLOSED` kalıyor). Hata gizlenmedi: test kısmi miktarla yazıldı, bulgu test raporuna (#4) eklendi.
- **Ekran görüntüsü:** *(alınamadı: konuşma ekran görüntüsü o gün kaydedilmedi; kayıt metni konuşma geçmişinden yazıldı. Ekran görüntülü kayıt: AI-yusuf-06)*
- **Kod konumu:** `backend/src/test/java/com/surplusloop/e2e/`


## AI-yusuf-06
- **Tarih:** 2026-12-22
- **Araç / Model:** Claude Code — Claude Sonnet 5.5
- **Amaç:** Sunum ve ofis demosu hazırlığı: paydaş görüşmesinin projeyi neyi değiştirdiğini ve dashboard VIEW'lerinin neden var olduğunu anlamak (sorulursa açıklayabilmek).
- **Prompt:** (1) "paydaş görüşmesi neyi değiştirdi?" (2) "dashboard'daki VIEW'ler neden var?"
- **Yanıt özeti:** (1) Görüşme kodu değiştirmedi; ilan alanlarını ve şehir filtresini teyit etti, kantar fişi etiketi, vinç/forklift alanı ve ödeme güvenini ileri sürüm maddesi olarak çıkardı; komisyonun platform dışına kaçma riski belirtildi. (2) VIEW'ler dashboard'un diğer modüllerin Java koduna bağımlı olmadan, yalnız okuyarak toplama sorgusu yapmasını sağlıyor; 9 VIEW `R__yusuf_dashboard_views.sql` içinde, `DashboardQueryRepository` `JdbcTemplate` ile okuyor.
- **Kullanım:** Kod yok; açıklama ve sunum hazırlığı. Yanıtlar Yusuf'un kendi cümleleriyle sunumda anlatılacak.
- **Doğrulama:** AI, VIEW listesini ve `DashboardQueryRepository`'yi repodan okuyarak doğruladı; (1) için SRS bölüm 2 tablosu esas alındı. Yusuf'un kendi gözüyle karşılaştırması: ☐ *(yapınca işaretlenecek)*
- **Sorun/sınırlama:** Paydaş yanıtı yalnız 1 görüşmeye dayanıyor; diğer görüşmelerle güncellenecek.
- **Ekran görüntüsü:** `screenshots/yusuf/2026-12-22-06a.png`, `screenshots/yusuf/2026-12-22-06b.png`
- **Kod konumu:** `backend/src/main/resources/db/views/R__yusuf_dashboard_views.sql`, `docs/requirements/SRS.md` §2
