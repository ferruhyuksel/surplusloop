# Modül Gereksinimleri — Auth, User, Audit, File (Ferruh)

> Format: FR → açıklama, ön koşul, ana akış, alternatif/hata akışı, kabul kriteri (PLAN Bölüm 13).

## FR-AUTH-01 — Kayıt (Must)
- **Açıklama:** Kullanıcı şirket bilgileriyle kayıt olur, BUYER ve/veya SELLER rolü seçer.
- **Ön koşul:** Giriş yapılmamış.
- **Ana akış:** `/register` → ad, e-posta, şifre, rol(ler), şirket (ad, vergi no, şehir, telefon, tip) → `POST /api/auth/register`
  → şirket + kullanıcı oluşur → token döner → kullanıcı panosuna yönlenir.
- **Hata akışları:**
  | Durum | Sonuç |
  |---|---|
  | E-posta formatı / boş alan / vergi no 10 hane değil | 400 `VALIDATION_ERROR` + `fieldErrors` |
  | Şifre < 8, harf veya rakam yok | 400 `WEAK_PASSWORD` |
  | Rol yok veya ADMIN | 400 `INVALID_ROLES` |
  | E-posta kayıtlı | 409 `EMAIL_ALREADY_USED` |
  | Vergi no kayıtlı | 409 `TAX_NUMBER_ALREADY_USED` |
- **Kabul:** Yeni kullanıcı kayıttan sonra giriş yapmış olur; ADMIN rolü kayıtla alınamaz.

## FR-AUTH-02 — Giriş (Must)
- **Ana akış:** e-posta + şifre → `POST /api/auth/login` → `{token, user}` → menü role göre açılır.
- **Hata akışları:** yanlış e-posta veya şifre → 401 `INVALID_CREDENTIALS` (hangisinin yanlış olduğu söylenmez);
  askıda → 403 `ACCOUNT_SUSPENDED`; aynı e-postaya 5 başarısız deneme → 5 dk 429 `TOO_MANY_LOGIN_ATTEMPTS`.
- **Kabul:** Askıdaki kullanıcı giremez; askıya alındığı anda mevcut oturumu da 401 alır.

## FR-AUTH-03 — Profil ve şirket güncelleme (Should)
- **Ana akış:** `/profile` → Profil / Şirket / Şifre sekmeleri → `PUT /api/users/me`, `PUT /api/users/me/password`.
- **Kurallar:** e-posta ve vergi no değiştirilemez; şifre değişiminde mevcut şifre doğrulanır (400 `WRONG_CURRENT_PASSWORD`).

## FR-ADM-01 — Kullanıcı askıya alma / etkinleştirme (Must)
- **Ön koşul:** ADMIN.
- **Ana akış:** `/admin/users` → arama (e-posta, ad, şirket) → "Askıya al" → onay → `PATCH /api/admin/users/{id}/status`.
- **Yan etki:** `UserSuspendedEvent` (Polat: bildirim).
- **Hata akışları:** kendini askıya alma → 409 `CANNOT_CHANGE_OWN_STATUS`; ADMIN değil → 403; kullanıcı yok → 404.

## FR-AUD-01 — Değiştirilemez durum geçmişi (Must)
- **Açıklama:** İlan, rezervasyon, anlaşma durum değişiklikleri kim / ne zaman / (varsa) gerekçe ile kaydedilir.
- **Ana akış:** modüller `AuditService.record(...)` çağırır (aynı transaction). Ekranlarda `<StatusTimeline>` →
  `GET /api/audit/{LISTING|RESERVATION|AGREEMENT}/{id}`.
- **Erişim:** sadece taraflar (ilan sahibi; rezervasyon/anlaşma alıcısı veya satıcısı) ve ADMIN; diğerleri 403.
- **Kabul:** Kayıt güncellenemez/silinemez (DB trigger); işlem geri alınırsa kayıt da oluşmaz.

## FR-FILE-01 — Güvenli dosya yükleme (Must)
- **Ana akış:** `POST /api/files` (multipart, giriş gerekli) → `StoredFileInfo{id,...}`; modüller id'yi kendi tablolarına bağlar.
- **Kurallar:**
  | Kural | Hata |
  |---|---|
  | Boş dosya | 400 `EMPTY_FILE` |
  | > 5 MB | 400 `FILE_TOO_LARGE` |
  | İçerik JPEG/PNG/PDF değil (magic bytes) | 400 `UNSUPPORTED_FILE_TYPE` |
  | Uzantı veya Content-Type içerikle uyuşmuyor | 400 `FILE_TYPE_MISMATCH` |
- **İndirme:** `GET /api/files/{id}` — görseller herkese açık, PDF belgeler giriş gerektirir.

## İlgili NFR
- **NFR-SEC-01:** BCrypt, JWT, rol + sahiplik kontrolü; dev header sadece dev/test profilinde.
- **NFR-DATA-02:** durum geçmişi değiştirilemez.
- **NFR-PORT-01:** Docker + README ile ≤ 15 dk kurulum.

## Validasyon tablosu (kayıt formu)
| Alan | Kural | Frontend (zod) | Backend |
|---|---|---|---|
| email | zorunlu, e-posta, ≤ 120 | ✔ | `@Email @Size` |
| password | 8–72, ≥1 harf, ≥1 rakam | ✔ | `PasswordPolicy` |
| fullName | zorunlu, ≤ 100 | ✔ | `@NotBlank @Size` |
| roles | ≥1, BUYER/SELLER | ✔ | `INVALID_ROLES` |
| company.taxNumber | tam 10 rakam, tekil | ✔ | `@Pattern` + 409 |
| company.phone | `+?[0-9 ]{10,20}` | ✔ | `@Pattern` |
| company.companyType | CONTRACTOR / SUPPLIER / OTHER | ✔ | enum |
