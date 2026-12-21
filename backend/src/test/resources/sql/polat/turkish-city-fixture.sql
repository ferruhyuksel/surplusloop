-- =============================================================================
-- Ek fixture — Polat (TC-SRC-35..36). search-fixture.sql'den SONRA çalışır.
-- Adında "ı" geçen bir şehir: SQL (Specification) ve bellek (Matcher) Türkçe harflerde aynı sonucu vermeli.
-- Ayrı dosyada tutuldu: ListingSearchIT'deki toplam sayı ve sıralama beklentileri değişmesin.
-- =============================================================================
INSERT INTO listings (id, seller_id, company_id, title, description, diameter_mm, steel_grade, length_type, avg_length_m,
                      material_condition, has_mill_certificate, min_order_ton, unit_price_try,
                      city, district, ownership_declared, lifecycle, published_at) VALUES
  (311, 302, 302, 'Ø18 B500C Aydın', 'Türkçe harf testi', 18, 'B500C', 'STANDARD_12M', NULL,
   'SURPLUS_CLEAN', FALSE, 1.000, 20000.00, 'Aydın', 'Efeler', TRUE, 'PUBLISHED', now() - interval '1 hour');

INSERT INTO listing_stocks (listing_id, total_ton, reserved_ton, sold_ton) VALUES (311, 4.000, 0.000, 0.000);
