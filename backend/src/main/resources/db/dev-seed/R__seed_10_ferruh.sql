-- Ek D.1 — Şirketler ve kullanıcılar (sahibi Ferruh). Sadece dev profilinde yüklenir.
-- Demo şifresi: Demo1234
INSERT INTO companies (id, name, tax_number, city, phone, company_type) VALUES
  (1, 'Yıldız İnşaat',     '1111111111', 'İzmir',    '02320000001', 'CONTRACTOR'),
  (2, 'Ege Demir Ticaret', '2222222222', 'Manisa',   '02360000002', 'SUPPLIER'),
  (3, 'Kaya Yapı',         '3333333333', 'İzmir',    '02320000003', 'CONTRACTOR'),
  (4, 'Deniz Konut',       '4444444444', 'Aydın',    '02560000004', 'CONTRACTOR'),
  (5, 'Atlas Yapı',        '5555555555', 'İstanbul', '02120000005', 'OTHER')
ON CONFLICT (id) DO NOTHING;

INSERT INTO users (id, email, password_hash, full_name, company_id) VALUES
  (1, 'admin@surplusloop.test',   '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Platform Admin', NULL),
  (2, 'satici1@surplusloop.test', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Ahmet Yıldız',   1),
  (3, 'satici2@surplusloop.test', '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Mehmet Ege',     2),
  (4, 'alici1@surplusloop.test',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Ayşe Kaya',      3),
  (5, 'alici2@surplusloop.test',  '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Zeynep Deniz',   4),
  (6, 'karma@surplusloop.test',   '$2a$10$coT4m48VwWmUz4VQJVMd/.dt8NoqVoAHSYy9WD2YetY8v1v4J1NEe', 'Can Atlas',      5)
ON CONFLICT (id) DO NOTHING;

INSERT INTO user_roles (user_id, role) VALUES
  (1, 'ADMIN'),
  (2, 'SELLER'),
  (3, 'SELLER'),
  (4, 'BUYER'),
  (5, 'BUYER'),
  (6, 'BUYER'), (6, 'SELLER')
ON CONFLICT DO NOTHING;

SELECT setval('companies_id_seq', GREATEST(10000, (SELECT max(id) FROM companies)));
SELECT setval('users_id_seq',     GREATEST(10000, (SELECT max(id) FROM users)));
