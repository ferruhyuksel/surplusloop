# Issue taslağı (GitHub'a yapıştırılacak): Tamamı satılan ilan, anlaşma iptalinden sonra yeniden açılmıyor

**Etiket önerisi:** `bug` · **Modül:** `listing` (Seyyidziya) / `agreement` (Furkan) · **Önem:** Orta

**Bulgu:** Bir ilanın tüm stoku satıldığında `ListingSoldOutEvent` ile ilan `CLOSED` oluyor (`ListingServiceImpl#closeBySoldOut`). Anlaşma sonradan iptal edilince `AgreementServiceImpl` stoku geri alıyor (`stockService.revertSale`), komisyon `VOIDED` oluyor, ama **ilan `CLOSED` kalıyor**. Kodda `CLOSED` → `PUBLISHED` geçişi yok.

**Etki:** Satıcı malı yeniden satamaz. Stok müsait görünür (10 t), ilan arama sonuçlarında çıkmaz ve yeni rezervasyon `409 LISTING_NOT_AVAILABLE` ("durum: CLOSED") döner. Plandaki senaryo ("iptal edilen anlaşmanın miktarı başka alıcı tarafından tekrar rezerve edilebilir") yalnızca kısmi miktarda çalışıyor.

**Yeniden üretme:**
1. Satıcı 10 t'lik ilanı yayınlar; alıcı 10 t rezerve eder, satıcı kabul eder.
2. Satıcı anlaşma önerir, alıcı onaylar (stok: `sold_ton` = 10, ilan `CLOSED`).
3. Alıcı anlaşmayı iptal eder (`POST /api/agreements/{id}/cancel`): `sold_ton` = 0, müsait 10 t.
4. Başka alıcı `POST /api/listings/{id}/reservations` ile 10 t ister → **409 `LISTING_NOT_AVAILABLE`**.

Aynı senaryo 4 t (kısmi) ile yapılınca ilan `PUBLISHED` kaldığı için rezervasyon 201 döner. Test: `ErrorScenariosIT#cancelAgreedRestoresStockAndAllowsRebooking` (şu an kısmi miktarla yazılı).

**Öneri:** Stok geri alınınca (`revertSale` sonrası, müsait > 0) ilan `CLOSED` ise `PUBLISHED`'a döndürülsün. Örn. `ListingReopenedEvent` / `ListingService#reopenAfterSaleReverted(listingId)`; geçiş `status_history`'ye "Anlaşma iptali: stok geri döndü" notuyla yazılsın. Sahibi: Seyyidziya (yaşam döngüsü) ile Furkan (iptal akışı) birlikte karar versin.

**Kabul kriteri:** `ErrorScenariosIT#cancelAgreedRestoresStockAndAllowsRebooking` tüm stok (10 t) ile de geçer; ilan iptalden sonra `AVAILABLE` görünür.

*Kaynak: docs/test-report/yusuf.md bulgu #4.*
