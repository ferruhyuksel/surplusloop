INSERT INTO stored_files (id, original_name, content_type, size_bytes, storage_path, uploaded_by)
VALUES (9101, 'irsaliye-3001.pdf', 'application/pdf', 24576, 'seed/irsaliye-3001.pdf', 3)
ON CONFLICT (id) DO NOTHING;

INSERT INTO sale_agreements (
    id, reservation_id, listing_id, seller_id, buyer_id,
    quantity_ton, unit_price_try, total_amount_try,
    delivery_method, delivery_address, planned_delivery_date, terms,
    status, commission_strategy, commission_params_snapshot, commission_amount_try,
    agreed_at, completed_at
) VALUES
  (3001, 2003, 1008, 3, 4, 4.000, 20500.00, 82000.00,
   'SELLER_DELIVERS', 'Bornova Santiyesi, Izmir', CURRENT_DATE - 2, 'Kantar fisi ile teslim',
   'COMPLETED', 'PERCENTAGE', '{"rate":0.03}', 2460.00,
   now() - INTERVAL '5 days', now() - INTERVAL '1 day'),
  (3002, 2004, 1006, 6, 5, 5.000, 21500.00, 107500.00,
   'SELLER_DELIVERS', 'Efeler Santiyesi, Aydin', CURRENT_DATE + 3, 'Pazarlikli birim fiyat',
   'DELIVERY_SCHEDULED', 'PERCENTAGE', '{"rate":0.03}', 3225.00,
   now() - INTERVAL '2 days', NULL),
  (3003, 2005, 1011, 3, 4, 3.000, 20900.00, 62700.00,
   'BUYER_PICKUP', NULL, CURRENT_DATE + 4, 'Depodan alici teslim alacak',
   'AGREED', 'PERCENTAGE', '{"rate":0.03}', 1881.00,
   now() - INTERVAL '1 day', NULL)
ON CONFLICT (id) DO NOTHING;

INSERT INTO deliveries (
    id, agreement_id, scheduled_date, carrier_name, vehicle_plate,
    delivered_at, delivered_quantity_ton, proof_file_id, receiver_name, notes
) VALUES
  (3101, 3001, CURRENT_DATE - 2, 'Ege Nakliyat', '35 KLM 456',
   now() - INTERVAL '2 days', 4.000, 9101, 'Ayse Kaya', 'Eksiksiz teslim alindi'),
  (3102, 3002, CURRENT_DATE + 3, 'Ege Nakliyat', '35 ABC 123',
   NULL, NULL, NULL, NULL, NULL)
ON CONFLICT (id) DO NOTHING;

INSERT INTO commission_records (
    id, agreement_id, base_amount_try, commission_amount_try,
    strategy_type, parameters_json, payer, status
) VALUES
  (3201, 3001, 82000.00,  2460.00, 'PERCENTAGE', '{"rate":0.03}', 'SELLER', 'FINAL'),
  (3202, 3002, 107500.00, 3225.00, 'PERCENTAGE', '{"rate":0.03}', 'SELLER', 'ESTIMATED'),
  (3203, 3003, 62700.00,  1881.00, 'PERCENTAGE', '{"rate":0.03}', 'SELLER', 'ESTIMATED')
ON CONFLICT (id) DO NOTHING;

INSERT INTO status_history (id, entity_type, entity_id, from_status, to_status, actor_user_id, note, occurred_at) VALUES
  (9401, 'AGREEMENT', 3001, NULL,                 'PROPOSED',           3, NULL, now() - INTERVAL '6 days'),
  (9402, 'AGREEMENT', 3001, 'PROPOSED',           'AGREED',             4, NULL, now() - INTERVAL '5 days'),
  (9403, 'AGREEMENT', 3001, 'AGREED',             'DELIVERY_SCHEDULED', 3, NULL, now() - INTERVAL '4 days'),
  (9404, 'AGREEMENT', 3001, 'DELIVERY_SCHEDULED', 'DELIVERED',          3, NULL, now() - INTERVAL '2 days'),
  (9405, 'AGREEMENT', 3001, 'DELIVERED',          'COMPLETED',          4, NULL, now() - INTERVAL '1 day'),
  (9406, 'AGREEMENT', 3002, NULL,                 'PROPOSED',           6, NULL, now() - INTERVAL '3 days'),
  (9407, 'AGREEMENT', 3002, 'PROPOSED',           'AGREED',             5, NULL, now() - INTERVAL '2 days'),
  (9408, 'AGREEMENT', 3002, 'AGREED',             'DELIVERY_SCHEDULED', 6, NULL, now() - INTERVAL '1 day'),
  (9409, 'AGREEMENT', 3003, NULL,                 'PROPOSED',           3, NULL, now() - INTERVAL '2 days'),
  (9410, 'AGREEMENT', 3003, 'PROPOSED',           'AGREED',             4, NULL, now() - INTERVAL '1 day')
ON CONFLICT (id) DO NOTHING;

SELECT setval('sale_agreements_id_seq',    GREATEST((SELECT COALESCE(MAX(id), 1) FROM sale_agreements),    10000));
SELECT setval('deliveries_id_seq',         GREATEST((SELECT COALESCE(MAX(id), 1) FROM deliveries),         10000));
SELECT setval('commission_records_id_seq', GREATEST((SELECT COALESCE(MAX(id), 1) FROM commission_records), 10000));
