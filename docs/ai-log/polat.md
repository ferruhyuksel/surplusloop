# AI Kullanım Kaydı — Polat

> Kural: Her AI kullanımı aynı gün kaydedilir; ilgili kod bloğunun üstüne `// AI-assisted: docs/ai-log/polat.md#AI-polat-NN` yorumu eklenir. Kişisel/gizli veri girilmez.
> Ekran görüntüleri: `docs/ai-log/screenshots/polat/` (ss1–ss13).


## AI-polat-01
- **Tarih:** 2026-12-18 (~19:15)
- **Araç / Model:** Claude (claude.ai, "Proje commit ve eksikler" sohbeti) — Claude Opus 5.5
- **Amaç:** Ekip arkadaşlarının commit'lerini anlamak ve projeyi hocanın isterleriyle karşılaştırmak.
- **Prompt:** "claude bunlar proje ödevimiz şuana kadar arkadaşlar commit etti onların commit ettiği yerleri bana detaylıca anlat ve projede eksik olan yerleri hocanın attığı word dosyasındaki isterlerle karşılaştır" (ekler: kurulum rehberi, stub bildirimi, Ferruh'un gün özeti, hocanın Word dosyası)
- **Yanıt özeti:** Repo klonlanıp git geçmişi incelendi: Ferruh, Emircan ve Seyyidziya'nın katkıları dosya bazında özetlendi. Eksikler hocanın isterleriyle tablo halinde karşılaştırıldı: use-case diyagramı, SRS, endüstri ziyareti, eksik modüller, AI log ekran görüntüleri.
- **Kullanım:** Kod yok; görev planlaması için bilgi.
- **Doğrulama:** Commit sayıları ve dosyalar GitHub'daki repo ile karşılaştırıldı.
- **Sorun/sınırlama:** PR ve Issue verilerine erişilemedi; değerlendirme sadece git geçmişine dayanıyor.
- **Ekran görüntüsü:** `ss1.png`
- **Kod konumu:** —

## AI-polat-02
- **Tarih:** 2026-12-18 (~19:22)
- **Araç / Model:** Claude (claude.ai) — Claude Opus 5.5
- **Amaç:** Kurulum için gereken programlar.
- **Prompt:** "tamamdır peki benim extra kurmam gereken bir program varmı"
- **Yanıt özeti:** JDK 21, Node 20/22, Docker Desktop, Git ve IDE yeterli; Maven ve PostgreSQL ayrıca kurulmuyor. WSL 2 ve PlantUML için Graphviz uyarıları yapıldı.
- **Kullanım:** Ortam kurulumu.
- **Doğrulama:** `java -version`, `node -v`, `docker version` komutlarıyla kontrol edildi.
- **Sorun/sınırlama:** —
- **Ekran görüntüsü:** `ss2.png`
- **Kod konumu:** —

## AI-polat-03
- **Tarih:** 2026-12-18 (~19:25)
- **Araç / Model:** Claude (claude.ai) — Claude Opus 5.5
- **Amaç:** PLAN.md Bölüm 12.3'e göre yazılacak fonksiyonlar ve dosya yapısı.
- **Prompt:** "yazmam gereken fonksiyonları ve oluşturmam gereken dosya yapısını ayrıca anlat"
- **Yanıt özeti:** Paket ve dosya ağacı, her sınıftaki metotlar, API uçları, test listesi ve önerilen çalışma sırası çıkarıldı.
- **Kullanım:** Mevcut kodun plana uygunluğunu kontrol için rehber.
- **Doğrulama:** PLAN.md ile karşılaştırıldı.
- **Sorun/sınırlama:** —
- **Ekran görüntüsü:** `ss3.png`, `ss4.png`
- **Kod konumu:** —

## AI-polat-04
- **Tarih:** 2026-12-18 (~19:30)
- **Araç / Model:** Claude (claude.ai) — Claude Opus 5.5
- **Amaç:** Observer, Specification ve Factory desenlerini anlamak ve projede nasıl kullanıldığını öğrenmek.
- **Prompt:** "observer specifacition factory methodun temel olarak ne yaptığını projede nasıl kullanabileceğimi cok detaylı bir şekilde anlat"
- **Yanıt özeti:** Her desen için problem, çözüm, roller ve projedeki yeri anlatıldı. `AFTER_COMMIT` ve testlerde transaction tuzağı açıklandı. Simple Factory ile GoF Factory Method arasındaki fark gösterildi: `NotificationChannelFactory` aslında bir Simple Factory.
- **Kullanım:** Sunuma hazırlık ve desen dokümanlarının (`docs/design/patterns/*.md`) kontrolü.
- **Doğrulama:** Açıklamalar mevcut kodla karşılaştırıldı.
- **Sorun/sınırlama:** Örnek `cityIs` kodunda `city.toLowerCase()` (varsayılan dil ayarı) kullanıldı. Bu, sonradan kodda bulunan Türkçe harf hatasının (AI-polat-05) aynısı; AI'ın örnek kodu da doğrulanmadan kullanılmamalı.
- **Ekran görüntüsü:** `ss5.png`, `ss6.png`, `ss7.png`, `ss8.png`
- **Kod konumu:** —

## AI-polat-05
- **Tarih:** 2026-12-18 (~19:33)
- **Araç / Model:** Claude (claude.ai) — Claude Opus 5.5
- **Amaç:** Modül kodunun (67 dosya) ayrıntılı incelenmesi.
- **Prompt:** "kodların son hali kodları en detayına kadar incele bir hata varsa bana bildir ve nasıl düzeltmem gerektiğinide anlat detaylıca olsun" (ek: `polat-son-hal.zip`)
- **Yanıt özeti:** Frontend lint ve build geçti. Bulunan sorunlar:
  1. `ListingMatchListener`'da tek bir alıcıdaki hata kalan alıcıların bildirimini engelliyor.
  2. Şehir karşılaştırması SQL (`lower`) ve Java (`equalsIgnoreCase`) tarafında Türkçe harflerde farklı sonuç veriyor.
  3. Fotoğraf URL'leri göreli; Vite proxy yok (ekip genelinde).
  4. Küçük konular: e-posta varsayılan kapalı, arama kutusunda debounce yok, kayıtlı aramada boy tipi görünmüyor, seed'de `ON CONFLICT` hedefi.
  5. AI log'un boş olduğu ve kodun tek parça halinde çok büyük olduğu belirtildi.
- **Kullanım:** Düzeltme listesi (AI-polat-06).
- **Doğrulama:** Bulgular kod okunarak ve repodaki kontratlarla karşılaştırılarak çıkarıldı.
- **Sorun/sınırlama:** AI ortamında Maven deposuna erişim yoktu; backend derlenip test edilemedi, inceleme sadece okuyarak yapıldı. Test raporundaki "110 test geçti" bilgisi AI tarafından doğrulanamadı; lokal `./mvnw verify` çalıştırmasıyla doğrulandı.
- **Ekran görüntüsü:** `ss9.png`
- **Kod konumu:** —

## AI-polat-06
- **Tarih:** 2026-12-18 (~19:46–19:50)
- **Araç / Model:** Claude (claude.ai) — Claude Opus 5.5
- **Amaç:** AI-polat-05'te bulunan iki hatanın düzeltilmesi.
- **Prompt:** "claude örnek factory observer specifaction methodları yaz benim kodumda kullanabileğim gibi" → "tamamdır şimdi bu değişiklikleri kodumda sen yap"
- **Yanıt özeti:**
  1. `ListingMatchListener.handle` her alıcıyı ayrı `try/catch` içinde işleyecek şekilde değiştirildi.
  2. `ListingSearchCriteria.normalizePlace` eklendi (Türkçe `toLowerCase`). `cityIs`/`districtIs` SQL'de `lower(translate(col,'İI','iı'))` kullanacak şekilde değiştirildi.
  3. 3 test eklendi (TC-SRC-34..36). Aydın ilanı için ayrı bir `turkish-city-fixture.sql` oluşturuldu. Test raporu ve design doc'taki sınırlama metni güncellendi.
  4. Factory için değişiklik gerekmedi.
- **Kullanım:** `ListingMatchListener.java` (`handle`), `ListingSearchCriteria.java` (`normalizePlace`, `matches` içindeki 2 satır), `ListingSearchSpecifications.java` (`cityIs`, `districtIs`, `normalizedPlace`), `ListingMatchListenerTest`, `SearchRulesConsistencyIT`, `turkish-city-fixture.sql`.
- **Doğrulama:** Lokal `./mvnw verify` ile doğrulanacak (TC-SRC-34..36).
- **Sorun/sınırlama:** Türkçe kurala göre İngilizce klavyeyle yazılan "IZMIR" "ızmır" olur ve eşleşmez; kalıcı çözüm sabit il listesi. AI değişiklikleri derlemeden yaptı; doğrulama lokal testlerle yapılmalı.
- **Ekran görüntüsü:** `ss10.png`, `ss11.png`, `ss12.png`, `ss13.png`
- **Kod konumu:** `// AI-assisted: docs/ai-log/polat.md#AI-polat-06` yorumlu bloklar

---

## LLM'in katkısı ve sınırlamaları (Polat)
- **Katkı:** Modül taslağının hızla çıkması, desenlerin anlaşılması, ekip durumunun hocanın isterleriyle karşılaştırılması, kod incelemesinde gözden kaçan hataların bulunması.
- **Yanlış kod:** Üretilen kod Spring transaction ayrıntısını atladı (TC-NTF-23, AI-polat-02). Örnek kodda Türkçe harf hatası vardı (AI-polat-04).
- **Doğrulanamayan çıktı:** AI bazı oturumlarda kodu derleyemedi; sonuçlar lokal testlerle doğrulandı.
- **Gizlilik:** Prompt'lara kişisel veya gizli veri girilmedi; yalnızca proje dosyaları paylaşıldı.
