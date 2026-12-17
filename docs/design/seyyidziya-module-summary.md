# Design Doc Katkısı — İlan Modülü (`listing`)

- **Sahip:** Seyyidziya

## Modül Özeti
İlan modülü; satıcının nervürlü inşaat demiri (rebar) için yapılandırılmış ilan açmasını, fotoğraf (en fazla 8) ve PDF belge eklemesini, yaşam döngüsü kurallarına göre yayınlama/geri çekme/yeniden yayınlama işlemlerini ve alıcıya gösterilecek `displayStatus` durumunun hesaplanmasını yönetir.

Spesifikasyon alanları (`diameterMm`, `steelGrade`, `lengthType`, `avgLengthM`, `materialCondition`, `hasMillCertificate`) `RebarSpecification` (`@Embeddable`) içinde tutulur. Bu sayede ileride yeni bir malzeme kategorisi eklemek çekirdek akışı bozmadan mümkündür.

## Yaşam Döngüsü ve State Deseni
`listings.lifecycle` (`DRAFT`, `PUBLISHED`, `WITHDRAWN`, `CLOSED`) geçişleri `listing/domain/state/` altındaki `ListingLifecycleState` implementasyonlarına devredilir. `ListingStateFactory`, `EnumMap` ile somut durum nesnesini çözdüğü için kodda `switch/if` zinciri bulunmaz. Kullanıcının gördüğü `displayStatus` (`DRAFT`, `AVAILABLE`, `RESERVED`, `SOLD`, `WITHDRAWN`) ise `ListingStatusResolver` tarafından yaşam döngüsü ve `StockSnapshot` verisi birleştirilerek üretilir.

## SOLID Örneği — Single Responsibility & Dependency Inversion
- **SRP (Tek Sorumluluk):** İlanın içeriği, teknik özellikleri, fotoğrafları ve yaşam döngüsü `listing` modülünde (Seyyidziya); kilitlenen miktar satırı (`listing_stocks`) ve rezervasyon eşzamanlılık kuralları `stock`/`reservation` modüllerinde (Emircan) tutulur.
- **DIP (Bağımlılıkların Tersine Çevrilmesi):** `ListingServiceImpl` diğer modüllerin iç sınıflarını değil yalnızca `contracts/` arayüzlerini (`StockService`, `FileStorageService`, `AuditService`, `UserQueryService`) kullanır. Gerçek `ListingQueryServiceImpl` devreye alındığında `ListingQueryServiceStub` kaldırılır; çağıran modüllerde tek satır değişmez.
