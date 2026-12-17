-- Ferruh fixture (ID aralığı 100–199, Bölüm 15.3). Şifre: Demo1234
INSERT INTO companies (id, name, tax_number, city, phone, company_type) VALUES
  (101, 'Test İnşaat',  '1000000101', 'İzmir',  '02320000101', 'CONTRACTOR'),
  (102, 'Test Demir',   '1000000102', 'Manisa', '02360000102', 'SUPPLIER');

INSERT INTO users (id, email, password_hash, full_name, company_id, status) VALUES
  (100, 'admin100@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Test Admin',     NULL, 'ACTIVE'),
  (101, 'seller101@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Test Satıcı',    101,  'ACTIVE'),
  (102, 'buyer102@test.local',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Test Alıcı',     102,  'ACTIVE'),
  (103, 'banned103@test.local', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Askıdaki Alıcı', 102,  'SUSPENDED');

INSERT INTO user_roles (user_id, role) VALUES
  (100, 'ADMIN'), (101, 'SELLER'), (102, 'BUYER'), (103, 'BUYER');

SELECT setval('companies_id_seq', 1000);
SELECT setval('users_id_seq', 1000);
