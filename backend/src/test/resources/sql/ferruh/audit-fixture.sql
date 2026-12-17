-- Ferruh audit fixture (ID 100–199). users-fixture.sql'den sonra yüklenir.
INSERT INTO listings (id, seller_id, company_id, title, diameter_mm, steel_grade, length_type, material_condition,
                      has_mill_certificate, min_order_ton, unit_price_try, city, district, ownership_declared, lifecycle, published_at)
VALUES (150, 101, 101, 'Test ilanı Ø16', 16, 'B500C', 'STANDARD_12M', 'SURPLUS_CLEAN', TRUE, 1, 21000, 'İzmir', 'Bornova', TRUE, 'PUBLISHED', now());

INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (150, 10, 0, 2);

INSERT INTO reservations (id, listing_id, buyer_id, seller_id, quantity_ton, unit_price_snapshot, status)
VALUES (160, 150, 102, 101, 2, 21000, 'CONVERTED');

INSERT INTO sale_agreements (id, reservation_id, listing_id, seller_id, buyer_id, quantity_ton, unit_price_try,
                             total_amount_try, delivery_method, planned_delivery_date, status)
VALUES (170, 160, 150, 101, 102, 2, 21000, 42000, 'BUYER_PICKUP', CURRENT_DATE + 3, 'AGREED');

INSERT INTO status_history (entity_type, entity_id, from_status, to_status, actor_user_id, note, occurred_at) VALUES
  ('LISTING',     150, NULL,       'DRAFT',     101,  NULL,              now() - interval '3 days'),
  ('LISTING',     150, 'DRAFT',    'PUBLISHED', 101,  NULL,              now() - interval '2 days'),
  ('RESERVATION', 160, NULL,       'PENDING',   102,  NULL,              now() - interval '1 day'),
  ('RESERVATION', 160, 'ACCEPTED', 'EXPIRED',   NULL, 'süre doldu',      now() - interval '1 hour'),
  ('AGREEMENT',   170, 'PROPOSED', 'AGREED',    102,  NULL,              now());
