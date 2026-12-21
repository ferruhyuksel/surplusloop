# SurplusLoop — Birleşik Test Raporu

Editör: Yusuf · Son güncelleme: 2026-12-21

## 1. Strateji
Piramit: birim (JUnit5/Mockito) → entegrasyon (MockMvc + Testcontainers PostgreSQL 16, gerçek şema ve kısıtlar) → uçtan uca (API zinciri) → güvenlik/validasyon. Her modül kendi fixture'ını kullanır (ID aralıkları: Ferruh 100–199, Seyyidziya 200–299, Polat 300–399, Emircan 400–499, Furkan 500–599, Yusuf 600–699), bu yüzden testler birbirini bozmaz. Normal + hata senaryoları birlikte yazılır. Eşzamanlılık: 10 paralel alıcı testi.

## 2. Ortam
JDK 21 (Temurin), Spring Boot 3.3, PostgreSQL 16-alpine (Testcontainers), Maven wrapper, JaCoCo. CI: GitHub Actions (`./mvnw -B verify`, `npm ci && npm run lint && npm run build`). Komutlar: `cd backend && ./mvnw verify`.

## 3. Test case tabloları
Ayrıntılı TC tabloları kişi bazlıdır:
| Modül | Dosya | TC aralığı |
|---|---|---|
| Ferruh (auth, user, audit, file) | [test-report/ferruh.md](test-report/ferruh.md) | TC-AUTH/USR/AUD/FILE |
| Seyyidziya (listing) | [test-report/seyyidziya.md](test-report/seyyidziya.md) | TC-LST-01..31 |
| Emircan (stock, reservation) | [test-report/emircan.md](test-report/emircan.md) | TC-STK-01..08, TC-RSV-01..23 |
| Yusuf (dashboard, E2E, güvenlik) | [test-report/yusuf.md](test-report/yusuf.md) | TC-DSH-01..20, TC-E2E-01..07, TC-SEC-01..08 |
| Polat (search, notification) | *(modül teslim edilince eklenecek)* | TC-SRC/NTF |
| Furkan (agreement, commission) | *(modül teslim edilince eklenecek)* | TC-AGR/COM |

Örnek (eşzamanlılık):
| TC ID | FR | Tür | Senaryo | Beklenen | Durum | Sınıf#metot |
|---|---|---|---|---|---|---|
| TC-RSV-16 | FR-RSV-02 | Concurrency | 10 alıcı × 3 ton, 10 tonluk stok | 3 başarı, 7 × 409, reserved=9.000 | ✅ | `ReservationConcurrencyIT` |

## 4. Özet ve kapsam
Kişi bazlı test sayıları (tablo satırı): Ferruh 44, Seyyidziya 32, Emircan 32, Yusuf 35 (2 devre dışı). Polat ve Furkan eklenince toplam hedef ≥ 100.
Kapsam (JaCoCo): `./mvnw verify` (2026-12-21, develop + Yusuf dalı): **87 test, 0 hata, 2 atlanan** (Furkan/Polat bekleyen E2E). JaCoCo satır kapsamı **%86,1** (1542/1790); `*.application` servis katmanı **%87,2**; `dashboard` paketi **%96,6**. Hedef (NFR-TEST-01): ≥ %60 / servis ≥ %75 → ✅. JaCoCo ekran görüntüsü: `docs/test-report/screenshots/jacoco.png` *(eklenecek)*.

## 5. Bulunan hatalar
Kişi raporlarındaki "Bulunan hatalar" bölümlerinin birleşimi + `test-report/yusuf.md` bulgu #1–3. (Ferruh: admin aramada null parametre 500 hatası; Testcontainers/Docker API uyumsuzluğu; axios FormData başlığı.)

## 6. Güvenlik testleri
`SecurityValidationIT` (TC-SEC-01..08): kimliksiz 401, IDOR (ilan, rezervasyon), rol yükseltme, SQL enjeksiyonu, 5 MB üstü dosya, bozuk gövde, hata yanıtı sızıntısı. Ek: `AuthControllerIT`, `SecurityIT` (Ferruh).

## 7. Sınırlı alanlar
- Polat/Furkan modülleri ve onlara bağlı 2 E2E test (TC-E2E-02, 07) bekliyor.
- Frontend için otomatik test yok (yalnız `tsc` + eslint); Playwright senaryosu opsiyonel, yapılmadı.
- Yük/performans testi (NFR-PERF-01) Polat'ın aramasıyla birlikte yapılacak.
