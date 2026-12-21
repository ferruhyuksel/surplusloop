-- =============================================================================
-- SurplusLoop Dev Seed — Polat (Kayıtlı arama ve bildirim)
-- Ek D.5 ile birebir. Bağımlılık: R__seed_10_ferruh.sql (users 1..6)
-- Tüm INSERT'ler idempotent (ON CONFLICT DO NOTHING).
-- =============================================================================

INSERT INTO saved_searches (id, buyer_id, name, diameter_mm, steel_grade, city, min_quantity_ton, max_unit_price_try, active)
VALUES
  (4001, 4, 'İzmir Ø16 B500C', 16, 'B500C', 'İzmir', 5.000, NULL,      TRUE),
  (4002, 5, 'Ucuz Ø12',        12, NULL,    NULL,    NULL,  21000.00, TRUE)
ON CONFLICT (id) DO NOTHING;

INSERT INTO notifications (id, recipient_id, type, title, message, link, ref_key, is_read, created_at)
VALUES
  (5001, 3, 'RESERVATION_CREATED',   'Yeni rezervasyon talebi',        'İlanınız için 3 ton rezervasyon talebi geldi.',                   '/my/incoming-reservations', 'RSV_CREATED:2001',     FALSE, now() - interval '3 days'),
  (5002, 5, 'RESERVATION_ACCEPTED',  'Rezervasyonunuz kabul edildi',   'Satıcı rezervasyon talebinizi kabul etti. Anlaşma önerisini bekleyin.', '/my/reservations',     'RSV_ACCEPTED:2002',    TRUE,  now() - interval '2 days'),
  (5003, 4, 'TRANSACTION_COMPLETED', 'İşlem tamamlandı',               'Satış işlemi başarıyla tamamlandı.',                              '/agreements/3001',          'TXN_COMPLETED:3001:B', TRUE,  now() - interval '2 days'),
  (5004, 3, 'TRANSACTION_COMPLETED', 'İşlem tamamlandı',               'Satış işlemi başarıyla tamamlandı.',                              '/agreements/3001',          'TXN_COMPLETED:3001:S', FALSE, now() - interval '2 days'),
  (5005, 5, 'DELIVERY_SCHEDULED',    'Teslimat planlandı',             'Teslimat yakında planlandı.',                                     '/agreements/3002',          'DLV_SCHEDULED:3002:seed', FALSE, now() - interval '1 day'),
  (5006, 3, 'AGREEMENT_CONFIRMED',   'Anlaşma onaylandı',              'Alıcı satış anlaşmasını onayladı. Teslimatı planlayabilirsiniz.', '/agreements/3003',          'AGR_CONFIRMED:3003',   FALSE, now() - interval '1 day')
ON CONFLICT (id) DO NOTHING;

SELECT setval('saved_searches_id_seq', GREATEST(10000, (SELECT max(id) FROM saved_searches)));
SELECT setval('notifications_id_seq',  GREATEST(10000, (SELECT max(id) FROM notifications)));
