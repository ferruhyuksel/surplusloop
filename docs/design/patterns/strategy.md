# Strategy Deseni — Komisyon Hesaplama (`commission/`)

## Problem
Pazaryeri komisyon politikası iş gereksinimlerine göre değişebilir: sabit yüzde (`PERCENTAGE`), işlem tutarına göre dilimli oran (`TIERED`) veya sabit ücret + yüzde (`FIXED_PLUS_PERCENTAGE`). Bu hesaplamaların tek bir servis içinde `if/else` veya `switch` bloklarıyla yazılması kodu kırılgan hale getirir ve her yeni modelde mevcut kodu değiştirmeyi zorunlu kılar.

## Çözüm
- `CommissionStrategy` arayüzü tüm stratejiler için ortak sözleşmeyi tanımlar (`type()`, `validateParameters(JsonNode)`, `calculate(BigDecimal, JsonNode)`).
- Her hesaplama modeli kendi `@Component` sınıfında izole edilir:
  - `PercentageCommissionStrategy`
  - `TieredCommissionStrategy`
  - `FixedPlusPercentageCommissionStrategy`
- `CommissionStrategyResolver`, Spring'in enjekte ettiği tüm `CommissionStrategy` implementasyonlarını `EnumMap<CommissionStrategyType, CommissionStrategy>` içinde toplar.
- `CommissionCalculatorImpl`, veritabanındaki aktif `CommissionConfig` kaydını okur, `CommissionStrategyResolver` üzerinden doğru stratejiyi alır ve hesaplamayı gerçekleştirir.

## Snapshot Koruması
Bir satış anlaşması `AGREED` durumuna geçtiğinde hesaplanan komisyon tutarı, strateji adı ve JSON parametreleri hem `sale_agreements` hem `commission_records` tablolarına kopyalanır (snapshot). Admin daha sonra yeni bir komisyon stratejisi aktif etse bile geçmiş anlaşmaların komisyon tutarları değişmez.

## SOLID Katkısı
- **Open/Closed (OCP):** Yeni bir komisyon modeli eklemek için yeni bir `CommissionStrategy` sınıfı yazmak yeterlidir; `CommissionCalculatorImpl` veya `CommissionAdminService` değişmez.
- **Liskov Substitution (LSP):** Tüm strateji implementasyonları `CommissionStrategy` üzerinden birbirinin yerine geçebilir.
- **Single Responsibility (SRP):** Her strateji yalnızca kendi parametre doğrulamasından ve formülünden sorumludur.
