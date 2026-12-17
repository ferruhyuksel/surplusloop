-- =============================================================================
-- SurplusLoop Dev Seed — Seyyidziya (İlan Modülü)
-- Dosya: backend/src/main/resources/db/dev-seed/R__seed_20_seyyidziya.sql
-- Bağımlılık: R__seed_10_ferruh.sql (users 1..6, companies 1..5)
-- Tüm INSERT'ler idempotent (ON CONFLICT DO NOTHING; stored_files yolu DO UPDATE ile güncellenir).
-- =============================================================================

-- 1) Demo fotoğraflar için stored_files kayıtları (ID 9001–9011; seed istisnası K5)
INSERT INTO stored_files (id, original_name, content_type, size_bytes, storage_path, uploaded_by)
VALUES
  (9001, 'rebar-1.jpg', 'image/jpeg', 1115320, 'seed/rebar-1.jpg', 2),
  (9002, 'rebar-2.jpg', 'image/jpeg', 891547, 'seed/rebar-2.jpg', 2),
  (9003, 'rebar-3.jpg', 'image/jpeg', 1129307, 'seed/rebar-3.jpg', 3),
  (9004, 'rebar-4.jpg', 'image/jpeg', 1247748, 'seed/rebar-4.jpg', 3),
  (9005, 'rebar-1.jpg', 'image/jpeg', 1115320, 'seed/rebar-1.jpg', 6),
  (9006, 'rebar-2.jpg', 'image/jpeg', 891547, 'seed/rebar-2.jpg', 6),
  (9007, 'rebar-3.jpg', 'image/jpeg', 1129307, 'seed/rebar-3.jpg', 2),
  (9008, 'rebar-4.jpg', 'image/jpeg', 1247748, 'seed/rebar-4.jpg', 3),
  (9009, 'rebar-1.jpg', 'image/jpeg', 1115320, 'seed/rebar-1.jpg', 2),
  (9010, 'rebar-2.jpg', 'image/jpeg', 891547, 'seed/rebar-2.jpg', 6),
  (9011, 'rebar-3.jpg', 'image/jpeg', 1129307, 'seed/rebar-3.jpg', 3)
-- storage_path, surplusloop.storage.path (./uploads) klasörüne göre görelidir.
-- DO UPDATE: daha önce eski yolla ('uploads/seed/...') seed edilmiş veritabanları da düzelsin.
ON CONFLICT (id) DO UPDATE SET storage_path = EXCLUDED.storage_path;

