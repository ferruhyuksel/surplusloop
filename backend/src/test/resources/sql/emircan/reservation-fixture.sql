-- =============================================================================
-- Test Fixture — Emircan (Stok & Rezervasyon Modülü)
-- ID aralığı kuralı (Bölüm 15.3): 400–499 (Ek D demo ID'leri kullanılmaz!)
-- =============================================================================

INSERT INTO companies (id, name, tax_number, city, phone, company_type) VALUES
  (401, 'Emir Demir A.Ş.',      '4011111111', 'İzmir',    '05550000401', 'SUPPLIER'),
  (402, 'Alıcı İnşaat Ltd.',    '4022222222', 'İzmir',    '05550000402', 'CONTRACTOR'),
  (403, 'İkinci Yapı A.Ş.',     '4033333333', 'Manisa',   '05550000403', 'CONTRACTOR');

INSERT INTO users (id, email, password_hash, full_name, company_id, status) VALUES
  (401, 'seller401@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Satıcı 401',       401, 'ACTIVE'),
  (402, 'buyer402@test.local',     '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Alıcı 402',        402, 'ACTIVE'),
  (403, 'buyer403@test.local',     '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Alıcı 403',        403, 'ACTIVE'),
  (404, 'suspended404@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Askıda Alıcı 404', 402, 'SUSPENDED'),
  (405, 'admin405@test.local',     '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Admin 405',        401, 'ACTIVE'),
  (406, 'seller406@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Diğer Satıcı 406', 403, 'ACTIVE'),
  (410, 'cbuyer410@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 1',  402, 'ACTIVE'),
  (411, 'cbuyer411@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 2',  402, 'ACTIVE'),
  (412, 'cbuyer412@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 3',  402, 'ACTIVE'),
  (413, 'cbuyer413@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 4',  402, 'ACTIVE'),
  (414, 'cbuyer414@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 5',  402, 'ACTIVE'),
  (415, 'cbuyer415@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 6',  402, 'ACTIVE'),
  (416, 'cbuyer416@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 7',  402, 'ACTIVE'),
  (417, 'cbuyer417@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 8',  402, 'ACTIVE'),
  (418, 'cbuyer418@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 9',  402, 'ACTIVE'),
  (419, 'cbuyer419@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Paralel Alıcı 10', 402, 'ACTIVE');

INSERT INTO user_roles (user_id, role) VALUES
  (401, 'SELLER'), (401, 'BUYER'),
  (402, 'BUYER'),
  (403, 'BUYER'),
  (404, 'BUYER'),
  (405, 'ADMIN'),
  (406, 'SELLER'),
  (410, 'BUYER'), (411, 'BUYER'), (412, 'BUYER'), (413, 'BUYER'), (414, 'BUYER'),
  (415, 'BUYER'), (416, 'BUYER'), (417, 'BUYER'), (418, 'BUYER'), (419, 'BUYER');

-- 401: PUBLISHED, 10 ton müsait (concurrency ve create testleri)
INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle, published_at)
VALUES (401, 401, 401, 'Ø16 B500C Test İlanı 401', '10 tonluk stok', 16, 'B500C', 'STANDARD_12M',
        'SURPLUS_CLEAN', TRUE, 2.000, 21500.00, 'İzmir', 'Bornova', TRUE, 'PUBLISHED', now());
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (401, 10.000, 0.000, 0.000);

-- 402: PUBLISHED, 5 ton toplam, 2 ton PENDING rezerve (id=451, alıcı 402)
INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle, published_at)
VALUES (402, 401, 401, 'Ø12 B420C Test İlanı 402', 'Kısmi rezerveli stok', 12, 'B420C', 'STANDARD_12M',
        'NEW_UNUSED', TRUE, 1.000, 20000.00, 'İzmir', 'Karşıyaka', TRUE, 'PUBLISHED', now());
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (402, 5.000, 2.000, 0.000);

-- 403: PUBLISHED, 6 ton toplam, 3 ton ACCEPTED rezerve (id=452, alıcı 403), 3 ton satılmış → convert edilince soldOut!
INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle, published_at)
VALUES (403, 401, 401, 'Ø20 B500C Test İlanı 403', 'Son 3 ton rezerveli', 20, 'B500C', 'STANDARD_12M',
        'SURPLUS_CLEAN', TRUE, 1.000, 21000.00, 'Manisa', 'Yunusemre', TRUE, 'PUBLISHED', now());
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (403, 6.000, 3.000, 3.000);

-- 404: DRAFT ilan (rezerve edilemez → 409 LISTING_NOT_AVAILABLE)
INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle)
VALUES (404, 401, 401, 'Ø14 B420C Taslak 404', 'Taslak', 14, 'B420C', 'STANDARD_12M',
        'SURPLUS_CLEAN', FALSE, 1.000, 19000.00, 'İzmir', 'Buca', TRUE, 'DRAFT');
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (404, 8.000, 0.000, 0.000);

-- 405: PUBLISHED, stok mutasyon & CHECK constraint testleri (total=10, reserved=2, sold=3)
INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle, published_at)
VALUES (405, 401, 401, 'Ø18 B500C Stok Testi 405', 'Stok testi', 18, 'B500C', 'STANDARD_12M',
        'SURPLUS_CLEAN', TRUE, 1.000, 20500.00, 'İzmir', 'Bornova', TRUE, 'PUBLISHED', now());
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (405, 10.000, 2.000, 3.000);

-- Mevcut test rezervasyonları (451: PENDING, 452: ACCEPTED)
INSERT INTO reservations (id, listing_id, buyer_id, seller_id, quantity_ton, unit_price_snapshot, buyer_note, status, expires_at)
VALUES
  (451, 402, 402, 401, 2.000, 20000.00, 'Bekleyen talep', 'PENDING',  now() + interval '12 hours'),
  (452, 403, 403, 401, 3.000, 21000.00, 'Kabul edilmiş talep', 'ACCEPTED', now() + interval '48 hours');

SELECT setval('reservations_id_seq', 470);
SELECT setval('listings_id_seq', 470);
