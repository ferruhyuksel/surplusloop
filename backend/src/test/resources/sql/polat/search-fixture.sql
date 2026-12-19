-- =============================================================================
-- Test Fixture — Polat (Arama, kayıtlı arama, bildirim). ID aralığı 300–399 (Bölüm 15.3).
-- Aranabilir (PUBLISHED + müsait stok): 301, 302, 303, 304, 309, 310  → 6 ilan
-- Dışarıda: 305 (tamamı satılmış), 306 (DRAFT), 307 (WITHDRAWN), 308 (CLOSED)
-- =============================================================================
INSERT INTO companies (id, name, tax_number, city, phone, company_type) VALUES
  (301, 'Polat Demir A.Ş.',    '3011111111', 'İzmir',  '05550000301', 'SUPPLIER'),
  (302, 'Ege Çelik Ltd.',      '3022222222', 'Manisa', '05550000302', 'SUPPLIER'),
  (303, 'Alıcı Yapı A.Ş.',     '3033333333', 'İzmir',  '05550000303', 'CONTRACTOR');

INSERT INTO users (id, email, password_hash, full_name, company_id, status) VALUES
  (301, 'seller301@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Satıcı 301', 301, 'ACTIVE'),
  (302, 'seller302@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Satıcı 302', 302, 'ACTIVE'),
  (303, 'buyer303@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Alıcı 303', 303, 'ACTIVE'),
  (304, 'buyer304@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Alıcı 304', 303, 'ACTIVE'),
  (305, 'suspended305@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Askıda Alıcı 305', 303, 'SUSPENDED'),
  (306, 'admin306@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Admin 306', 301, 'ACTIVE');

INSERT INTO user_roles (user_id, role) VALUES
  (301, 'SELLER'), (301, 'BUYER'), (302, 'SELLER'), (303, 'BUYER'), (304, 'BUYER'), (305, 'BUYER'), (306, 'ADMIN');

INSERT INTO stored_files (id, original_name, content_type, size_bytes, storage_path, uploaded_by)
VALUES (351, 'cover.jpg', 'image/jpeg', 1000, 'seed/rebar-1.jpg', 301);

INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type, avg_length_m,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle, published_at) VALUES
  (301, 301, 301, 'Ø16 B500C Bornova fazlası',  'Temiz, paletli demir',     16, 'B500C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',      TRUE,  2.000, 21500.00, 'İzmir',    'Bornova',    TRUE, 'PUBLISHED', now() - interval '5 days'),
  (302, 301, 301, 'Ø12 B420C sıfır',            'Kullanılmamış',            12, 'B420C', 'STANDARD_12M', NULL, 'NEW_UNUSED',         TRUE,  1.000, 20000.00, 'İzmir',    'Karşıyaka',  TRUE, 'PUBLISHED', now() - interval '4 days'),
  (303, 302, 302, 'Ø20 B500C hafif paslı',      'Yüzeyde hafif pas',        20, 'B500C', 'STANDARD_12M', NULL, 'LIGHT_SURFACE_RUST', FALSE, 1.000, 18000.00, 'Manisa',   'Yunusemre',  TRUE, 'PUBLISHED', now() - interval '3 days'),
  (304, 302, 302, 'Ø16 B420C kesik parça',      'Kesilmiş parçalar',        16, 'B420C', 'CUT_PIECES',   3.50, 'BENT_OR_CUT',        FALSE, 0.500, 22500.00, 'İstanbul', 'Kadıköy',    TRUE, 'PUBLISHED', now() - interval '2 days'),
  (305, 301, 301, 'Ø14 B500C tamamı satıldı',   'Stok tükendi',             14, 'B500C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',      TRUE,  1.000, 20500.00, 'İzmir',    'Buca',       TRUE, 'PUBLISHED', now() - interval '9 days'),
  (306, 301, 301, 'Ø10 B420C taslak',           'Yayınlanmadı',             10, 'B420C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',      FALSE, 1.000, 19000.00, 'İzmir',    'Buca',       TRUE, 'DRAFT',     NULL),
  (307, 301, 301, 'Ø10 B420C geri çekildi',     'Geri çekildi',             10, 'B420C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',      FALSE, 1.000, 19000.00, 'İzmir',    'Buca',       TRUE, 'WITHDRAWN', now() - interval '8 days'),
  (308, 301, 301, 'Ø8 B420C kapandı',           'Satıldı ve kapandı',        8, 'B420C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',      FALSE, 1.000, 19000.00, 'İzmir',    'Buca',       TRUE, 'CLOSED',    now() - interval '7 days'),
  (309, 302, 302, 'Ø25 B500C özel ilan',        'Kalın çap, sertifikalı',   25, 'B500C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',      TRUE,  1.000, 19000.00, 'İzmir',    'Buca',       TRUE, 'PUBLISHED', now() - interval '1 day'),
  (310, 302, 302, 'Ø16 B500C Bornova ikinci',   'Pahalı ama sertifikalı',   16, 'B500C', 'STANDARD_12M', NULL, 'SURPLUS_CLEAN',      TRUE,  1.000, 23000.00, 'İzmir',    'Bornova',    TRUE, 'PUBLISHED', now() - interval '6 hours');

INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES
  (301, 10.000, 0.000, 0.000), (302,  5.000, 2.000, 0.000), (303, 25.000, 5.000, 0.000), (304, 2.000, 0.000, 0.000),
  (305,  4.000, 0.000, 4.000), (306,  3.000, 0.000, 0.000), (307,  3.000, 0.000, 0.000), (308, 3.000, 0.000, 3.000),
  (309,  8.000, 0.000, 0.000), (310,  6.000, 1.000, 0.000);

INSERT INTO listing_photos (listing_id, file_id, sort_order) VALUES (301, 351, 0);
