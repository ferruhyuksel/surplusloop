# Modül Gereksinimleri — Satış Anlaşması, Teslimat ve Komisyon (Furkan)

## FR-AGR-01: Satış Anlaşması Önerme ve Onaylama
- **Açıklama:** Satıcı yalnızca `ACCEPTED` durumundaki bir rezervasyondan satış anlaşması önerebilir; alıcı onayladığında anlaşma `AGREED` olur.
- **Ön Koşul:** Rezervasyon `ACCEPTED` ve süresi dolmamış olmalı; aynı rezervasyon için aktif (iptal edilmemiş) başka anlaşma bulunmamalı.
- **Ana Akış:**
  1. Satıcı `POST /api/reservations/{id}/agreement` ile birim fiyat, teslim yöntemi, planlanan tarih ve şartları gönderir (`PROPOSED`).
  2. Alıcı `POST /api/agreements/{id}/confirm` çağırır.
  3. Tek `@Transactional` içinde `ReservationLifecycleService.markConverted` çalışır (stok `reserved → sold`), aktif komisyon hesaplanıp snapshot alınır, `CommissionRecord(ESTIMATED)` oluşur, audit kaydedilir ve `AgreementConfirmedEvent` yayınlanır.
- **Hata Akışları:** İlan sahibi olmayan satıcı (`403`), rezervasyon `ACCEPTED` değil (`409`), aktif anlaşma zaten var (`409`), `markConverted` hata verirse tüm işlem rollback edilir.

## FR-AGR-02: Teslimat Planlama ve Belgeli Teslim Kaydı
- **Açıklama:** Satıcı `AGREED` anlaşma için nakliye bilgilerini planlar (`DELIVERY_SCHEDULED`), teslimat gerçekleşince kanıt dosyası (`proofFileId`) ile teslimi kaydeder (`DELIVERED`).
- **Hata Akışları:** Geçmiş tarih (`400`), geçersiz plaka (`400`), var olmayan `proofFileId` (`400`), teslim miktarının anlaşma tonajından farklı olması (`400`).

## FR-AGR-03: İşlemi Tamamlama
- **Açıklama:** Alıcı `DELIVERED` durumundaki anlaşmayı onaylar (`COMPLETED`) ve komisyon kaydı `FINAL` olur.

## FR-AGR-04: Gerekçeli İptal ve Stok İadesi
- **Açıklama:** Taraflar `PROPOSED`, `AGREED` veya `DELIVERY_SCHEDULED` aşamasında gerekçe belirterek iptal edebilir. `AGREED` veya `DELIVERY_SCHEDULED` iptalinde `StockService.revertSale` ile satılan miktar stoğa geri döner ve komisyon `VOIDED` olur. `DELIVERED` ve `COMPLETED` sonrası iptal yasaktır (`409`).

## FR-COM-01 & FR-COM-02: Yapılandırılabilir Komisyon Yönetimi
- **Açıklama:** Herkes `GET /api/commission/preview?amount=` ile tahmini komisyonu görebilir. Yalnızca `ADMIN` yeni strateji (`PERCENTAGE`, `TIERED`, `FIXED_PLUS_PERCENTAGE`) tanımlayabilir; eski aktif ayar tek transaction'da pasif edilir, geçmiş işlem komisyonları değişmez.
