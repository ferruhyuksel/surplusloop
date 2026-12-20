# Olası Sorular ve Kısa Cevaplar (Yusuf'un alanı + genel)

1. **Dashboard neden VIEW kullanıyor?** Başkasının tablosuna kod içinden dokunmamak (modül sahipliği); sorgu mantığı SQL'de, test edilebilir; şema değişince tek yerde güncellenir.
2. **Başka satıcının panosunu görebilir miyim?** Hayır; uç nokta kimlik parametresi almaz, kullanıcı oturumdan okunur (TC-DSH-09).
3. **Template Method nerede?** `ReportExporter.export()` sabit iskelet; `CsvTransactionExporter` başlık/satır/altbilgi yazar. JSON eklemek için yeni alt sınıf yeter (OCP).
4. **CSV neden `;` ve BOM?** Türkçe Excel varsayılan ayracı `;`, BOM olmadan Türkçe karakter bozulur. `=`/`+` ile başlayan hücreler formül enjeksiyonuna karşı `'` ile korunur.
5. **GMV nasıl tanımlandı?** AGREED ve sonrası anlaşmaların toplam tutarı; iptal/önerilmiş hariç.
6. **En önemli testin hangisi?** `FullMarketplaceFlowIT` (zincir) ve eşzamanlılık testi (10 paralel alıcı).
7. **Paydaş görüşmesi neyi değiştirdi?** *(görüşmelerden sonra doldur)*
8. **Hangi kodu AI yazdı, nasıl doğruladınız?** `docs/ai-log/AI-USE-LOG.md`; her kayıtta doğrulama yöntemi var; test + CI geçmeden kabul yok.
9. **İki alıcı aynı anda rezerve ederse?** `SELECT ... FOR UPDATE` ile stok satırı kilitlenir; biri 409 alır.
10. **Dev header güvenlik açığı mı?** Yalnız dev/test profilinde; prod'da kapalı.
11. **Stub'lar neydi?** Gerçek implementasyon gelene kadar sözleşme arayüzünü karşılayan geçici JDBC sınıfları; sahibi gerçeğini yazınca siler.
12. **Neden BigDecimal?** Para/ton için kayan nokta hatası olmaması.
