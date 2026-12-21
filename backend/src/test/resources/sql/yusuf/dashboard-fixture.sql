-- =============================================================================
-- Test Fixture — Yusuf (Dashboard). ID aralığı: 600–699 (Bölüm 15.3)
-- Beklenen KPI'lar DashboardServiceIT / DashboardControllerIT içinde doğrulanır.
-- =============================================================================
INSERT INTO companies (id, name, tax_number, city, phone, company_type) VALUES
  (601, 'Yusuf Demir A.Ş.',  '6011111111', 'İzmir',  '05550000601', 'SUPPLIER'),
  (602, 'Dash Alıcı Ltd.',   '6022222222', 'İzmir',  '05550000602', 'CONTRACTOR'),
  (603, 'Ankara Yapı A.Ş.',  '6033333333', 'Ankara', '05550000603', 'CONTRACTOR');

INSERT INTO users (id, email, password_hash, full_name, company_id, status) VALUES
  (601, 'seller601@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Satıcı 601', 601, 'ACTIVE'),
  (602, 'buyer602@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Alıcı 602',  602, 'ACTIVE'),
  (603, 'admin603@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Admin 603',  601, 'ACTIVE'),
  (604, 'buyer604@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Alıcı 604',  603, 'ACTIVE'),
  (605, 'seller605@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Satıcı 605', 603, 'ACTIVE');

INSERT INTO user_roles (user_id, role) VALUES
  (601, 'SELLER'), (602, 'BUYER'), (603, 'ADMIN'), (604, 'BUYER'), (605, 'SELLER');

-- 601: PUBLISHED, Ø16 İzmir, toplam 10 / rezerve 3 / satılan 2 -> AVAILABLE
INSERT INTO listings (id, seller_id, company_id, title, diameter_mm, steel_grade, length_type, material_condition,
                      has_mill_certificate, min_order_ton, unit_price_try, city, district, ownership_declared,
                      lifecycle, published_at)
VALUES (601, 601, 601, 'Ø16 B500C İzmir', 16, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN', TRUE, 1.000, 21000.00,
        'İzmir', 'Bornova', TRUE, 'PUBLISHED', '2026-11-01 10:00:00+00');
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (601, 10.000, 3.000, 2.000);

-- 602: CLOSED, Ø12 Ankara, 5 ton hepsi satıldı -> SOLD
INSERT INTO listings (id, seller_id, company_id, title, diameter_mm, steel_grade, length_type, material_condition,
                      has_mill_certificate, min_order_ton, unit_price_try, city, district, ownership_declared,
                      lifecycle, published_at)
VALUES (602, 601, 601, 'Ø12 B420C Ankara', 12, 'B420C', 'STANDARD_12M', 'NEW_UNUSED', TRUE, 1.000, 20000.00,
        'Ankara', 'Çankaya', TRUE, 'CLOSED', '2026-10-01 10:00:00+00');
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (602, 5.000, 0.000, 5.000);

-- 603: DRAFT (satıcı toplamlarına girmemeli)
INSERT INTO listings (id, seller_id, company_id, title, diameter_mm, steel_grade, length_type, material_condition,
                      has_mill_certificate, min_order_ton, unit_price_try, city, district, ownership_declared, lifecycle)
VALUES (603, 601, 601, 'Ø10 B500C Taslak', 10, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN', FALSE, 1.000, 19000.00,
        'İzmir', 'Konak', FALSE, 'DRAFT');
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (603, 3.000, 0.000, 0.000);

-- 604: PUBLISHED, başka satıcı (605), 4 ton hepsi rezerve -> RESERVED
INSERT INTO listings (id, seller_id, company_id, title, diameter_mm, steel_grade, length_type, material_condition,
                      has_mill_certificate, min_order_ton, unit_price_try, city, district, ownership_declared,
                      lifecycle, published_at)
VALUES (604, 605, 603, 'Ø20 B500C Ankara', 20, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN', TRUE, 1.000, 22000.00,
        'Ankara', 'Yenimahalle', TRUE, 'PUBLISHED', '2026-11-10 10:00:00+00');
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (604, 4.000, 4.000, 0.000);

-- Rezervasyonlar
INSERT INTO reservations (id, listing_id, buyer_id, seller_id, quantity_ton, unit_price_snapshot, status, expires_at, created_at) VALUES
  (651, 601, 602, 601, 3.000, 21000.00, 'PENDING',   now() + interval '1 day', '2026-11-11 10:00:00+00'),
  (652, 601, 602, 601, 2.000, 21000.00, 'CONVERTED', NULL,                     '2026-11-03 10:00:00+00'),
  (653, 602, 604, 601, 5.000, 20000.00, 'CONVERTED', NULL,                     '2026-10-03 10:00:00+00'),
  (654, 604, 604, 605, 4.000, 22000.00, 'ACCEPTED',  now() + interval '1 day', '2026-11-11 10:00:00+00');
-- İlk rezervasyon süreleri: 601 -> 48 sa, 602 -> 48 sa, 604 -> 24 sa  => ortalama 40 sa

-- Anlaşmalar: 661 COMPLETED (FINAL komisyon), 662 DELIVERY_SCHEDULED (ESTIMATED komisyon)
INSERT INTO sale_agreements (id, reservation_id, listing_id, seller_id, buyer_id, quantity_ton, unit_price_try,
                             total_amount_try, delivery_method, planned_delivery_date, status, commission_amount_try,
                             agreed_at, completed_at, created_at)
VALUES
  (661, 652, 601, 601, 602, 2.000, 21000.00, 42000.00, 'SELLER_DELIVERS', current_date, 'COMPLETED', 1260.00,
   now() - interval '10 days', now() - interval '5 days', now() - interval '12 days'),
  (662, 653, 602, 601, 604, 5.000, 20000.00, 100000.00, 'BUYER_PICKUP', current_date, 'DELIVERY_SCHEDULED', 3000.00,
   now() - interval '40 days', NULL, now() - interval '41 days');

INSERT INTO commission_records (id, agreement_id, base_amount_try, commission_amount_try, strategy_type, parameters_json, payer, status) VALUES
  (661, 661, 42000.00, 1260.00, 'PERCENTAGE', '{"rate":0.03}', 'SELLER', 'FINAL'),
  (662, 662, 100000.00, 3000.00, 'PERCENTAGE', '{"rate":0.03}', 'SELLER', 'ESTIMATED');

-- Alıcı 602: 1 kayıtlı arama + 1 okunmamış + 1 okunmuş bildirim
INSERT INTO saved_searches (id, buyer_id, name, diameter_mm, active) VALUES (601, 602, 'Ø16 aramam', 16, TRUE);
INSERT INTO notifications (id, recipient_id, type, title, message, is_read) VALUES
  (601, 602, 'MATCH', 'Eşleşme', 'Yeni ilan', FALSE),
  (602, 602, 'MATCH', 'Eşleşme 2', 'Okunmuş', TRUE);
