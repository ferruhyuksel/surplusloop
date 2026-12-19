# Tasarım Deseni: Observer (`notification/`, `search/`)

- **Sahip:** Polat
- **Problem:** Rezervasyon, anlaşma, kullanıcı askıya alma ve ilan yayınlama gibi olaylar başka modüllerde gerçekleşir; bildirim üretmek için bu modüllerin `notification` koduna bağlanması modülleri birbirine kilitler.
- **Çözüm:** Yayıncı modüller yalnızca `contracts/events/` altındaki event kayıtlarını (`ReservationCreatedEvent` …) Spring'in `ApplicationEventPublisher`'ı ile yayınlar. `NotificationEventListener` (15 event türünden 12'si için dinleyici) ve `ListingMatchListener` (ilan yayınlama → eşleşme) bu event'leri dinler.
- **Önemli seçimler:**
  - `@TransactionalEventListener(phase = AFTER_COMMIT)`: yayıncının işlemi geri alınırsa bildirim üretilmez. Doğrulama: `NotificationFlowIT#rolledBackPublisherTransactionProducesNoNotification`.
  - `fallbackExecution = true`: işlem dışında yayınlanan event'ler de işlenir (testler event'i doğrudan yayınlar, yayıncının kodunu beklemez).
  - Bildirim hatası asıl işlemi bozmaz: dinleyiciler `RuntimeException`'ı yakalayıp loglar.
  - Eşleşme dinleyicisi `@Async`: ilan yayınlama isteği, tüm kayıtlı aramalar taranırken beklemez.
- **SOLID:** Open/Closed — yeni bir olay türü için yeni bir dinleyici metodu eklenir, yayıncı modül değişmez. Dependency Inversion — modüller birbirini değil `contracts/` kayıtlarını bilir.
- **Test:** `NotificationEventListenerTest` (her event → doğru alıcı ve tür), `NotificationFlowIT`, `ListingMatchListenerTest`, `ListingMatchFlowIT`.
