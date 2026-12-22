# SurplusLoop — Yazılım Gereksinim Spesifikasyonu (SRS) v1

Sürüm: 1.0 taslak · Tarih: 2026-12-21 · Editör: Yusuf · Kaynak: `docs/PLAN.md` Bölüm 2, 7, 16

## 1. Giriş
### 1.1 Amaç
Bu belge SurplusLoop'un gereksinimlerini tanımlar. SurplusLoop; şantiyelerde ve depolarda artan **nervürlü inşaat demirini** yapılandırılmış ilanlarla satışa çıkaran, alıcının arayıp belirli bir miktarı **rezerve ettiği**, tarafların satış anlaşmasını kaydettiği ve işlemin belgelenmiş teslimat ile kapandığı bir pazaryeridir. Platform envanterin sahibi değildir; işlemi koordine eder ve yapılandırılabilir komisyon hesaplar.
### 1.2 Kapsam
Kapsam içi: kayıt/giriş, ilan, stok ve rezervasyon (eşzamanlılık güvenli), arama/karşılaştırma/kayıtlı arama, bildirim, anlaşma/teslimat/komisyon, panolar ve raporlar. Kapsam dışı: gerçek ödeme, kargo entegrasyonu, kısmi teslimat, iade, birden fazla kategori, mobil uygulama, gerçek e-posta.
### 1.3 Tanımlar
| Terim | Anlam |
|---|---|
| Rebar | Nervürlü inşaat demiri (çap 8–32 mm, B420C/B500C) |
| displayStatus | Kullanıcıya görünen ilan durumu: Taslak, Müsait, Rezerve, Satıldı, Yayından kalktı |
| GMV | Anlaşması yapılmış işlemlerin toplam tutarı |
| Rezervasyon | Belirli miktarın süreli (24 sa) ayrılması |
| Komisyon snapshot | Anlaşma anındaki komisyon kuralının işlemle saklanması |

## 2. Paydaşlar ve gereksinim toplama
**Yöntem:** Paydaşlarla yazılı (WhatsApp) görüşme; hocanın onayıyla ziyaret yerine mesajlaşma kabul edildi. Görüşmeler anonimdir, kimlik ve firma bilgisi kaydedilmez.

| Kod | Paydaş | Rol | Yöntem | Tarih | Durum |
|---|---|---|---|---|---|
| P-A | Müteahhit firma yetkilisi (Kocaeli) | Hem satıcı hem alıcı | WhatsApp, 8 soru | 2026-12-22 | Tamamlandı |
| P-B | *(görüşme yapılacak)* | | | | ☐ |
| P-C | *(görüşme yapılacak)* | | | | ☐ |

> Hedef en az 3 görüşme; şu an 1 tamamlandı. Aşağıdaki bulgular yalnız P-A'ya aittir, diğer görüşmelerle teyit edilecek.

### P-A bulguları (kendi sözleriyle özet)
1. Artan demiri önce kendi başka şantiyesine kaydırır, sonra tanıdık demirci/müteahhit/hurdacıya sorar. Satış ve alım **telefon trafiği ve kapalı WhatsApp grupları** üzerinden yürür; ilan sitelerine nadiren bakılır.
2. En büyük sorunlar: **nakliye/vinç maliyeti** (3–5 ton için ayrıca vinç ve kamyon), **zaman** (şantiye teslimi yaklaşınca demir ayak bağı olur) ve **ödeme güveni** (yükleyip ödemeyi beklemek).
3. Kalite kontrolü: fotoğraf yalnız fikir verir. Bakılanlar: tam boy mu parça mı, çap ve nervür, pas (hafif yüzey pası sorun değil, kabuk atan pas sorun), sertifika/irsaliye (yapı denetimli işte zorunlu), miktar **kantar fişiyle**.
4. Tipik miktar 2–10 ton; parça parça satış istenmez, **tek kalemde** satış tercih edilir.
5. Fiyat piyasa/fabrika ton fiyatının tam boy ve sıfır ayarında %10–15 altı; parça veya paslı ise hurda ile sıfır fiyat arası. **%2–3 komisyon**, platform alıcıyı bulup ödemeyi kantar fişi onayında garanti ederse ve nakliyeyi çözerse kabul; yalnız ilan sitesi gibi çalışırsa taraflar telefonu alıp dışarıda anlaşır.
6. Olmazsa olmazlar: **konum bazlı filtreleme**, net sınıflandırma (boy, çap, pas, irsaliye/sertifika, şantiyede vinç/forklift var mı), **güvenli ödeme (havuz hesabı)**.
7. Yaşanan sorunlar: (a) ~4 ton demir telefonla anlaşılan kişiye verildi, kantar fişinden sonra ödeme 3 hafta sürüncemede kaldı, kur ve fiyat değişince zarar edildi; (b) alıcı "3 ton 12'lik" diye geldi, yarısı 14'lük ve paslı çıktı, araç boş döndü, nakliye maliyeti satıcıda kaldı.

