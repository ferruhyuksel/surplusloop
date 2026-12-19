# Modül Gereksinimleri: Arama ve Bildirim (`search`, `notification`)

- **Sahip:** Polat
- **Backend paketleri:** `com.surplusloop.search`, `com.surplusloop.notification` (`contracts.notification`)
- **Frontend:** `features/search`, `features/notification`
- **Tablolar:** `saved_searches`, `notifications`; görünüm `v_listing_search`

## FR-SRC-01 — Filtreleme ve sıralama (Must)
Alıcı çap (çoklu), çelik sınıfı, malzeme durumu (çoklu), boy tipi, şehir, ilçe, en az müsait ton, en çok birim fiyat, sertifika ve metin ile arar; fiyat, tarih ve miktara göre sıralar. Sonuç yalnızca müsait ilanlardır (yayında, müsait stok > 0). Filtreler URL'de saklanır.
- **Hata akışı:** geçersiz çap/sınıf/sıralama, negatif fiyat, `size` > 50 → `400`.
- **Kabul:** `ListingSearchIT`.

## FR-SRC-02 — Karşılaştırma (Should)
En fazla 3 ilan yan yana (çap, sınıf, durum, müsait ton, TL/ton, şehir, sertifika). Arayüzde `CompareDrawer`.

## FR-SRC-03 — Kayıtlı arama (Should)
BUYER ölçütleri adlandırıp kaydeder (en az 1 ölçüt, kullanıcı başına en fazla 10), aktif/pasif yapar, siler. Başkasının kaydına erişim `403`; 11. kayıt `409 SAVED_SEARCH_LIMIT`.

## FR-NTF-01 — Eşleşme bildirimi (Should)
İlan yayınlanınca aktif kayıtlı aramalarla eşleştirilir; eşleşen aktif alıcıya `LISTING_MATCH` bildirimi gider. İlan sahibine gitmez, pasif aramaya gitmez, aynı ilan + kullanıcıya ikinci kez gitmez (bir kullanıcının iki araması eşleşse bile tek bildirim).

## FR-NTF-02 — Durum değişikliği bildirimi (Must)
Rezervasyon (oluşturma, kabul, ret, iptal, süre dolma), anlaşma (öneri, onay), teslimat (planlama, kayıt), işlem (tamamlama, iptal) ve hesap askıya alma event'leri doğru alıcıya Türkçe başlık/mesaj ve sayfa bağlantısıyla bildirim üretir. Bildirim merkezinde listelenir, okundu işaretlenir; zil 30 sn'de bir okunmamış sayısını yeniler.

## NFR
- NFR-MAINT-01: yeni kanal = yeni sınıf (Factory); yeni ölçüt = yeni Specification.
- NFR-SEC-02: tüm uçlarda sunucu tarafı doğrulama; sahiplik kontrolü serviste.
- NFR-PERF-01: arama bir veritabanı görünümü + indeksli kolonlar üzerinden tek sorguyla yapılır (1.000 ilanla ölçüm test raporunda planlı).

## Paydaş görüşmesi soruları (alıcı tarafı, Bölüm 17.2: 8–12)
Hangi kriterle ararsınız, uygunluğa nasıl karar verirsiniz, uygun ilanda hangi kanaldan haberdar olmak istersiniz — yanıtlar `stakeholder-findings.md` tablosuna işlenecek.
