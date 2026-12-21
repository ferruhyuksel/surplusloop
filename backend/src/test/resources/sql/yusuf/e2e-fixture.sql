-- E2E fixture — Yusuf (ID 680–689). Akış testleri API üzerinden ilan/rezervasyon üretir; burada yalnız kullanıcılar var.
INSERT INTO companies (id, name, tax_number, city, phone, company_type) VALUES
  (681, 'E2E Satıcı Demir', '6811111111', 'İzmir', '05550000681', 'SUPPLIER'),
  (682, 'E2E Alıcı İnşaat', '6822222222', 'İzmir', '05550000682', 'CONTRACTOR');

INSERT INTO users (id, email, password_hash, full_name, company_id, status) VALUES
  (681, 'e2e-seller@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'E2E Satıcı',   681, 'ACTIVE'),
  (682, 'e2e-buyer1@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'E2E Alıcı 1',  682, 'ACTIVE'),
  (683, 'e2e-buyer2@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'E2E Alıcı 2',  682, 'ACTIVE'),
  (684, 'e2e-admin@test.local',   '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'E2E Admin',    681, 'ACTIVE'),
  (685, 'e2e-seller2@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'E2E Satıcı 2', 682, 'ACTIVE');

INSERT INTO user_roles (user_id, role) VALUES
  (681, 'SELLER'), (682, 'BUYER'), (683, 'BUYER'), (684, 'ADMIN'), (685, 'SELLER');
