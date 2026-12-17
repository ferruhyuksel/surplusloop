-- =============================================================================
-- SurplusLoop Dev Seed — Emircan (Stok & Rezervasyon Modülü)
-- Dosya: backend/src/main/resources/db/dev-seed/R__seed_30_emircan.sql
-- Bağımlılık: R__seed_10_ferruh.sql (users 1..6), R__seed_20_seyyidziya.sql (listings 1001..1011)
-- Tüm INSERT'ler idempotent (ON CONFLICT DO NOTHING).
-- =============================================================================

-- 1) İlan stokları (Ek D.2 ile birebir: listing_id 1001–1011)
INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton)
VALUES
  (1001, 10.000, 0.000, 0.000),
  (1002,  4.500, 2.000, 0.000),
  (1003, 25.000, 5.000, 0.000),
  (1004,  2.000, 0.000, 0.000),
  (1005,  6.000, 0.000, 0.000),
  (1006, 15.000, 0.000, 5.000),
  (1007,  3.250, 0.000, 0.000),
  (1008,  8.000, 0.000, 4.000),
  (1009, 12.000, 0.000, 0.000),
  (1010,  5.000, 0.000, 0.000),
  (1011,  3.000, 0.000, 3.000)
ON CONFLICT (listing_id) DO NOTHING;

-- 2) Demo rezervasyonlar (Ek D.3 ile birebir: ID 2001–2006)
INSERT INTO reservations (
  id, listing_id, buyer_id, seller_id,
  quantity_ton, unit_price_snapshot, buyer_note,
  status, expires_at, decided_at, decision_reason,
  created_at, updated_at
) VALUES
  (2001, 1003, 4, 3, 5.000, 21200.00,
   'Bornova şantiyesi için hafta sonu yükleme planlıyoruz.',
   'PENDING', now() + interval '20 hours', NULL, NULL,
   now() - interval '4 hours', now() - interval '4 hours'),

  (2002, 1002, 5, 2, 2.000, 20800.00,
   'Kendi aracımızla teslim alabiliriz.',
   'ACCEPTED', now() + interval '60 hours', now() - interval '12 hours', NULL,
   now() - interval '18 hours', now() - interval '12 hours'),

  (2003, 1008, 4, 3, 4.000, 20500.00,
   'Turgutlu depodan teslim.',
   'CONVERTED', NULL, now() - interval '10 days', NULL,
   now() - interval '12 days', now() - interval '10 days'),

  (2004, 1006, 5, 6, 5.000, 21800.00,
   'Temel demiri ihtiyacı için acil talep.',
   'CONVERTED', NULL, now() - interval '5 days', NULL,
   now() - interval '7 days', now() - interval '5 days'),

  (2005, 1011, 4, 3, 3.000, 20900.00,
   'Kalan tüm stok için talep.',
   'CONVERTED', NULL, now() - interval '4 days', NULL,
   now() - interval '6 days', now() - interval '4 days'),

  (2006, 1001, 5, 2, 3.000, 21500.00,
   'Fiyat teyidi bekliyoruz.',
   'EXPIRED', now() - interval '1 day', now() - interval '1 day', 'Süre doldu',
   now() - interval '2 days', now() - interval '1 day')
ON CONFLICT (id) DO NOTHING;

-- 3) Rezervasyon durum geçmişi (Ek D.6 — sabit ID 2201–2214)
INSERT INTO status_history (id, entity_type, entity_id, from_status, to_status, actor_user_id, note, occurred_at)
VALUES
  (2201, 'RESERVATION', 2001, NULL, 'PENDING', 4, 'Bornova şantiyesi için hafta sonu yükleme planlıyoruz.', now() - interval '4 hours'),

  (2202, 'RESERVATION', 2002, NULL, 'PENDING', 5, 'Kendi aracımızla teslim alabiliriz.', now() - interval '18 hours'),
  (2203, 'RESERVATION', 2002, 'PENDING', 'ACCEPTED', 2, 'Satıcı tarafından kabul edildi', now() - interval '12 hours'),

  (2204, 'RESERVATION', 2003, NULL, 'PENDING', 4, 'Turgutlu depodan teslim.', now() - interval '12 days'),
  (2205, 'RESERVATION', 2003, 'PENDING', 'ACCEPTED', 3, 'Satıcı tarafından kabul edildi', now() - interval '11 days'),
  (2206, 'RESERVATION', 2003, 'ACCEPTED', 'CONVERTED', 4, 'Satış anlaşmasına dönüştü', now() - interval '10 days'),

  (2207, 'RESERVATION', 2004, NULL, 'PENDING', 5, 'Temel demiri ihtiyacı için acil talep.', now() - interval '7 days'),
  (2208, 'RESERVATION', 2004, 'PENDING', 'ACCEPTED', 6, 'Satıcı tarafından kabul edildi', now() - interval '6 days'),
  (2209, 'RESERVATION', 2004, 'ACCEPTED', 'CONVERTED', 5, 'Satış anlaşmasına dönüştü', now() - interval '5 days'),

  (2210, 'RESERVATION', 2005, NULL, 'PENDING', 4, 'Kalan tüm stok için talep.', now() - interval '6 days'),
  (2211, 'RESERVATION', 2005, 'PENDING', 'ACCEPTED', 3, 'Satıcı tarafından kabul edildi', now() - interval '5 days'),
  (2212, 'RESERVATION', 2005, 'ACCEPTED', 'CONVERTED', 4, 'Satış anlaşmasına dönüştü', now() - interval '4 days'),

  (2213, 'RESERVATION', 2006, NULL, 'PENDING', 5, 'Fiyat teyidi bekliyoruz.', now() - interval '2 days'),
  (2214, 'RESERVATION', 2006, 'PENDING', 'EXPIRED', NULL, 'Süre doldu', now() - interval '1 day')
ON CONFLICT (id) DO NOTHING;

-- 4) Sequence'leri 10000'e çek (Ek D kuralı)
SELECT setval('reservations_id_seq', GREATEST(10000, COALESCE((SELECT MAX(id) FROM reservations), 1)));
SELECT setval('status_history_id_seq', GREATEST(10000, COALESCE((SELECT MAX(id) FROM status_history), 1)));