-- 2) Demo ilanlar (ID 1001–1011 — Ek D.2 ile birebir)
INSERT INTO listings (
  id, seller_id, company_id, title, description,
  diameter_mm, steel_grade, length_type, avg_length_m, material_condition,
  has_mill_certificate, min_order_ton, unit_price_try,
  city, district, address_line, ownership_declared,
  lifecycle, published_at
) VALUES
  (1001, 2, 1, 'Ø16 B500C fazla demir — Bornova şantiyesi',
   'Bornova konut projesi sonrası artan, kuru alanda palet üzerinde saklanmış temiz demir.',
   16, 'B500C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',
   TRUE, 2.000, 21500.00,
   'İzmir', 'Bornova', 'Kazımdirik Mah. 296 Sok.', TRUE,
   'PUBLISHED', now() - interval '5 days'),

  (1002, 2, 1, 'Ø12 B420C yeni, kullanılmamış',
   'Fazla sipariş nedeniyle hiç açılmamış bağlarda sıfır nervürlü inşaat demiri.',
   12, 'B420C', 'STANDARD_12M', NULL, 'NEW_UNUSED',
   TRUE, 1.000, 20800.00,
   'İzmir', 'Karşıyaka', 'Mavişehir Şantiye Alanı', TRUE,
   'PUBLISHED', now() - interval '8 days'),

  (1003, 3, 2, 'Ø20 B500C depo fazlası',
   'Depo stok yenilemesi kapsamında satışa çıkarılmış, fabrika sertifikalı B500C demir.',
   20, 'B500C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',
   TRUE, 5.000, 21200.00,
   'Manisa', 'Yunusemre', 'Muradiye OSB 4. Cad.', TRUE,
   'PUBLISHED', now() - interval '10 days'),

  (1004, 3, 2, 'Ø8 kesilmiş parçalar, hafif pas',
   'Etriye ve yardımcı işler için uygun kesilmiş parçalar. Yüzeyde hafif oksitlenme mevcut.',
   8, 'B420C', 'CUT_PIECES', 3.50, 'LIGHT_SURFACE_RUST',
   FALSE, 0.500, 15900.00,
   'Manisa', 'Şehzadeler', 'Yeni Sanayi Sitesi B Blok', TRUE,
   'PUBLISHED', now() - interval '12 days'),

  (1005, 6, 5, 'Ø10 B500C proje artığı',
   'Tuzla depo sahasından hemen yüklemeye hazır, temiz proje artığı demir.',
   10, 'B500C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',
   TRUE, 1.000, 21000.00,
   'İstanbul', 'Tuzla', 'Aydınlı Mah. Sanayi Cad.', TRUE,
   'PUBLISHED', now() - interval '6 days'),

  (1006, 6, 5, 'Ø25 B500C büyük miktar',
   'Büyük kesitli temel ve kolon imalatları için kullanılmamış, sertifikalı stok.',
   25, 'B500C', 'STANDARD_12M', NULL, 'NEW_UNUSED',
   TRUE, 5.000, 21800.00,
   'İstanbul', 'Pendik', 'Velibaba Mah. Depo 2', TRUE,
   'PUBLISHED', now() - interval '14 days'),

  (1007, 2, 1, 'Ø14 bükülmüş/kesilmiş demir',
   'Kalıp sökümü ve tadilat sonrası kalan kesilmiş/bükülmüş Ø14 parçalar.',
   14, 'B420C', 'CUT_PIECES', 4.00, 'BENT_OR_CUT',
   FALSE, 0.500, 14500.00,
   'İzmir', 'Buca', 'Kuruçeşme Mah. Şantiye 3', TRUE,
   'PUBLISHED', now() - interval '15 days'),

  (1008, 3, 2, 'Ø16 B420C',
   'Standart 12 metre boyunda, yüklemeye uygun temiz Ø16 B420C stok fazlası.',
   16, 'B420C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',
   TRUE, 2.000, 20500.00,
   'Manisa', 'Turgutlu', 'İzmir-Ankara Yolu Üzeri', TRUE,
   'PUBLISHED', now() - interval '18 days'),

  (1009, 2, 1, 'Ø18 B500C (taslak)',
   'Henüz yayınlanmamış taslak ilan; fotoğraf ve sahiplik beyanı kontrol edilecek.',
   18, 'B500C', 'STANDARD_12M', NULL, 'NEW_UNUSED',
   TRUE, 2.000, 21300.00,
   'İzmir', 'Bornova', 'Işıkkent Depo', FALSE,
   'DRAFT', NULL),

  (1010, 6, 5, 'Ø32 B500C (yayından kaldırıldı)',
   'Satıcının kendi projesi için geçici olarak yayından çekilmiş stok.',
   32, 'B500C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',
   TRUE, 2.000, 22000.00,
   'İstanbul', 'Tuzla', 'Orhanlı Depo Alanı', TRUE,
   'WITHDRAWN', now() - interval '22 days'),

  (1011, 3, 2, 'Ø12 B500C (tükendi)',
   'Tamamı satılmış geçmiş ilan.',
   12, 'B500C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',
   TRUE, 1.000, 20900.00,
   'Manisa', 'Akhisar', 'Akhisar OSB Depo 1', TRUE,
   'CLOSED', now() - interval '25 days')
ON CONFLICT (id) DO NOTHING;

-- 3) Her ilana 1 kapak fotoğrafı (listing_photos)
INSERT INTO listing_photos (id, listing_id, file_id, sort_order)
VALUES
  (1101, 1001, 9001, 0),
  (1102, 1002, 9002, 0),
  (1103, 1003, 9003, 0),
  (1104, 1004, 9004, 0),
  (1105, 1005, 9005, 0),
  (1106, 1006, 9006, 0),
  (1107, 1007, 9007, 0),
  (1108, 1008, 9008, 0),
  (1109, 1009, 9009, 0),
  (1110, 1010, 9010, 0),
  (1111, 1011, 9011, 0)
ON CONFLICT (id) DO NOTHING;

