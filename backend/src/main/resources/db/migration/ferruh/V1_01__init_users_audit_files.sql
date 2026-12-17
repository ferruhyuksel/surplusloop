CREATE TABLE companies (
  id            BIGSERIAL PRIMARY KEY,
  name          VARCHAR(150) NOT NULL,
  tax_number    VARCHAR(10)  NOT NULL UNIQUE,
  city          VARCHAR(50)  NOT NULL,
  phone         VARCHAR(20)  NOT NULL,
  company_type  VARCHAR(30)  NOT NULL CHECK (company_type IN ('CONTRACTOR','SUPPLIER','OTHER')),
  created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
  updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE users (
  id             BIGSERIAL PRIMARY KEY,
  email          VARCHAR(120) NOT NULL UNIQUE,
  password_hash  VARCHAR(100) NOT NULL,
  full_name      VARCHAR(100) NOT NULL,
  company_id     BIGINT REFERENCES companies(id),
  status         VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE','SUSPENDED')),
  created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
  updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE user_roles (
  user_id  BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
  role     VARCHAR(20) NOT NULL CHECK (role IN ('BUYER','SELLER','ADMIN')),
  PRIMARY KEY (user_id, role)
);

CREATE TABLE stored_files (
  id             BIGSERIAL PRIMARY KEY,
  original_name  VARCHAR(255) NOT NULL,
  content_type   VARCHAR(100) NOT NULL,
  size_bytes     BIGINT       NOT NULL,
  storage_path   VARCHAR(500) NOT NULL,
  uploaded_by    BIGINT REFERENCES users(id),
  uploaded_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE status_history (
  id             BIGSERIAL PRIMARY KEY,
  entity_type    VARCHAR(30)  NOT NULL CHECK (entity_type IN ('LISTING','RESERVATION','AGREEMENT')),
  entity_id      BIGINT       NOT NULL,
  from_status    VARCHAR(30),
  to_status      VARCHAR(30)  NOT NULL,
  actor_user_id  BIGINT REFERENCES users(id),      -- NULL = SYSTEM
  note           VARCHAR(500),
  occurred_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);
CREATE INDEX ix_status_history_entity ON status_history(entity_type, entity_id, occurred_at);

-- status_history değiştirilemez: UPDATE/DELETE engeli
CREATE OR REPLACE FUNCTION prevent_history_change() RETURNS trigger AS $$
BEGIN RAISE EXCEPTION 'status_history is append-only'; END; $$ LANGUAGE plpgsql;
CREATE TRIGGER trg_status_history_immutable BEFORE UPDATE OR DELETE ON status_history
  FOR EACH ROW EXECUTE FUNCTION prevent_history_change();
