# Tasarım Deseni: State (`listing/domain/state/`)

- **Sahip:** Seyyidziya
- **Modül:** `com.surplusloop.listing`
- **Problem:** İlanın izin verdiği işlemler (`edit`, `publish`, `withdraw`, `republish`, `close`, `delete`) ve düzenlenebilir alanları (`editableFields`) yaşam döngüsü durumuna göre (`DRAFT`, `PUBLISHED`, `WITHDRAWN`, `CLOSED`) değişir. Bu kuralların servis içinde büyük `switch/if` bloklarıyla tutulması hem okunabilirliği düşürür hem de yeni durum eklerken mevcut kodu bozma riskini artırır.

## Çözüm

Her yaşam döngüsü durumu, `ListingLifecycleState` arayüzünü uygulayan ayrı bir sınıf olarak modellenmiştir:

| Sınıf | Düzenlenebilir Alanlar | İzinli Geçişler |
|---|---|---|
| `DraftState` | Tüm alanlar | `publish` → `PUBLISHED`, `delete` |
| `PublishedState` | `description`, `unitPriceTry`, `minOrderTon`, `totalQuantityTon` | `withdraw` → `WITHDRAWN` (`reservedTon == 0`), `close` → `CLOSED` |
| `WithdrawnState` | Tüm alanlar | `republish` → `PUBLISHED` (`availableTon > 0`) |
| `ClosedState` | Hiçbiri (salt okunur) | Yok |

`ListingStateFactory.of(ListingLifecycle)` ilgili durum nesnesini döner. Varsayılan arayüz metotları `409 ConflictException("INVALID_STATE_TRANSITION", ...)` fırlattığı için her durum sınıfı yalnızca izin verdiği geçişleri override eder.

## SOLID Katkısı

- **Open/Closed (O):** Yeni bir ilan durumu (ör. `PENDING_APPROVAL`) eklemek gerektiğinde yeni bir `ListingLifecycleState` sınıfı yazmak yeterlidir; mevcut durum sınıfları değişmez.
- **Liskov Substitution (L):** `Listing` entity'si hangi somut durum sınıfıyla çalıştığını bilmeden `ListingLifecycleState` sözleşmesini kullanır.
- **Single Responsibility (S):** İlan içeriği ve yaşam döngüsü kuralları Seyyidziya'da (`listing`), miktar/kilit kuralları Emircan'da (`stock`) tutulur.

## Test Doğrulaması

`ListingStateTest` parametrik testi, her `ListingLifecycle` × her işlem kombinasyonunu doğrulayarak izin verilmeyen tüm geçişlerin `INVALID_STATE_TRANSITION` fırlattığını kanıtlar.
