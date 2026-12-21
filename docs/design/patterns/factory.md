# Tasarım Deseni: Factory (`notification/application/NotificationChannelFactory`)

- **Sahip:** Polat
- **Problem:** Her bildirim uygulama içinde görünür; bazı önemli türler ayrıca e-posta ile gitmelidir. Kanal seçimini `NotificationServiceImpl` içinde `if` ile yapmak yeni kanal eklenince servisi değiştirmeyi gerektirir.
- **Çözüm:** `NotificationChannel` arayüzü (`send`) ile `InAppNotificationChannel` ve `EmailNotificationChannel` ürünleri; `NotificationChannelFactory.channelsFor(type)` türe ve `surplusloop.notification.email-enabled` ayarına göre kanal listesini üretir. Servis yalnızca listeyi dolaşır.
- **Dayanıklılık:** E-posta kanalı hata alırsa loglar ve sessizce devam eder; uygulama içi bildirim yine de oluşur.
- **SOLID:** Open/Closed — SMS gibi yeni bir kanal yeni bir sınıf ve factory'de bir satırdır (NFR-MAINT-01). Dependency Inversion — servis somut kanalları bilmez.
- **Test:** `NotificationChannelFactoryTest` (uygulama içi her zaman, e-posta yalnızca açık ayar + önemli tür).
