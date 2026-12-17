CREATE TABLE commission_configs (
  id               BIGSERIAL PRIMARY KEY,
  strategy_type    VARCHAR(30) NOT NULL CHECK (strategy_type IN ('PERCENTAGE','TIERED','FIXED_PLUS_PERCENTAGE')),
  parameters_json  TEXT        NOT NULL,
  payer            VARCHAR(10) NOT NULL CHECK (payer IN ('SELLER','BUYER','SPLIT')),
  active           BOOLEAN     NOT NULL DEFAULT FALSE,
  valid_from       TIMESTAMPTZ NOT NULL DEFAULT now(),
  created_by       BIGINT REFERENCES users(id)
);
CREATE UNIQUE INDEX ux_commission_single_active ON commission_configs(active) WHERE active;

-- Varsayılan config (dev seed değil, her ortamda gerekli)
INSERT INTO commission_configs (strategy_type, parameters_json, payer, active)
VALUES ('PERCENTAGE', '{"rate":0.03}', 'SELLER', TRUE);

CREATE TABLE sale_agreements (
  id                        BIGSERIAL PRIMARY KEY,
  reservation_id            BIGINT        NOT NULL REFERENCES reservations(id),
  listing_id                BIGINT        NOT NULL REFERENCES listings(id),
  seller_id                 BIGINT        NOT NULL REFERENCES users(id),
  buyer_id                  BIGINT        NOT NULL REFERENCES users(id),
  quantity_ton              NUMERIC(12,3) NOT NULL,
  unit_price_try            NUMERIC(14,2) NOT NULL CHECK (unit_price_try > 0),
  total_amount_try          NUMERIC(14,2) NOT NULL,
  delivery_method           VARCHAR(20)   NOT NULL CHECK (delivery_method IN ('SELLER_DELIVERS','BUYER_PICKUP')),
  delivery_address          VARCHAR(250),
  planned_delivery_date     DATE          NOT NULL,
  terms                     TEXT,
  status                    VARCHAR(25)   NOT NULL CHECK (status IN ('PROPOSED','AGREED','DELIVERY_SCHEDULED','DELIVERED','COMPLETED','CANCELLED')),
  commission_strategy       VARCHAR(30),
  commission_params_snapshot TEXT,
  commission_amount_try     NUMERIC(14,2),
  cancel_reason             VARCHAR(500),
  agreed_at                 TIMESTAMPTZ,
  completed_at              TIMESTAMPTZ,
  version                   BIGINT        NOT NULL DEFAULT 0,
  created_at                TIMESTAMPTZ   NOT NULL DEFAULT now(),
  updated_at                TIMESTAMPTZ   NOT NULL DEFAULT now()
);
CREATE UNIQUE INDEX ux_active_agreement ON sale_agreements(reservation_id) WHERE status <> 'CANCELLED';
CREATE INDEX ix_agreements_parties ON sale_agreements(seller_id, buyer_id, status);

CREATE TABLE deliveries (
  id                      BIGSERIAL PRIMARY KEY,
  agreement_id            BIGINT        NOT NULL UNIQUE REFERENCES sale_agreements(id),
  scheduled_date          DATE,
  carrier_name            VARCHAR(100),
  vehicle_plate           VARCHAR(15),
  delivered_at            TIMESTAMPTZ,
  delivered_quantity_ton  NUMERIC(12,3),
  proof_file_id           BIGINT REFERENCES stored_files(id),
  receiver_name           VARCHAR(100),
  notes                   VARCHAR(500)
);

CREATE TABLE commission_records (
  id                     BIGSERIAL PRIMARY KEY,
  agreement_id           BIGINT        NOT NULL UNIQUE REFERENCES sale_agreements(id),
  base_amount_try        NUMERIC(14,2) NOT NULL,
  commission_amount_try  NUMERIC(14,2) NOT NULL,
  strategy_type          VARCHAR(30)   NOT NULL,
  parameters_json        TEXT          NOT NULL,
  payer                  VARCHAR(10)   NOT NULL,
  status                 VARCHAR(10)   NOT NULL CHECK (status IN ('ESTIMATED','FINAL','VOIDED')),
  calculated_at          TIMESTAMPTZ   NOT NULL DEFAULT now()
);
