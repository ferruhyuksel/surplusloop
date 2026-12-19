INSERT INTO companies (id, name, tax_number, city, phone, company_type) VALUES
  (511, 'Satici Insaat 511', '5110000001', 'Izmir', '02325110001', 'CONTRACTOR'),
  (512, 'Alici Yapi 512',    '5120000002', 'Izmir', '02325120002', 'CONTRACTOR'),
  (513, 'Diger Firma 513',   '5130000003', 'Izmir', '02325130003', 'CONTRACTOR');

INSERT INTO users (id, email, password_hash, full_name, company_id, status) VALUES
  (511, 'seller511@test.local',   '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Seller 511',   511, 'ACTIVE'),
  (512, 'buyer512@test.local',    '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Buyer 512',    512, 'ACTIVE'),
  (513, 'outsider513@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Outsider 513', 513, 'ACTIVE');

INSERT INTO user_roles (user_id, role) VALUES
  (511, 'SELLER'),
  (512, 'BUYER'),
  (513, 'BUYER'),
  (513, 'SELLER');

INSERT INTO stored_files (id, original_name, content_type, size_bytes, storage_path, uploaded_by) VALUES
  (511, 'proof-511.pdf', 'application/pdf', 12345, 'test/proof-511.pdf', 511);

INSERT INTO listings (id, seller_id, company_id, title, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle) VALUES
  (511, 511, 511, 'O16 B500C Test Demir', 16, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN',
   true, 1.000, 21000.00, 'Izmir', 'Bornova', true, 'PUBLISHED');

INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES
  (511, 10.000, 4.000, 0.000);

INSERT INTO reservations (id, listing_id, buyer_id, seller_id, quantity_ton, unit_price_snapshot, status, expires_at) VALUES
  (511, 511, 512, 511, 4.000, 21000.00, 'ACCEPTED', now() + INTERVAL '48 hours');