### Bulgu → gereksinim eşlemesi
| Bulgu | Etkilenen gereksinim | Durum |
|---|---|---|
| 3, 6: boy tipi, çap, pas durumu, sertifika net sınıflandırılmalı | FR-LST-01, FR-LST-02 (`length_type`, `material_condition`, `has_mill_certificate`) | ✔ Mevcut |
| 6: konum bazlı filtreleme | FR-SRC-01 (şehir filtresi) | ✔ Mevcut |
| 4: tek kalemde satış, küçük miktarla uğraşılmaz | FR-RSV-01 (min sipariş) | ✔ Mevcut; satıcı min siparişi toplam miktara eşitleyebilir |
| 7a, 7b: sözlü anlaşma yerine kayıtlı süreç, teslimat sonrası onay | FR-AGR-01..03, FR-AUD-01 | ✔ Mevcut |
| 3: miktarın kantar fişiyle kanıtı | FR-AGR-02 (teslimat kanıtı yükleme) | ◐ Kanıt yükleme var, "kantar fişi" türü ayrıca etiketlenmiyor |
| 6: şantiyede vinç/forklift var mı | FR-LST-01 | ✘ Yeni; ilan alanı yok, ileri sürüm |
| 2, 6: ödeme güveni (havuz hesabı) | — | ✘ Kapsam dışı (ödeme entegrasyonu yok); ileri sürüm önerisi |
| 5: komisyon yalnız değer katarsa kabul; platform dışına kaçma riski | FR-COM-01 | ◐ Komisyon var; kaçma riski sınırlama olarak kayıtlı |
| 2: nakliye/vinç maliyeti | FR-AGR-02 (teslimat sorumlusu seçimi) | ◐ Teslimatı kimin yaptığı kayıtlı; nakliye pazarı kapsam dışı |

**Görüşmenin etkisi:** Mevcut ilan şemasının (boy, pas, sertifika) doğru alanları seçtiği teyit edildi. Yeni öneriler: kantar fişi belge türü ve "şantiyede vinç/forklift" alanı. Ödeme güveni en çok vurgulanan ihtiyaçtı, ancak ödeme entegrasyonu kapsam dışı olduğu için ileri sürüm maddesi olarak bırakıldı.

## 3. Genel tanım
- **Roller:** SELLER (ilan açar), BUYER (arar, rezerve eder, satın alır), ADMIN (askıya alma, komisyon, platform panosu). Bir kullanıcı hem SELLER hem BUYER olabilir.
- **Varsayımlar:** tek kategori (rebar); miktar ton (3 ondalık), fiyat TL/ton; tek para birimi TL; rezervasyon süresi 24 saat.
- **Kısıtlar:** Java 21 / Spring Boot 3.3 / PostgreSQL 16 / React 18; modüler monolit; sözleşme tabanlı bağımsız modüller.
- **Kapsam dışı:** Bölüm 1.2.

