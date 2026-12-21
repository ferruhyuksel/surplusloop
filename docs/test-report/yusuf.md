# Test Raporu — Yusuf (`dashboard`, E2E, güvenlik)

Ortam: JDK 21, Spring Boot 3.3, PostgreSQL 16 (Testcontainers), 2026-12-21, yerel `./mvnw test -Dtest=...`. Fixture ID aralığı: 600–699.
Toplam: **38 test metodu**, hepsi çalışır ve ✅ (atlanan 0). Furkan ve Polat modülleri `develop`'a girince TC-E2E-02 ve TC-E2E-07 gerçek gövdeyle yazıldı.

| TC ID | FR | Tür | Senaryo | Ön koşul | Adımlar | Beklenen | Gerçek | Durum | Sınıf#metot |
|---|---|---|---|---|---|---|---|---|---|
| TC-DSH-01 | FR-DSH-01 | Integration | Satıcı KPI'ları (taslak/başka satıcı hariç) | fixture 601–605 | `sellerDashboard(601)` | aktif 1, stok 15/3/7 t, ciro 42.000, FINAL komisyon 1.260, son işlem 661,662 | Aynı | ✅ | `DashboardServiceIT#sellerKpisExcludeDraftAndOtherSellers` |
| TC-DSH-02 | FR-DSH-01 | Integration | Verisi olmayan satıcı | — | `sellerDashboard(999)` | tüm sayaçlar 0, liste boş | Aynı | ✅ | `DashboardServiceIT#sellerWithNothingGetsZeros` |
| TC-DSH-03 | FR-DSH-01 | Integration | Alıcı KPI'ları | alıcı 602 | `buyerDashboard(602)` | aktif rez. 1, tamamlanan 1 (2 t, 42.000), kayıtlı arama 1, okunmamış 1 | Aynı | ✅ | `DashboardServiceIT#buyerKpis` |
| TC-DSH-04 | FR-DSH-01 | Integration | Devam eden işlemi olan alıcı | alıcı 604 | `buyerDashboard(604)` | aktif rez. 1, devam eden 1, karşı taraf = satıcı şirketi | Aynı | ✅ | `DashboardServiceIT#buyerWithOngoingDeal` |
| TC-DSH-05 | FR-DSH-02 | Integration | Admin KPI + aylık seri | fixture | `adminDashboard()` | 5 kullanıcı, 3 şirket, durumlar 1'er, GMV 142.000, FINAL 1.260, ESTIMATED 3.000, ort. 40 sa, 12 ay | Aynı | ✅ | `DashboardServiceIT#adminKpisAndMonthlySeries` |
| TC-DSH-06 | FR-DSH-02 | Integration | Şehir ve çap dağılımı | fixture | `adminDashboard()` | Ankara 2, İzmir 1; Ø16(2), Ø12(1), Ø20(1) | Aynı | ✅ | `DashboardServiceIT#adminCityAndDiameterDistribution` |
| TC-DSH-07 | FR-DSH-02 | Integration | CSV tarih filtresi ve ters aralık | fixture | `transactions(...)` | 2 / 0 satır; `from>to` → ValidationException | Aynı | ✅ | `DashboardServiceIT#transactionRangeFilterAndInvalidRange` |
| TC-DSH-08 | FR-DSH-01 | Integration | Satıcı pano uç noktası | SELLER 601 | `GET /api/dashboard/seller` | 200, kendi verisi | Aynı | ✅ | `DashboardControllerIT#sellerDashboardReturnsOwnData` |
| TC-DSH-09 | NFR-SEC-01 | Integration | Satıcı yalnız kendi verisini görür | SELLER 605 | `GET /api/dashboard/seller` | 601'in işlemleri görünmez | Aynı | ✅ | `DashboardControllerIT#sellerSeesOnlyOwnListings` |
| TC-DSH-10 | FR-DSH-01 | Integration | Alıcı pano uç noktası | BUYER 602 | `GET /api/dashboard/buyer` | 200, sayaçlar doğru | Aynı | ✅ | `DashboardControllerIT#buyerDashboardReturnsOwnData` |
| TC-DSH-11 | NFR-SEC-01 | Integration | BUYER admin/satıcı uçlarına giremez | BUYER 602 | 3 GET | 403 | Aynı | ✅ | `DashboardControllerIT#buyerCannotOpenAdminDashboardOrSellerDashboard` |
| TC-DSH-12 | NFR-SEC-01 | Integration | Kimliksiz erişim | — | 2 GET | 401 | Aynı | ✅ | `DashboardControllerIT#anonymousGets401` |
| TC-DSH-13 | FR-DSH-02 | Integration | Admin pano uç noktası | ADMIN 603 | `GET /api/admin/dashboard` | 200, GMV 142000, 12 aylık seri | Aynı | ✅ | `DashboardControllerIT#adminDashboardReturnsPlatformStats` |
| TC-DSH-14 | FR-DSH-02 | Integration | CSV içeriği | ADMIN | `GET .../transactions.csv` | BOM, başlık, Türkçe karakter, TOPLAM | Aynı | ✅ | `DashboardControllerIT#csvHasBomHeaderRowsAndTotals` |
| TC-DSH-15 | FR-DSH-02 | Integration | CSV ters tarih aralığı | ADMIN | `from>to` | 400 VALIDATION_ERROR | Aynı | ✅ | `DashboardControllerIT#csvRejectsInvertedRange` |
| TC-DSH-16 | FR-DSH-02 | Unit | CSV BOM + başlık, boş rapor | — | `export()` | `\uFEFF`, TOPLAM 0 | Aynı | ✅ | `CsvTransactionExporterTest#startsWithBomAndHeader` |
| TC-DSH-17 | FR-DSH-02 | Unit | Türkçe karakter ve sayı biçimi | — | `export()` | `Şahin Çelik Ğ`, `52500,00` | Aynı | ✅ | `CsvTransactionExporterTest#writesTurkishCharsAndLocaleNumbers` |
| TC-DSH-18 | FR-DSH-02 | Unit | `;` ve `"` içeren hücre tırnaklama | — | `export()` | RFC 4180 kaçış | Aynı | ✅ | `CsvTransactionExporterTest#quotesCellsWithSeparatorsAndQuotes` |
| TC-DSH-19 | NFR-SEC-02 | Unit | CSV formül enjeksiyonu | `=HYPERLINK`, `+cmd` | `export()` | başına `'` | Aynı | ✅ | `CsvTransactionExporterTest#neutralizesFormulaInjection` |
| TC-DSH-20 | FR-DSH-02 | Unit | Alt toplam, null komisyon | — | `export()` | `300,75;3,00` | Aynı | ✅ | `CsvTransactionExporterTest#footerSumsTotalsIgnoringNullCommission` |
| TC-E2E-01 | FR-LST/RSV/DSH | E2E | ilan→yayın→2 alıcı→409→kabul→pano→audit | e2e fixture | API zinciri | stok 10/10, pano ve audit tutarlı | Aynı | ✅ | `FullMarketplaceFlowIT#listingToAcceptedReservation` |
| TC-E2E-02 | FR-AGR/COM/NTF/DSH | E2E | Tam akış: kayıtlı arama → ilan → rezerve+kabul → öner → onayla → teslimat → tamamla | e2e fixture | API zinciri | LISTING_MATCH bildirimi; AGREED, rezervasyon CONVERTED, stok sold=10; ilan SOLD; DELIVERED → COMPLETED; komisyon FINAL (admin listesinde); satıcı panosu 1 işlem / 210.000 ₺; audit PROPOSED..COMPLETED; AGREEMENT_PROPOSED, AGREEMENT_CONFIRMED, TRANSACTION_COMPLETED bildirimleri | Aynı | ✅ | `FullMarketplaceFlowIT#fullFlowWithAgreementAndDelivery` |
| TC-E2E-03 | NFR-SEC-01 | E2E | Yabancı satıcı kabul edemez | rezervasyon var | `accept` (SELLER2) | 403, incoming listesi boş | Aynı | ✅ | `FullMarketplaceFlowIT#foreignSellerCannotAccept` |
| TC-E2E-04 | FR-ADM-01 | E2E | Akış ortasında askıya alınan alıcı | rezervasyon var | admin askıya al → yeni rezervasyon | 403 ACCOUNT_SUSPENDED | Aynı | ✅ | `ErrorScenariosIT#suspendedBuyerCannotReserve` |
| TC-E2E-05 | FR-RSV-04 | E2E | Süresi dolan rezervasyon kabul edilemez | rezervasyon | süreyi geçir, scheduler | 409, stok 0 | Aynı | ✅ | `ErrorScenariosIT#expiredReservationCannotBeAccepted` |
| TC-E2E-06 | FR-RSV-03 | E2E | İptalden sonra miktar tekrar rezerve edilir | 6 t rezerve | iptal → başka alıcı 10 t | 201 | Aynı | ✅ | `ErrorScenariosIT#cancelledQuantityCanBeReservedAgain` |
| TC-E2E-07a | FR-AGR-01 | E2E | Süresi dolan rezervasyondan öneri | kabul edilmiş rezervasyon, süre geçti | öner | 409 RESERVATION_NOT_ACCEPTED | Aynı | ✅ | `ErrorScenariosIT#cannotProposeFromExpiredReservation` |
| TC-E2E-07b | FR-AGR-04 | E2E | AGREED anlaşmayı iptal et (4/10 t) | AGREED anlaşma | iptal → başka alıcı 10 t rezerve | CANCELLED, komisyon VOIDED, sold 0, 201 | Aynı | ✅ | `ErrorScenariosIT#cancelAgreedRestoresStockAndAllowsRebooking` |
| TC-E2E-07c | FR-AGR-04 | E2E | DELIVERED sonrası iptal | teslim edilmiş anlaşma | iptal | 409 | Aynı | ✅ | `ErrorScenariosIT#cannotCancelAfterDelivery` |
| TC-E2E-07d | FR-AGR-01 | E2E | Aynı rezervasyona ikinci öneri | PROPOSED anlaşma var | ikinci öneri | 409 ACTIVE_AGREEMENT_EXISTS | Aynı | ✅ | `ErrorScenariosIT#secondProposalRejected` |
| TC-SEC-01 | NFR-SEC-01 | Security | Kimliksiz istekler | — | 6 istek | 401 | Aynı | ✅ | `SecurityValidationIT#anonymousIs401` |
| TC-SEC-02 | NFR-SEC-01 | Security | İlan IDOR (PUT/withdraw/DELETE) | ilan satıcı 681'in | satıcı 685 dener | 2xx/5xx değil, ilan değişmez | Aynı | ✅ | `SecurityValidationIT#listingIdor` |
| TC-SEC-03 | NFR-SEC-01 | Security | Rezervasyon IDOR | rezervasyon alıcı 682'nin | alıcı 683 görür/iptal; alıcı kabul | 403 | Aynı | ✅ | `SecurityValidationIT#reservationIdor` |
| TC-SEC-04 | NFR-SEC-01 | Security | Rol yükseltme | — | BUYER→admin/ilan oluştur | 403 | Aynı | ✅ | `SecurityValidationIT#roleEscalationBlocked` |
| TC-SEC-05 | NFR-SEC-02 | Security | SQL enjeksiyonu (`' OR 1=1--`, `DROP TABLE`) | — | 4 parametre | 5xx yok, tablolar sağlam | Aynı | ✅ | `SecurityValidationIT#sqlInjectionAttempts` |
| TC-SEC-06 | FR-FILE-01 | Security | 6 MB dosya | — | foto yükle | 400 FILE_TOO_LARGE | Aynı | ✅ | `SecurityValidationIT#oversizedFileRejected` |
| TC-SEC-07 | NFR-SEC-02 | Security | Geçersiz miktar/bozuk JSON | — | `-1, 0, "abc", null, {bozuk` | 400 | Aynı | ✅ | `SecurityValidationIT#invalidBodiesRejected` |
| TC-SEC-08 | NFR-SEC-02 | Security | Hata yanıtı sızıntısı | — | olmayan id | stack trace/SQL yok | Aynı | ✅ | `SecurityValidationIT#errorsDoNotLeakInternals` |

