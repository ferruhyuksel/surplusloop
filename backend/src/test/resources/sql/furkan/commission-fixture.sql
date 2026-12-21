INSERT INTO companies (id, name, tax_number, city, phone, company_type) VALUES
  (501, 'Furkan Test Satici AS', '5010000001', 'Izmir', '02325010001', 'CONTRACTOR'),
  (502, 'Furkan Test Alici AS',  '5020000002', 'Izmir', '02325020002', 'CONTRACTOR');

INSERT INTO users (id, email, password_hash, full_name, company_id, status) VALUES
  (500, 'admin500@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Admin 500',  NULL, 'ACTIVE'),
  (501, 'seller501@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Seller 501', 501,  'ACTIVE'),
  (502, 'buyer502@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Buyer 502',  502,  'ACTIVE');

INSERT INTO user_roles (user_id, role) VALUES
  (500, 'ADMIN'),
  (501, 'SELLER'),
  (502, 'BUYER');

INSERT INTO listings (id, seller_id, company_id, title, diameter_mm, steel_grade, length_type,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle) VALUES
  (501, 501, 501, 'Test Rebar 501', 16, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN',
   true, 1.000, 20000.00, 'Izmir', 'Bornova', true, 'PUBLISHED');

INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES
  (501, 10.000, 0.000, 4.000);

INSERT INTO reservations (id, listing_id, buyer_id, seller_id, quantity_ton, unit_price_snapshot, status) VALUES
  (501, 501, 502, 501, 4.000, 20000.00, 'CONVERTED');

INSERT INTO sale_agreements (id, reservation_id, listing_id, seller_id, buyer_id, quantity_ton,
                             unit_price_try, total_amount_try, delivery_method, planned_delivery_date,
                             status, commission_strategy, commission_params_snapshot, commission_amount_try) VALUES
  (501, 501, 501, 501, 502, 4.000, 20000.00, 80000.00, 'BUYER_PICKUP', CURRENT_DATE + 3,
   'COMPLETED', 'PERCENTAGE', '{"rate":0.03}', 2400.00);

INSERT INTO commission_records (id, agreement_id, base_amount_try, commission_amount_try,
                                strategy_type, parameters_json, payer, status) VALUES
  (501, 501, 80000.00, 2400.00, 'PERCENTAGE', '{"rate":0.03}', 'SELLER', 'FINAL');