## 4. Fonksiyonel gereksinimler
| ID | Gereksinim | Öncelik | Modül | Sahip |
|---|---|---|---|---|
| FR-AUTH-01 | Şirket bilgileriyle kayıt, BUYER/SELLER rol seçimi | Must | auth | Ferruh |
| FR-AUTH-02 | Giriş; askıdaki kullanıcı giremez | Must | auth | Ferruh |
| FR-AUTH-03 | Profil/şirket güncelleme | Should | user | Ferruh |
| FR-ADM-01 | Admin kullanıcı askıya alma/aktifleştirme | Must | user | Ferruh |
| FR-AUD-01 | Her durum değişikliği kim/ne zaman/gerekçe ile silinemez kayıt | Must | audit | Ferruh |
| FR-FILE-01 | Güvenli dosya yükleme (tip/boyut/içerik) | Must | file | Ferruh |
| FR-LST-01 | Spesifikasyon, sahiplik, miktar, durum, konum, fiyat içeren yapılandırılmış ilan | Must | listing | Seyyidziya |
| FR-LST-02 | İlana fotoğraf ve belge ekleme | Must | listing | Seyyidziya |
| FR-LST-03 | Taslak kaydetme, ön şartlar sağlanınca yayınlama | Must | listing | Seyyidziya |
| FR-LST-04 | Müsait/rezerve/satıldı/yayından kalktı durumunun gösterimi | Must | listing | Seyyidziya |
| FR-LST-05 | Geri çekme ve yeniden yayınlama | Should | listing | Seyyidziya |
| FR-STK-01 | Toplam/rezerve/satılan miktarların tutarlı tutulması | Must | stock | Emircan |
| FR-RSV-01 | min sipariş ≤ q ≤ müsait aralığında rezervasyon | Must | reservation | Emircan |
| FR-RSV-02 | Aynı miktarın eşzamanlı çift rezervasyonunun engellenmesi | Must | reservation | Emircan |
| FR-RSV-03 | Kabul/ret/iptal (gerekçeli) | Must | reservation | Emircan |
| FR-RSV-04 | Süresi dolan rezervasyonların otomatik düşmesi | Must | reservation | Emircan |
| FR-SRC-01 | Çap, sınıf, durum, boy, şehir, min miktar, max fiyat, sertifika filtreleri + sıralama | Must | search | Polat |
| FR-SRC-02 | 3 ilana kadar yan yana karşılaştırma | Should | search | Polat |
| FR-SRC-03 | Arama kriterlerini kaydetme | Should | search | Polat |
| FR-NTF-01 | Kayıtlı aramayla eşleşen yeni ilanda bildirim | Should | notification | Polat |
| FR-NTF-02 | Rezervasyon/işlem durum değişikliklerinde bildirim | Must | notification | Polat |
| FR-AGR-01 | Kabul edilmiş rezervasyondan anlaşma önerme, alıcı onayı | Must | agreement | Furkan |
| FR-AGR-02 | Teslimat planlama ve kanıtla kaydetme | Must | agreement | Furkan |
| FR-AGR-03 | Alıcı onayıyla işlemi tamamlama | Must | agreement | Furkan |
| FR-AGR-04 | Teslimattan önce gerekçeli iptal, miktarın geri dönmesi | Should | agreement | Furkan |
| FR-COM-01 | Yapılandırılabilir komisyon hesaplama ve gösterme | Must | commission | Furkan |
| FR-COM-02 | Admin komisyon değişikliği; geçmiş işlemler etkilenmez | Must | commission | Furkan |
| FR-DSH-01 | Satıcı/alıcı özet panosu | Should | dashboard | Yusuf |
| FR-DSH-02 | Admin platform istatistikleri + CSV | Should | dashboard | Yusuf |

Ayrıntılı kabul kriterleri: `docs/requirements/modules/<isim>.md`.

## 5. Use-case diyagramı ve açıklamaları
Diyagram: `docs/uml/yusuf-usecase-overall.puml`. Aktörler: Satıcı, Alıcı, Admin, Sistem. `<<include>>`: Rezerve et → Müsait miktarı doğrula; Anlaşmayı onayla → Komisyon hesapla. `<<extend>>`: Aramayı kaydet → Ara.

### UC-01 İlan yayınla (Satıcı) — FR-LST-01..03
- **Ön koşul:** SELLER rolü, aktif hesap, DRAFT ilan.
- **Ana akış:** (1) Satıcı ilan formunu doldurur, taslak kaydeder. (2) En az 1 fotoğraf ve sahiplik beyanı ekler. (3) "Yayınla"ya basar. (4) Sistem ön şartları doğrular, ilanı PUBLISHED yapar, `ListingPublishedEvent` yayınlar.
- **Alternatif/hata:** fotoğraf yok → 409 `PHOTO_REQUIRED`; sahiplik beyanı yok → reddedilir.
- **Son koşul:** İlan "Müsait" görünür; eşleşen kayıtlı aramalara bildirim gider.

### UC-02 Rezerve et (Alıcı) — FR-RSV-01/02
- **Ön koşul:** BUYER, aktif hesap, ilan PUBLISHED, kendi ilanı değil.
- **Ana akış:** (1) Alıcı miktar girer. (2) Sistem stok satırını kilitler. (3) min ≤ q ≤ müsait doğrulanır. (4) Rezervasyon PENDING (24 sa) oluşur, `reserved += q`. (5) Satıcıya bildirim.
- **Alternatif/hata:** min altı 409 `BELOW_MIN_ORDER`; müsaitten fazla 409 `INSUFFICIENT_QUANTITY`; aynı ilanda ikinci aktif rezervasyon 409; askıdaki hesap 403.
- **Eşzamanlılık:** iki alıcı aynı anda istediğinde biri başarılı, diğeri 409 alır; `reserved + sold ≤ total` her zaman korunur.

