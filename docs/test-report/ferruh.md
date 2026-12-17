# Test Raporu — Ferruh (Auth, User, Audit, File)

> Format: PLAN Bölüm 19.3. Ortam: JDK 21, Spring Boot 3.3.5, Testcontainers PostgreSQL 16, `./mvnw verify`.
> Sonuç (2026-12-17): **48 test (22 unit + 26 integration), hepsi ✅**. Hedef ≥ 14.
> JaCoCo satır kapsamı — Ferruh paketleri (`auth`, `user`, `audit`, `file`, `common`, `config`): **%89,5**;
> bu paketlerin servis katmanı (`*.application`): **%89,5** (hedef: %60 / servis %75).

| TC ID | FR | Tür | Senaryo | Beklenen | Durum | Sınıf#metot |
|---|---|---|---|---|---|---|
| TC-AUTH-01 | NFR-SEC-01 | Unit | Geçerli token userId ve rolleri taşır | aynı id/roller | ✅ | JwtServiceTest#validTokenRoundTripsUserIdAndRoles |
| TC-AUTH-02 | NFR-SEC-01 | Unit | Süresi dolmuş token | reddedilir | ✅ | JwtServiceTest#expiredTokenIsRejected |
| TC-AUTH-03 | NFR-SEC-01 | Unit | Başka anahtarla imzalı / bozuk token | reddedilir | ✅ | JwtServiceTest#tokenSignedWithAnotherKeyIsRejected, #garbageTokenIsRejected |
| TC-AUTH-04 | FR-AUTH-01 | Unit | Başarılı kayıt | şirket + kullanıcı + token, e-posta küçük harf | ✅ | AuthServiceTest#registerCreatesCompanyAndUserAndReturnsToken |
| TC-AUTH-05 | FR-AUTH-01 | Unit | Kayıtlı e-posta | 409 EMAIL_ALREADY_USED, kayıt yok | ✅ | AuthServiceTest#registerWithExistingEmailIs409 |
| TC-AUTH-06 | FR-AUTH-01 | Unit | Zayıf şifre (sadece harf / sadece rakam) | 400 WEAK_PASSWORD | ✅ | AuthServiceTest#registerWithWeakPasswordIs400 |
| TC-AUTH-07 | FR-AUTH-01 | Unit | Kayıtla ADMIN rolü | 400 INVALID_ROLES | ✅ | AuthServiceTest#registerCannotSelfAssignAdmin |
| TC-AUTH-08 | FR-AUTH-02 | Unit | Doğru şifreyle giriş / yanlış şifre ve olmayan e-posta | token / ikisi de aynı 401 mesajı | ✅ | AuthServiceTest#loginWithCorrectPasswordReturnsToken, #loginWithWrongPasswordOrUnknownEmailIs401WithSameMessage |
| TC-AUTH-09 | FR-AUTH-02 | Unit | Askıdaki kullanıcı girişi | 403 ACCOUNT_SUSPENDED | ✅ | AuthServiceTest#suspendedUserLoginIs403 |
| TC-AUTH-10 | FR-AUTH-02 | Unit | 5 hatalı denemeden sonra doğru şifre | 429 TOO_MANY_LOGIN_ATTEMPTS | ✅ | AuthServiceTest#fiveFailedAttemptsLockTheAccountEvenForCorrectPassword |
| TC-AUTH-11 | FR-AUTH-02 | Unit | Kilit 5 dk sonra açılır; başarılı giriş sayacı sıfırlar | sınır değerler | ✅ | LoginAttemptServiceTest (2) |
| TC-AUTH-12 | FR-AUTH-01/02 | Integration | register → login → /me (gerçek JWT) | 201, 200, profil doğru | ✅ | AuthControllerIT#registerThenLoginThenMe |
| TC-AUTH-13 | FR-AUTH-01 | Integration | Geçersiz kayıt formu | 400 + fieldErrors (email, company.taxNumber) | ✅ | AuthControllerIT#registerValidationErrorsReturnFieldErrors |
| TC-AUTH-14 | FR-AUTH-01 | Integration | Kayıtlı e-postayla kayıt | 409 | ✅ | AuthControllerIT#duplicateEmailIs409 |
| TC-AUTH-15 | FR-AUTH-02 | Integration | Yanlış şifre / askıdaki kullanıcı | 401 / 403 | ✅ | AuthControllerIT#wrongPasswordIs401AndSuspendedUserIs403 |
| TC-AUTH-16 | FR-AUTH-03 | Integration | Şifre değiştir → yeni şifreyle giriş | 204, 200 | ✅ | AuthControllerIT#changePasswordThenLoginWithNewPassword |
| TC-AUTH-17 | FR-AUTH-01 | Unit | Eşzamanlı kayıt: e-posta UNIQUE kısıtı (`users_email_key`) flush'ta patlar | 409 `EMAIL_ALREADY_USED` | ✅ | AuthServiceTest#concurrentDuplicateEmailMapsTo409EmailAlreadyUsed |
| TC-AUTH-18 | FR-AUTH-01 | Unit | Eşzamanlı kayıt: vergi no UNIQUE kısıtı (`companies_tax_number_key`) | 409 `TAX_NUMBER_ALREADY_USED` | ✅ | AuthServiceTest#concurrentDuplicateTaxNumberMapsTo409TaxNumberAlreadyUsed |
| TC-AUTH-19 | NFR-DATA-01 | Unit | Başka bir kısıt ihlali / cause'suz ihlal | Exception aynen yeniden fırlatılır (log + 500 ApiError), 409'a çevrilmez | ✅ | AuthServiceTest#otherIntegrityViolationsAreRethrownUnchanged |
| TC-AUTH-20 | FR-AUTH-01 | Integration | Koddaki kısıt adları gerçek PostgreSQL'deki adlarla aynı mı | Tekrarlı vergi no ve e-posta, doğru kısıt adıyla tanınır | ✅ | RegisterConstraintNamesIT#uniqueConstraintNamesMatchPostgres |
| TC-SEC-F1 | NFR-SEC-01 | Integration | Token yok / bozuk token | 401 ApiError | ✅ | SecurityIT#noTokenIs401, #invalidTokenIs401 |
| TC-SEC-F2 | NFR-SEC-01 | Integration | BUYER admin ucunu çağırır | 403 FORBIDDEN | ✅ | SecurityIT#buyerCannotUseAdminEndpoint |
| TC-SEC-F3 | FR-AUTH-02 | Integration | Askıya alınan kullanıcının eski token'ı | 401 | ✅ | SecurityIT#tokenOfSuspendedUserIsRejectedImmediately |
| TC-SEC-F4 | NFR-SEC-02 | Integration | Bozuk JSON | 400 MALFORMED_REQUEST ApiError | ✅ | SecurityIT#malformedJsonIs400ApiError |
| TC-USR-01 | FR-ADM-01 | Integration | Admin arama (büyük/küçük harf duyarsız, şirket adında) | doğru sayılar | ✅ | AdminUserControllerIT#adminSearchesUsers |
| TC-USR-02 | FR-ADM-01 | Integration | Askıya al → event + giriş engeli | SUSPENDED, UserSuspendedEvent, login 403 | ✅ | AdminUserControllerIT#suspendUserPublishesEventAndBlocksLogin |
| TC-USR-03 | FR-ADM-01 | Integration | Admin kendini askıya alır | 409 CANNOT_CHANGE_OWN_STATUS | ✅ | AdminUserControllerIT#adminCannotSuspendSelf |
| TC-USR-04 | FR-ADM-01 | Integration | Olmayan kullanıcı / geçersiz durum | 404 / 400 | ✅ | AdminUserControllerIT#unknownUserIs404AndInvalidStatusIs400 |
| TC-USR-05 | FR-AUTH-03 | Integration | Profil + şirket güncelle (vergi no değişmez) | 200 | ✅ | UserControllerIT#updateProfileAndCompany |
| TC-USR-06 | FR-AUTH-03 | Integration | Yanlış mevcut şifre / zayıf yeni şifre | 400 WRONG_CURRENT_PASSWORD / WEAK_PASSWORD | ✅ | UserControllerIT (2) |
| TC-AUD-01 | FR-AUD-01 | Unit | Kayıt saati Clock'tan, not 500 karaktere kırpılır | — | ✅ | AuditServiceImplTest#recordsTransitionWithClockTimeAndTruncatedNote |
| TC-AUD-02 | FR-AUD-01 | Unit | toStatus boş | ValidationException | ✅ | AuditServiceImplTest#missingToStatusIsRejected |
| TC-AUD-03 | FR-AUD-01 | Integration | Satıcı ilan geçmişini sırayla görür | 2 kayıt, aktör adı | ✅ | AuditControllerIT#sellerSeesListingHistoryInOrder |
| TC-AUD-04 | FR-AUD-01 | Integration | Alıcı rezervasyon/anlaşma geçmişi; SYSTEM aktörü | "Sistem" | ✅ | AuditControllerIT#buyerSeesReservationAndAgreementHistorySystemActorIsNamed |
| TC-AUD-05 | FR-AUD-01 | Integration | Taraf olmayan / ADMIN | 403 / 200 | ✅ | AuditControllerIT#nonPartyIs403AndAdminCanSeeEverything |
| TC-AUD-06 | FR-AUD-01 | Integration | Olmayan varlık / geçersiz tür / girişsiz | 404 / 400 / 401 | ✅ | AuditControllerIT#unknownEntityIs404AndBadTypeIs400AndAnonymousIs401 |
| TC-AUD-07 | NFR-DATA-02 | Integration | Çağıran rollback → kayıt yok; UPDATE → trigger reddeder | — | ✅ | AuditControllerIT#auditRecordJoinsCallerTransactionAndHistoryIsAppendOnly |
| TC-FILE-01 | FR-FILE-01 | Unit | Geçerli PNG → UUID adıyla diske | — | ✅ | LocalFileStorageServiceTest#validPngIsStoredUnderRandomName |
| TC-FILE-02 | FR-FILE-01 | Unit | .exe (ve .png'ye yeniden adlandırılmış exe) | 400 UNSUPPORTED_FILE_TYPE | ✅ | LocalFileStorageServiceTest#executableIsRejectedEvenIfRenamed |
| TC-FILE-03 | FR-FILE-01 | Unit | 6 MB dosya | 400 FILE_TOO_LARGE | ✅ | LocalFileStorageServiceTest#fileOverFiveMegabytesIsRejected |
| TC-FILE-04 | FR-FILE-01 | Unit | Sahte uzantı / yanlış Content-Type | 400 FILE_TYPE_MISMATCH | ✅ | LocalFileStorageServiceTest#extensionOrDeclaredTypeNotMatchingContentIsRejected |
| TC-FILE-05 | FR-FILE-01 | Unit | Boş dosya | 400 EMPTY_FILE | ✅ | LocalFileStorageServiceTest#emptyFileIsRejected |
| TC-FILE-06 | FR-FILE-01 | Unit | `../../etc/x.pdf` adı | sadece dosya adı kalır, dışarı yazılmaz | ✅ | LocalFileStorageServiceTest#pathTraversalInNameIsNeutralized |
| TC-FILE-07 | FR-FILE-01 | Integration | Görsel yükle → girişsiz indir | 201, 200 + nosniff | ✅ | FileControllerIT#uploadImageThenAnyoneCanDownloadIt |
| TC-FILE-08 | FR-FILE-01 | Integration | PDF belge girişsiz / girişli | 401 / 200 | ✅ | FileControllerIT#documentRequiresLogin |
| TC-FILE-09 | FR-FILE-01 | Integration | Girişsiz yükleme / exe | 401 / 400 | ✅ | FileControllerIT#anonymousUploadIs401AndBadFileIs400 |
| TC-FILE-10 | FR-FILE-01 | Integration | Olmayan dosya | 404 | ✅ | FileControllerIT#unknownFileIs404 |

Ek olarak kit testi `ContextLoadsIT` (6): tüm Ek A tabloları, varsayılan komisyon config'i, kontrat bean'leri, 401 ApiError, dev header, Swagger.

## Bulunan hatalar
| # | Hata | Nasıl bulundu | Düzeltme |
|---|---|---|---|
| 1 | İkinci IT sınıfından itibaren "Could not open JPA EntityManager" | `./mvnw verify` | Ek C.4'teki `@Container` yerine tekil Testcontainers container'ı |
| 2 | `/api/admin/users` `q` parametresi olmadan 500 (PostgreSQL null parametrenin tipini çözemedi) | AdminUserControllerIT | `null` yerine `""` ile sorgu |
| 3 | Sayısal olmayan `X-Dev-User-Id` → 500 | Kod incelemesi | Filtrede regex kontrolü |
| 4 | Docker 29 ile Testcontainers 1.19 bağlanamıyor (API 1.32) | İlk `verify` | Testcontainers 1.21.4 |

## Manuel kontrol (dev profili, gerçek PostgreSQL)
Ek D kullanıcılarıyla giriş, admin kullanıcı listesi (6), alici2'yi askıya alma → eski token 401 + giriş 403, kayıt (201,
yeni id 10001 → seed sequence'i doğru), CORS preflight `http://localhost:5173` → 200.

## Temiz kurulum testi (NFR-PORT-01, ≤ 15 dk)
2026-12-17, `develop` (#18 sonrası), sıfırdan `git clone`, boş Maven önbelleği:
| Adım | Süre |
|---|---|
| Klon | 5 sn |
| Backend `./mvnw package -DskipTests` (bağımlılıklar indirildi) | 1 dk 54 sn |
| Frontend `npm ci` + `npm run build` | 18 sn |
| `./mvnw verify` (unit + 32 IT) | 35 sn — hepsi ✅ |
JDK/Node/Docker kurulumu ve `postgres:16-alpine` imajının ilk indirmesi ölçüme dahil değil.
