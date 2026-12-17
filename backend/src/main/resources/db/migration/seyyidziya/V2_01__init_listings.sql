CREATE TABLE listings (
  id                    BIGSERIAL PRIMARY KEY,
  seller_id             BIGINT        NOT NULL REFERENCES users(id),
  company_id            BIGINT        NOT NULL REFERENCES companies(id),
  title                 VARCHAR(120)  NOT NULL,
  description           TEXT,
  diameter_mm           INT           NOT NULL CHECK (diameter_mm IN (8,10,12,14,16,18,20,22,25,28,32)),
  steel_grade           VARCHAR(10)   NOT NULL CHECK (steel_grade IN ('B420C','B500C')),
  length_type           VARCHAR(20)   NOT NULL CHECK (length_type IN ('STANDARD_12M','CUT_PIECES')),
  avg_length_m          NUMERIC(5,2),
  material_condition    VARCHAR(30)   NOT NULL CHECK (material_condition IN ('NEW_UNUSED','SURPLUS_CLEAN','LIGHT_SURFACE_RUST','BENT_OR_CUT')),
  has_mill_certificate  BOOLEAN       NOT NULL DEFAULT FALSE,
  min_order_ton         NUMERIC(12,3) NOT NULL CHECK (min_order_ton > 0),
  unit_price_try        NUMERIC(14,2) NOT NULL CHECK (unit_price_try > 0),
  city                  VARCHAR(50)   NOT NULL,
  district              VARCHAR(50)   NOT NULL,
  address_line          VARCHAR(250),
  latitude              NUMERIC(9,6),
  longitude             NUMERIC(9,6),
  ownership_declared    BOOLEAN       NOT NULL DEFAULT FALSE,
  lifecycle             VARCHAR(20)   NOT NULL DEFAULT 'DRAFT' CHECK (lifecycle IN ('DRAFT','PUBLISHED','WITHDRAWN','CLOSED')),
  published_at          TIMESTAMPTZ,
  version               BIGINT        NOT NULL DEFAULT 0,
  created_at            TIMESTAMPTZ   NOT NULL DEFAULT now(),
  updated_at            TIMESTAMPTZ   NOT NULL DEFAULT now(),
  CONSTRAINT chk_cut_length CHECK (length_type <> 'CUT_PIECES' OR (avg_length_m BETWEEN 0.5 AND 12))
);
CREATE INDEX ix_listings_lifecycle ON listings(lifecycle);
CREATE INDEX ix_listings_search ON listings(diameter_mm, steel_grade, city);
CREATE INDEX ix_listings_price ON listings(unit_price_try);
CREATE INDEX ix_listings_seller ON listings(seller_id);

CREATE TABLE listing_photos (
  id          BIGSERIAL PRIMARY KEY,
  listing_id  BIGINT NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
  file_id     BIGINT NOT NULL REFERENCES stored_files(id),
  sort_order  INT    NOT NULL DEFAULT 0
);

CREATE TABLE listing_documents (
  id          BIGSERIAL PRIMARY KEY,
  listing_id  BIGINT      NOT NULL REFERENCES listings(id) ON DELETE CASCADE,
  file_id     BIGINT      NOT NULL REFERENCES stored_files(id),
  doc_type    VARCHAR(30) NOT NULL CHECK (doc_type IN ('MILL_CERTIFICATE','OWNERSHIP_PROOF','OTHER'))
);
