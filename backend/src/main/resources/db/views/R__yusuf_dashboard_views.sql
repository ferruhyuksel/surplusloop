-- =============================================================================
-- Dashboard VIEW'leri — sahibi Yusuf (Bölüm 12.2-B). Yalnızca okuma.
-- Repeatable migration: sütun değişikliklerinde CREATE OR REPLACE yetmediği için
-- önce (bağımlılık sırasının tersiyle) DROP, sonra yeniden oluşturulur.
-- =============================================================================
DROP VIEW IF EXISTS v_dash_monthly;
DROP VIEW IF EXISTS v_dash_agreements;
DROP VIEW IF EXISTS v_dash_seller_listings;
DROP VIEW IF EXISTS v_dash_city_distribution;
DROP VIEW IF EXISTS v_dash_diameter_demand;
DROP VIEW IF EXISTS v_dash_reservations;
DROP VIEW IF EXISTS v_dash_first_reservation;
DROP VIEW IF EXISTS v_dash_buyer_counters;
DROP VIEW IF EXISTS v_dash_platform_counts;

-- İlan + stok + hesaplanmış displayStatus (ListingStatusResolver ile aynı kural, Bölüm 7.1)
CREATE VIEW v_dash_seller_listings AS
SELECT l.id AS listing_id, l.seller_id, l.title, l.city, l.diameter_mm, l.lifecycle, l.published_at,
       COALESCE(s.total_ton, 0)    AS total_ton,
       COALESCE(s.reserved_ton, 0) AS reserved_ton,
       COALESCE(s.sold_ton, 0)     AS sold_ton,
       CASE
         WHEN l.lifecycle = 'DRAFT'     THEN 'DRAFT'
         WHEN l.lifecycle = 'WITHDRAWN' THEN 'WITHDRAWN'
         WHEN l.lifecycle = 'CLOSED'    THEN 'SOLD'
         WHEN COALESCE(s.sold_ton, 0) >= COALESCE(s.total_ton, 0) AND COALESCE(s.total_ton, 0) > 0 THEN 'SOLD'
         WHEN COALESCE(s.total_ton, 0) - COALESCE(s.reserved_ton, 0) - COALESCE(s.sold_ton, 0) <= 0
              AND COALESCE(s.reserved_ton, 0) > 0 THEN 'RESERVED'
         ELSE 'AVAILABLE'
       END AS display_status
FROM listings l
LEFT JOIN listing_stocks s ON s.listing_id = l.id;

-- Anlaşma + komisyon + taraf isimleri
CREATE VIEW v_dash_agreements AS
SELECT a.id AS agreement_id, a.listing_id, l.title AS listing_title,
       a.seller_id, COALESCE(sc.name, su.full_name) AS seller_name,
       a.buyer_id,  COALESCE(bc.name, bu.full_name) AS buyer_name,
       a.quantity_ton, a.unit_price_try, a.total_amount_try, a.status,
       COALESCE(cr.commission_amount_try, a.commission_amount_try) AS commission_amount_try,
       cr.status AS commission_status,
       a.agreed_at, a.completed_at, a.created_at
FROM sale_agreements a
JOIN listings l   ON l.id = a.listing_id
JOIN users su     ON su.id = a.seller_id
LEFT JOIN companies sc ON sc.id = su.company_id
JOIN users bu     ON bu.id = a.buyer_id
LEFT JOIN companies bc ON bc.id = bu.company_id
LEFT JOIN commission_records cr ON cr.agreement_id = a.id;

-- Son 12 ay (boş aylar 0 ile gelir): anlaşması yapılmış (AGREED ve sonrası) işlemler
CREATE VIEW v_dash_monthly AS
SELECT to_char(m.month, 'YYYY-MM') AS month,
       COUNT(a.agreement_id) AS deal_count,
       COALESCE(SUM(a.total_amount_try), 0) AS volume_try,
       COALESCE(SUM(CASE WHEN a.commission_status IS DISTINCT FROM 'VOIDED' THEN a.commission_amount_try END), 0) AS commission_try
FROM generate_series(date_trunc('month', now()) - interval '11 months', date_trunc('month', now()), interval '1 month') AS m(month)
LEFT JOIN v_dash_agreements a
       ON date_trunc('month', a.agreed_at) = m.month
      AND a.status IN ('AGREED', 'DELIVERY_SCHEDULED', 'DELIVERED', 'COMPLETED')
GROUP BY m.month;

-- Yayına alınmış/satılmış ilanların şehir dağılımı
CREATE VIEW v_dash_city_distribution AS
SELECT city, COUNT(*) AS listing_count, COALESCE(SUM(total_ton), 0) AS total_ton
FROM v_dash_seller_listings
WHERE lifecycle IN ('PUBLISHED', 'CLOSED')
GROUP BY city;

-- Rezervasyon (alıcı/satıcı panoları + çap talebi)
CREATE VIEW v_dash_reservations AS
SELECT r.id AS reservation_id, r.listing_id, l.diameter_mm, r.buyer_id, r.seller_id,
       r.quantity_ton, r.status, r.created_at
FROM reservations r
JOIN listings l ON l.id = r.listing_id;

-- En çok rezerve edilen çaplar (iptal/ret/süre dolmuş sayılmaz)
CREATE VIEW v_dash_diameter_demand AS
SELECT diameter_mm, COUNT(*) AS reservation_count, SUM(quantity_ton) AS reserved_ton
FROM v_dash_reservations
WHERE status IN ('PENDING', 'ACCEPTED', 'CONVERTED')
GROUP BY diameter_mm;

-- Yayından ilk rezervasyona geçen süre
CREATE VIEW v_dash_first_reservation AS
SELECT l.id AS listing_id, l.published_at, MIN(r.created_at) AS first_reserved_at
FROM listings l
JOIN reservations r ON r.listing_id = l.id
WHERE l.published_at IS NOT NULL
GROUP BY l.id, l.published_at;

-- Alıcı panosu sayaçları
CREATE VIEW v_dash_buyer_counters AS
SELECT u.id AS user_id,
       (SELECT COUNT(*) FROM saved_searches s WHERE s.buyer_id = u.id AND s.active) AS saved_searches,
       (SELECT COUNT(*) FROM notifications n WHERE n.recipient_id = u.id AND NOT n.is_read) AS unread_notifications
FROM users u;

-- Platform sayaçları (tek satır)
CREATE VIEW v_dash_platform_counts AS
SELECT (SELECT COUNT(*) FROM users)     AS user_count,
       (SELECT COUNT(*) FROM companies) AS company_count;
