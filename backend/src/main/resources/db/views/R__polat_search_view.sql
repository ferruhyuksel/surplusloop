-- Arama görünümü (Polat). Seyyidziya'nın entity'sine dokunmadan listings + listing_stocks + companies birleşimi.
CREATE OR REPLACE VIEW v_listing_search AS
SELECT l.id, l.seller_id, c.name AS seller_company_name, l.title, l.description,
       l.diameter_mm, l.steel_grade, l.length_type, l.avg_length_m, l.material_condition,
       l.has_mill_certificate, l.city, l.district, l.unit_price_try, l.min_order_ton,
       l.lifecycle, l.published_at,
       s.total_ton, s.reserved_ton, s.sold_ton,
       (s.total_ton - s.reserved_ton - s.sold_ton) AS available_ton,
       (SELECT p.file_id FROM listing_photos p WHERE p.listing_id = l.id ORDER BY p.sort_order LIMIT 1) AS cover_photo_file_id
FROM listings l
JOIN listing_stocks s ON s.listing_id = l.id
JOIN companies c ON c.id = l.company_id;
