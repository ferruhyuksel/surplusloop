-- =============================================================================
-- Test Fixture — Seyyidziya (İlan Modülü)
-- ID aralığı kuralı (Bölüm 15.3): 200–299 (Ek D demo ID'leri kullanılmaz!)
-- =============================================================================

INSERT INTO companies (id, name, tax_number, city, phone, company_type) VALUES
  (201, 'Test İnşaat A.Ş.', '2011111111', 'İzmir', '05550000201', 'CONTRACTOR'),
  (202, 'Diğer Firma Ltd.', '2022222222', 'Ankara', '05550000202', 'SUPPLIER');

INSERT INTO users (id, email, password_hash, full_name, company_id, status) VALUES
  (201, 'seller201@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Test Satıcı', 201, 'ACTIVE'),
  (202, 'other202@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Diğer Kullanıcı', 202, 'ACTIVE'),
  (203, 'admin203@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Test Admin', 201, 'ACTIVE');

INSERT INTO user_roles (user_id, role) VALUES
  (201, 'SELLER'),
  (202, 'SELLER'),
  (202, 'BUYER'),
  (203, 'ADMIN');

INSERT INTO stored_files (id, original_name, content_type, size_bytes, storage_path, uploaded_by) VALUES
  (210, 'fixture-rebar.jpg', 'image/jpeg', 12000, 'uploads/test/fixture-rebar.jpg', 201);

-- 201: PUBLISHED (rezerve yok, geri çekilebilir)
INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle, published_at)
VALUES (201, 201, 201, 'Ø16 B500C Yayınlı İlan', 'Açıklama', 16, 'B500C', 'STANDARD_12M',
        'SURPLUS_CLEAN', TRUE, 2.000, 21500.00, 'İzmir', 'Bornova', TRUE, 'PUBLISHED', now());
INSERT INTO listing_photos (id, listing_id, file_id, sort_order) VALUES (211, 201, 210, 0);
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (201, 10.000, 0.000, 0.000);

-- 202: DRAFT (foto var, sahiplik onaylı, yayınlanmaya hazır)
INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle)
VALUES (202, 201, 201, 'Ø12 B420C Taslak İlan', 'Taslak açıklama', 12, 'B420C', 'STANDARD_12M',
        'NEW_UNUSED', TRUE, 1.000, 20000.00, 'İzmir', 'Karşıyaka', TRUE, 'DRAFT');
INSERT INTO listing_photos (id, listing_id, file_id, sort_order) VALUES (212, 202, 210, 0);
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (202, 5.000, 0.000, 0.000);

-- 203: PUBLISHED (aktif rezervasyon var, geri çekilemez -> 409)
INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle, published_at)
VALUES (203, 201, 201, 'Ø20 B500C Rezerveli İlan', 'Rezerve var', 20, 'B500C', 'STANDARD_12M',
        'SURPLUS_CLEAN', FALSE, 1.000, 21000.00, 'Manisa', 'Yunusemre', TRUE, 'PUBLISHED', now());
INSERT INTO listing_photos (id, listing_id, file_id, sort_order) VALUES (213, 203, 210, 0);
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (203, 8.000, 3.000, 0.000);

SELECT setval('listings_id_seq', 250);
SELECT setval('listing_photos_id_seq', 250);
SELECT setval('listing_documents_id_seq', 250);
SELECT setval('stored_files_id_seq', 250);
