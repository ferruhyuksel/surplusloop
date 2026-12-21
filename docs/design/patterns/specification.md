# Tasarım Deseni: Specification (`search/domain/ListingSearchSpecifications`)

- **Sahip:** Polat
- **Problem:** Arama on bir isteğe bağlı ölçüte sahiptir. Ölçüt kombinasyonlarını `if` ile birleştirilen dev bir sorgu metniyle yazmak hem hataya açık (SQL injection) hem de bakımı zordur.
- **Çözüm:** Her ölçüt küçük bir `Specification<ListingSearchRow>` olarak yazılır (`diameterIn`, `gradeIs`, `cityIs`, `maxPrice` …). `ListingSearchSpecifications.from(criteria)` yalnızca dolu ölçütleri `and` ile birleştirir; `isSearchable()` (yayında ve müsait stok > 0) her aramaya **her zaman** eklenir, bu yüzden taslak, geri çekilmiş veya tükenmiş ilan hiçbir ölçütle sonuca giremez.
- **Tek kaynak kuralı:** Kayıtlı aramanın bellekte değerlendirilmesi (`ListingSearchCriteria.matches`) SQL tarafıyla aynı kuralları uygular. `SearchRulesConsistencyIT`, 10 fixture ilanı üzerinde 8 ölçüt kombinasyonu için iki yolun aynı ilan kümesini seçtiğini doğrular.
- **Güvenlik:** Değerler parametreli sorgu olarak bağlanır; `LIKE` özel karakterleri kaçırılır. `ListingSearchIT#sqlInjectionAttemptIsTreatedAsPlainText` doğrular.
- **SOLID:** Open/Closed — yeni ölçüt eklemek yeni bir `Specification` metodu eklemektir. Single Responsibility — her parça tek bir koşuldan sorumludur.
