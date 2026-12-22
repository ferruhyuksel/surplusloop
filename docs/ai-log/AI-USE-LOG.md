# Birleşik AI Kullanım Kaydı ve LLM Değerlendirmesi

Kaynak kayıtlar: `ferruh.md`, `seyyidziya.md`, `emircan.md`, `polat.md`, `furkan.md`, `yusuf.md`. Son güncelleme: 2026-12-22.

## 1. Özet tablo
| ID | Kişi | Tarih | Araç / Model | Amaç | Miktar | Doğrulama |
|---|---|---|---|---|---|---|
| AI-ferruh-01 | Ferruh | 2026-12-17 | Claude Code — Opus 5.5 | 1. Gün Kiti iskeleti | Çoğunlukla AI | derleme, CI, test |
| AI-ferruh-02 | Ferruh | 2026-12-17 | Claude Code — Opus 5.5 | Auth/JWT, kullanıcı, audit, dosya | Çoğunlukla AI | IT testleri, manuel dev kontrolü |
| AI-ferruh-03 | Ferruh | 2026-12-17 | Claude Code — Opus 5.5 | README, kurulum testi, yardımcılar | Çoğunlukla AI | sıfırdan klon testi |
| AI-ferruh-04 | Ferruh | 2026-12-17 | Claude Code — Opus 5.5 | PR #19 kod incelemesi | İnceleme | insan teyidi önerildi |
| AI-seyyidziya-01..05 | Seyyidziya | 2026-12-17 | Gemini | seed, diyagram, listing backend/frontend, PR düzeltmeleri | Çoğunlukla AI | CI, 31 test |
| AI-emircan-01..03 | Emircan | 2026-12-17 | Antigravity — Gemini | stock/reservation backend, testler, frontend | Çoğunlukla AI | 28 test, eşzamanlılık testi |
| AI-polat-01..06 | Polat | 2026-12-18 | Claude (claude.ai) — Opus 5.5 | proje inceleme, kurulum, desen öğrenme, modül kod incelemesi, 2 hata düzeltmesi | İnceleme + küçük düzeltme | lokal `./mvnw verify`, TC-SRC-34..36 |
| AI-furkan-01..05 | Furkan | 2026-12-20 | Gemini | sorumluluk analizi, entegrasyon planı, ortam kurulumu, commission/agreement backend + hata ayıklama, frontend ve doküman | Taslak + hata ayıklama | `./mvnw verify` 85/85, lint/build, CI yeşil |
| AI-yusuf-01..06 | Yusuf | 2026-12-21..22 | Claude Code — Sonnet 5.5 | dashboard, frontend, E2E/güvenlik, dokümanlar | Çoğunlukla AI | 327 test yeşil (verify), tsc/eslint |

## 2. Faydalar
- Sözleşme tabanlı iskelet (Ek A–E) hızla koda dönüştü; 6 kişilik ekip ilk günlerde bağımsız ilerledi.
- Test üretimi: sınır değer ve hata senaryoları (ör. `+0.001` ton taşması, 10 paralel alıcı) AI ile hızlı kapsandı.
- Tekrarlı işler (DTO, seed SQL, doküman şablonları) zaman kazandırdı.

## 3. Sınırlamalar — projeden gerçek örnekler
| Konu | Projeden örnek | Ekip önlemi |
|---|---|---|
| **Yanlış / eski bağımlılık** | Testcontainers 1.19.8, Docker 29 ile "API 1.32 too old" hatası verdi (AI-ferruh-01). | 1.21.4'e yükseltildi; CI'da doğrulandı. |
| **Yanlış kod (çalışma zamanı)** | Admin aramada `null` parametre PostgreSQL'de 500 verdi (AI-ferruh-02); axios varsayılan `Content-Type: application/json` dosyayı `{}` gönderdi (AI-ferruh-03). | Testle bulundu, düzeltildi; "açıklayamıyorsan merge etme" kuralı. |
| **Yanlış kod (sözleşme)** | `availableTon()` record metodu JSON'a yazılmadı (AI-emircan-01). | `StockResponse` DTO'su eklendi. |
| **Varsayım hatası** | E2E testinin ilk sürümü ilanı fotoğrafsız yayınlamaya çalıştı → 6 test düştü (AI-yusuf-03). | Gerçek API yanıtları okunup yardımcı düzeltildi. |
| **Yanlış kod (yerel ayar)** | AI'ın örnek `cityIs` kodu `toLowerCase()` kullandı; Türkçe harfli şehirlerde (ör. "Aydın") eşleşme bozuldu (AI-polat-04/05). | AI-polat-06'da düzeltildi, `TC-SRC-34..36` ile kapsandı; "AI örnek kodu doğrulanmadan kullanılmaz" kuralı. |
| **Yanlış test kurgusu** | `AgreementRollbackIT` ilk sürümü, `@Transactional(MANDATORY)` metodu transaction dışında mock'ladığı için düştü (AI-furkan-04). | Mock yerine veritabanında gerçek `EXPIRED` rezervasyonla test yeniden yazıldı. |
| **Ortam uyumsuzluğu** | Makinedeki JDK 25 ile Lombok derlenmedi (AI-yusuf-01). | JDK 21 sabitlendi. |
| **Halüsinasyon / tahmin** | İlk taslakta fotoğraf byte boyutları tahminiydi (AI-seyyidziya-01). | Gerçek dosyalarla güncellendi. |
| **Güvenlik** | Dev header (`X-Dev-User-Id`) yanlışlıkla prod'da açık kalırsa kimlik taklidi olur; `@Valid`, `@PreAuthorize`'dan önce çalışıp yetkisiz kullanıcıya alan hatası gösteriyor (TC-SEC bulgu #1). | Header yalnız dev/test profilinde; güvenlik testleri (`SecurityValidationIT`). |
| **Önyargı / sentetik içerik** | Demo ilan görselleri AI üretimi (AI-seyyidziya-02). | Sunumda "sentetik" olarak belirtilecek. |
| **Aşırı bağımlılık** | Birçok modül büyük ölçüde AI ile yazıldı; ekip üyesi kodu açıklayamayabilir. | Çapraz anlatım, ofis demosunda satır satır açıklama, AI log + `AI-assisted` yorumları. |
| **Doğrulanamayan çıktı** | Birkaç kayıtta Maven/Node lokalde çalıştırılamadı, "kurulumdan sonra çalıştırılacak" notu var; AI, Polat'ın "110 test geçti" bilgisini doğrulayamadı (AI-polat-05). | CI her PR'da çalışıyor; Sprint sonu entegrasyon günü. |

## 4. Ekip önlemleri
1. Her AI kullanımı aynı gün loglanır, prompt ve doğrulama yazılır.
2. AI çıktısı yalnızca **test + CI** geçince kabul edilir; "çalışıyor görünüyor" yeterli değildir.
3. Kod sahibi satır satır açıklayabilmelidir; açıklayamıyorsa merge edilmez.
4. Kişisel/gizli veri (paydaş kimliği, parola) AI'a verilmez; paydaş bulguları AI tarafından **uydurulmaz**.
5. Güvenlik-kritik yerler (auth, kilitleme, para) insan gözüyle ayrıca incelenir.
