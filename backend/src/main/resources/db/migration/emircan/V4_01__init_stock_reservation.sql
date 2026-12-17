CREATE TABLE listing_stocks (
  listing_id    BIGINT        PRIMARY KEY REFERENCES listings(id) ON DELETE CASCADE,
  total_ton     NUMERIC(12,3) NOT NULL CHECK (total_ton > 0 AND total_ton <= 1000),
  reserved_ton  NUMERIC(12,3) NOT NULL DEFAULT 0,
  sold_ton      NUMERIC(12,3) NOT NULL DEFAULT 0,
  version       BIGINT        NOT NULL DEFAULT 0,
  updated_at    TIMESTAMPTZ   NOT NULL DEFAULT now(),
  CONSTRAINT chk_stock_non_negative CHECK (reserved_ton >= 0 AND sold_ton >= 0),
  CONSTRAINT chk_stock_not_oversold CHECK (reserved_ton + sold_ton <= total_ton)
);

CREATE TABLE reservations (
  id                   BIGSERIAL PRIMARY KEY,
  listing_id           BIGINT        NOT NULL REFERENCES listings(id),
  buyer_id             BIGINT        NOT NULL REFERENCES users(id),
  seller_id            BIGINT        NOT NULL REFERENCES users(id),
  quantity_ton         NUMERIC(12,3) NOT NULL CHECK (quantity_ton > 0),
  unit_price_snapshot  NUMERIC(14,2) NOT NULL,
  buyer_note           VARCHAR(500),
  status               VARCHAR(20)   NOT NULL CHECK (status IN ('PENDING','ACCEPTED','REJECTED','CANCELLED','EXPIRED','CONVERTED')),
  expires_at           TIMESTAMPTZ,
  decided_at           TIMESTAMPTZ,
  decision_reason      VARCHAR(500),
  version              BIGINT        NOT NULL DEFAULT 0,
  created_at           TIMESTAMPTZ   NOT NULL DEFAULT now(),
  updated_at           TIMESTAMPTZ   NOT NULL DEFAULT now(),
  CONSTRAINT chk_not_own_listing CHECK (buyer_id <> seller_id)
);
CREATE UNIQUE INDEX ux_active_reservation ON reservations(listing_id, buyer_id) WHERE status IN ('PENDING','ACCEPTED');
CREATE INDEX ix_reservations_expiry ON reservations(status, expires_at);
CREATE INDEX ix_reservations_buyer ON reservations(buyer_id);
CREATE INDEX ix_reservations_seller ON reservations(seller_id);