-- 4) İlan durum geçmişi (status_history — sabit ID 1201–1223)
INSERT INTO status_history (id, entity_type, entity_id, from_status, to_status, actor_user_id, note, occurred_at)
VALUES
  (1201, 'LISTING', 1001, NULL, 'DRAFT', 2, 'İlan oluşturuldu', now() - interval '6 days'),
  (1202, 'LISTING', 1001, 'DRAFT', 'PUBLISHED', 2, 'İlan yayınlandı', now() - interval '5 days'),
  (1203, 'LISTING', 1002, NULL, 'DRAFT', 2, 'İlan oluşturuldu', now() - interval '9 days'),
  (1204, 'LISTING', 1002, 'DRAFT', 'PUBLISHED', 2, 'İlan yayınlandı', now() - interval '8 days'),
  (1205, 'LISTING', 1003, NULL, 'DRAFT', 3, 'İlan oluşturuldu', now() - interval '11 days'),
  (1206, 'LISTING', 1003, 'DRAFT', 'PUBLISHED', 3, 'İlan yayınlandı', now() - interval '10 days'),
  (1207, 'LISTING', 1004, NULL, 'DRAFT', 3, 'İlan oluşturuldu', now() - interval '13 days'),
  (1208, 'LISTING', 1004, 'DRAFT', 'PUBLISHED', 3, 'İlan yayınlandı', now() - interval '12 days'),
  (1209, 'LISTING', 1005, NULL, 'DRAFT', 6, 'İlan oluşturuldu', now() - interval '7 days'),
  (1210, 'LISTING', 1005, 'DRAFT', 'PUBLISHED', 6, 'İlan yayınlandı', now() - interval '6 days'),
  (1211, 'LISTING', 1006, NULL, 'DRAFT', 6, 'İlan oluşturuldu', now() - interval '15 days'),
  (1212, 'LISTING', 1006, 'DRAFT', 'PUBLISHED', 6, 'İlan yayınlandı', now() - interval '14 days'),
  (1213, 'LISTING', 1007, NULL, 'DRAFT', 2, 'İlan oluşturuldu', now() - interval '16 days'),
  (1214, 'LISTING', 1007, 'DRAFT', 'PUBLISHED', 2, 'İlan yayınlandı', now() - interval '15 days'),
  (1215, 'LISTING', 1008, NULL, 'DRAFT', 3, 'İlan oluşturuldu', now() - interval '19 days'),
  (1216, 'LISTING', 1008, 'DRAFT', 'PUBLISHED', 3, 'İlan yayınlandı', now() - interval '18 days'),
  (1217, 'LISTING', 1009, NULL, 'DRAFT', 2, 'Taslak oluşturuldu', now() - interval '2 days'),
  (1218, 'LISTING', 1010, NULL, 'DRAFT', 6, 'İlan oluşturuldu', now() - interval '23 days'),
  (1219, 'LISTING', 1010, 'DRAFT', 'PUBLISHED', 6, 'İlan yayınlandı', now() - interval '22 days'),
  (1220, 'LISTING', 1010, 'PUBLISHED', 'WITHDRAWN', 6, 'Geçici olarak geri çekildi', now() - interval '3 days'),
  (1221, 'LISTING', 1011, NULL, 'DRAFT', 3, 'İlan oluşturuldu', now() - interval '26 days'),
  (1222, 'LISTING', 1011, 'DRAFT', 'PUBLISHED', 3, 'İlan yayınlandı', now() - interval '25 days'),
  (1223, 'LISTING', 1011, 'PUBLISHED', 'CLOSED', NULL, 'Stok tükendi (ListingSoldOutEvent)', now() - interval '4 days')
ON CONFLICT (id) DO NOTHING;

-- 5) Sequence'leri 10000'e çek
SELECT setval('listings_id_seq', GREATEST(10000, COALESCE((SELECT MAX(id) FROM listings), 1)));
SELECT setval('listing_photos_id_seq', GREATEST(10000, COALESCE((SELECT MAX(id) FROM listing_photos), 1)));
SELECT setval('listing_documents_id_seq', GREATEST(10000, COALESCE((SELECT MAX(id) FROM listing_documents), 1)));
SELECT setval('stored_files_id_seq', GREATEST(10000, COALESCE((SELECT MAX(id) FROM stored_files), 1)));
SELECT setval('status_history_id_seq', GREATEST(10000, COALESCE((SELECT MAX(id) FROM status_history), 1)));
