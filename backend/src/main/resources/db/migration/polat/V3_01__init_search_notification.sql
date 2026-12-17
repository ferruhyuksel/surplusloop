CREATE TABLE saved_searches (
  id                    BIGSERIAL PRIMARY KEY,
  buyer_id              BIGINT       NOT NULL REFERENCES users(id),
  name                  VARCHAR(80)  NOT NULL,
  diameter_mm           INT,
  steel_grade           VARCHAR(10),
  material_condition    VARCHAR(30),
  length_type           VARCHAR(20),
  city                  VARCHAR(50),
  min_quantity_ton      NUMERIC(12,3),
  max_unit_price_try    NUMERIC(14,2),
  has_mill_certificate  BOOLEAN,
  active                BOOLEAN      NOT NULL DEFAULT TRUE,
  created_at            TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_saved_searches_active ON saved_searches(active);

CREATE TABLE notifications (
  id            BIGSERIAL PRIMARY KEY,
  recipient_id  BIGINT       NOT NULL REFERENCES users(id),
  type          VARCHAR(40)  NOT NULL,
  title         VARCHAR(150) NOT NULL,
  message       VARCHAR(500) NOT NULL,
  link          VARCHAR(200),
  ref_key       VARCHAR(80),          -- tekrar bildirimi önlemek için (ör. 'MATCH:1001:4')
  is_read       BOOLEAN      NOT NULL DEFAULT FALSE,
  created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_notifications_recipient ON notifications(recipient_id, is_read, created_at DESC);
CREATE UNIQUE INDEX ux_notifications_ref ON notifications(recipient_id, ref_key) WHERE ref_key IS NOT NULL;