## Bulunan hatalar / bulgular
| # | Bulgu | Önem | Durum |
|---|---|---|---|
| 1 | `POST /api/listings` geçersiz gövdeyle BUYER'dan 403 yerine **400** döner (`@Valid` argüman çözümlemesi `@PreAuthorize`'dan önce çalışır). Ölümcül değil (ilan oluşmaz) ama alan hatalarını yetkisiz kullanıcıya gösterir. | Düşük | Seyyidziya/Ferruh'a bildirilecek; test geçerli gövdeyle 403'ü doğrular |
| 2 | Makinede varsayılan JDK 25 ile Lombok derlemesi çöküyor (`TypeTag :: UNKNOWN`); proje JDK 21 gerektirir. | Ortam | README'de JDK 21 vurgusu önerilir |
| 3 | İlk E2E denemesi ilanı fotoğrafsız yayınlayamadı (`PHOTO_REQUIRED`) — iş kuralı doğru, test yardımcısı foto yükleyecek şekilde düzeltildi. | Test | Düzeltildi |
| 4 | **Tamamı satılan ilan, anlaşma iptalinden sonra yeniden açılmıyor.** Stok geri dönüyor (`sold_ton` 0, müsait 10 t) ama ilan `CLOSED` kalıyor; yeni rezervasyon 409 `LISTING_NOT_AVAILABLE`. Kodda `CLOSED` → `PUBLISHED` geçişi yok (`ListingSoldOutListener` yalnızca kapatır). Kısmi miktarda (4/10 t) sorun yok, TC-E2E-07b bu yüzden kısmi miktarla yazıldı. | Orta | Seyyidziya (ilan yaşam döngüsü) ve Furkan (iptal) için issue açılmalı |
