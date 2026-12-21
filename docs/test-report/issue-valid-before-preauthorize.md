# Issue taslağı (GitHub'a yapıştırılacak): `@Valid`, `@PreAuthorize`'dan önce çalışıyor

**Etiket önerisi:** `bug`, `security` · **Modül:** `listing` (Seyyidziya) / `config` (Ferruh)

**Bulgu:** `POST /api/listings` rolü SELLER olmayan kullanıcıdan **geçersiz gövdeyle** çağrılınca yanıt `403 FORBIDDEN` yerine `400 VALIDATION_ERROR` (alan hatalarıyla) dönüyor. Spring, `@Valid @RequestBody` doğrulamasını metot güvenliği (`@PreAuthorize`) proxy'sinden önce yapıyor.

**Etki:** Düşük. Yetkisiz kullanıcı ilan oluşturamaz (geçerli gövdeyle 403 alır), ama istek şemasının alan adlarını öğrenebilir. Aynı desen `PUT /api/listings/{id}` için de geçerli olabilir.

**Yeniden üretme:** BUYER olarak `POST /api/listings` gövde `{}` → 400. Geçerli gövde → 403. (Test: `SecurityValidationIT#roleEscalationBlocked`.)

**Öneri:** Rol kontrolünü URL seviyesine de ekle (`SecurityFilterChain`: `requestMatchers(POST, "/api/listings").hasRole("SELLER")`) — böylece doğrulamadan önce 403 döner.