### UC-03 Rezervasyon kabul/ret (Satıcı) — FR-RSV-03
- **Ana akış:** Satıcı bekleyen rezervasyonu görür; kabul → ACCEPTED (süre uzar); ret → gerekçe zorunlu, REJECTED, stok geri.
- **Hata:** ilan sahibi olmayan satıcı 403; süresi dolmuş rezervasyon 409.

### UC-04 Anlaşma yap ve tamamla (Satıcı + Alıcı) — FR-AGR-01..03, FR-COM-01
- **Ana akış:** (1) Satıcı ACCEPTED rezervasyondan anlaşma önerir (fiyat, teslim yöntemi). (2) Komisyon önizlenir. (3) Alıcı onaylar → AGREED, rezervasyon CONVERTED, stok reserved→sold, komisyon snapshot. (4) Teslimat planlanır, kanıtla teslim kaydedilir. (5) Alıcı tamamlar → COMPLETED, komisyon FINAL.
- **Hata:** süresi dolan rezervasyondan anlaşma önerilemez; teslimattan önce iptal edilirse miktar geri döner.

### UC-05 Panoyu gör (Satıcı/Alıcı/Admin) — FR-DSH-01/02
- **Ana akış:** Kullanıcı panoyu açar; sistem yalnız kendi verisinden KPI ve son işlemleri üretir. Admin ek olarak platform istatistiklerini ve CSV raporunu görür.
- **Hata:** yanlış rol 403; kimliksiz 401.

### UC-06 Kullanıcıyı askıya al (Admin) — FR-ADM-01
- **Ana akış:** Admin kullanıcıyı askıya alır; kullanıcı giriş yapamaz, açık oturumu 401 alır, yeni rezervasyon/işlem yapamaz (403 `ACCOUNT_SUSPENDED`).

## 6. Fonksiyonel olmayan gereksinimler
| ID | Gereksinim | Sahip |
|---|---|---|
| NFR-SEC-01 | BCrypt, JWT, rol + sahiplik kontrolü; dev header yalnız dev/test profilinde | Ferruh |
| NFR-SEC-02 | Sunucu tarafı validasyon her uçta | Herkes |
| NFR-DATA-01 | `reserved + sold ≤ total` her koşulda (DB CHECK + kilit) | Emircan |
| NFR-DATA-02 | Durum geçmişi değiştirilemez (DB tetikleyici) | Ferruh |
| NFR-PERF-01 | 1.000 ilanla arama < 1 sn | Polat |
| NFR-USE-01 | Türkçe, responsive arayüz | Herkes |
| NFR-MAINT-01 | Yeni kategori/strateji/kanal mevcut kodu değiştirmeden eklenebilir | Herkes |
| NFR-TEST-01 | Kapsam ≥ %60 (servis ≥ %75) | Yusuf |
| NFR-PORT-01 | Docker + README ile ≤ 15 dk kurulum | Ferruh |

## 7. Veri gereksinimleri
ER diyagramı: `docs/uml/ferruh-er-diagram.puml`. Ana tablolar: `companies`, `users`, `user_roles`, `listings`, `listing_stocks`, `reservations`, `sale_agreements`, `deliveries`, `commission_configs`, `commission_records`, `saved_searches`, `notifications`, `status_history`, `stored_files`. Para `NUMERIC(14,2)`, ton `NUMERIC(12,3)`; Java'da `BigDecimal`.

## 8. İzlenebilirlik matrisi
| FR | Use-case | Modül | Test ID (örnek) |
|---|---|---|---|
| FR-AUTH-01/02, FR-ADM-01, FR-AUD-01, FR-FILE-01 | UC-06 | auth, user, audit, file | TC-AUTH-*, TC-USR-*, TC-AUD-*, TC-FILE-* (`test-report/ferruh.md`) |
| FR-LST-01..05 | UC-01 | listing | TC-LST-01..31 |
| FR-STK-01, FR-RSV-01..04 | UC-02, UC-03 | stock, reservation | TC-STK-01..08, TC-RSV-01..23 |
| FR-SRC-*, FR-NTF-* | — | search, notification | Polat'ın test raporu (hazırlanıyor) |
| FR-AGR-*, FR-COM-* | UC-04 | agreement, commission | Furkan'ın test raporu (hazırlanıyor) |
| FR-DSH-01/02 | UC-05 | dashboard | TC-DSH-01..20 |
| NFR-SEC-01/02 | UC-05, UC-06 | tüm modüller | TC-SEC-01..08 |
| UC-01→UC-04 akışı | UC-01..04 | tümü | TC-E2E-01..07 |
