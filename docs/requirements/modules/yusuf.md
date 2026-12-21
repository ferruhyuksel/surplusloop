# Modül Gereksinimleri — Yusuf (`dashboard`, ana sayfa, E2E/güvenlik testleri)

> İlgili plan bölümleri: 8.7, 10 (Template Method), 12.2, 16.1 (FR-DSH-01/02), 16.2 (NFR-TEST-01).

## 1. Kapsam
Salt-okunur panolar (satıcı, alıcı, admin), işlem CSV raporu, ana sayfa ve uçtan uca/güvenlik testleri. Başkasının tablosuna **yazmaz**; tüm sorgular `db/views/R__yusuf_dashboard_views.sql` içindeki `v_dash_*` VIEW'leri üzerindendir.

## 2. Fonksiyonel gereksinimler

### FR-DSH-01 — Satıcı / alıcı panosu
- **Satıcı** (`GET /api/dashboard/seller`, rol SELLER): aktif ilan sayısı; toplam/rezerve/satılan ton (yalnız PUBLISHED ve CLOSED ilanlar; DRAFT ve WITHDRAWN hariç); bekleyen rezervasyon; tamamlanan işlem sayısı ve cirosu; ödenen (FINAL) komisyon; son 5 işlem.
- **Alıcı** (`GET /api/dashboard/buyer`, rol BUYER): aktif rezervasyon (PENDING/ACCEPTED); devam eden işlem (PROPOSED…DELIVERED); tamamlanan alım (adet, ton, TL); kayıtlı arama sayısı; okunmamış bildirim; son 5 işlem.
- Veri kapsamı **her zaman oturumdaki kullanıcıdır** (kimlik parametre olarak alınmaz → IDOR yok).
- Hem SELLER hem BUYER olan kullanıcıda arayüz iki sekme gösterir.
- **Hata akışı:** giriş yok → 401; yanlış rol → 403. Verisi olmayan kullanıcı için tüm sayaçlar 0, liste boş.

### FR-DSH-02 — Admin panosu ve CSV
- `GET /api/admin/dashboard` (ADMIN): kullanıcı/şirket sayısı; displayStatus bazında ilan sayısı (boş durumlar 0); GMV (AGREED ve sonrası anlaşma tutarı); komisyon geliri FINAL ve ESTIMATED ayrı; son 12 ay işlem adedi/hacim/komisyon (boş aylar 0); şehir dağılımı; en çok rezerve edilen 5 çap; yayından ilk rezervasyona ortalama süre (saat).
- `GET /api/admin/reports/transactions.csv?from=&to=` (ADMIN): UTF-8 BOM, `;` ayracı, virgüllü ondalık, `TOPLAM` satırı; formül enjeksiyonuna karşı `= + - @` ile başlayan hücreler `'` ile etkisizleştirilir. `from > to` → 400 VALIDATION_ERROR.

### Ana sayfa
Tanıtım, arama kutusu (`/search?q=`), son 6 ilan (`GET /api/listings/latest`), "Nasıl çalışır?" 4 adım.

## 3. NFR
- NFR-TEST-01 kapsam hedefi ve test raporu sahipliği (`docs/test-report.md`).
- NFR-SEC-01/02: panolarda rol kontrolü, tüm sorgular parametreli (`JdbcTemplate ?`), tarih parametresi tipli (`LocalDate`).

## 4. Tasarım
Template Method (`ReportExporter<T>` → `CsvTransactionExporter`), CQRS-benzeri okuma modeli (VIEW + `JdbcTemplate`), servis arayüzü + impl.

## 5. Testler
`TC-DSH-01..20`, `TC-E2E-01..07`, `TC-SEC-01..08` — bkz. `docs/test-report/yusuf.md`.
