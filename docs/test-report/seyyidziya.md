# Test Raporu — Seyyidziya (`listing` Modülü)

> Hedef: Bölüm 15.4 gereği en az **18 test**. Hazırlanan test paketi: **20 test senaryosu (`TC-LST-01`–`TC-LST-20`)**.
> Not: Bu testler Spring Boot + Testcontainers ortamında `./mvnw verify` ile çalıştırılacaktır; çalıştırma sonrası "Gerçek" ve "Durum" sütunları gerçek çıktıya göre onaylanır.

| TC ID | FR | Tür | Senaryo | Ön koşul | Adımlar | Beklenen | Gerçek | Durum | Sınıf#metot |
|---|---|---|---|---|---|---|---|---|---|
| TC-LST-01 | FR-LST-03 | Unit | DRAFT ilanı ön şartlar tamsa yayınlanır | Foto ve beyan var | `publish()` | `PUBLISHED`, `publishedAt` dolu | Çalıştırma bekliyor | ⏳ | `ListingStateTest#draftPublishSucceeds` |
| TC-LST-02 | FR-LST-03 | Unit | Fotoğrafsız DRAFT yayınlanamaz | Foto yok | `publish()` | `409 PHOTO_REQUIRED` | Çalıştırma bekliyor | ⏳ | `ListingStateTest#draftPublishWithoutPhotoThrows` |
| TC-LST-03 | FR-LST-03 | Unit | Beyansız DRAFT yayınlanamaz | `ownershipDeclared=false` | `publish()` | `409 OWNERSHIP_NOT_DECLARED` | Çalıştırma bekliyor | ⏳ | `ListingStateTest#draftPublishWithoutOwnershipThrows` |
| TC-LST-04 | FR-LST-05 | Unit | Aktif rezervasyonlu ilan geri çekilemez | `reservedTon=3` | `withdraw()` | `409 HAS_ACTIVE_RESERVATIONS` | Çalıştırma bekliyor | ⏳ | `ListingStateTest#publishedWithdrawWithReservationThrows` |
| TC-LST-05 | FR-LST-05 | Unit | Müsait stoku olan WITHDRAWN yeniden yayınlanır | `availableTon>0` | `republish()` | `PUBLISHED` | Çalıştırma bekliyor | ⏳ | `ListingStateTest#withdrawnRepublishSucceedsWhenAvailable` |
| TC-LST-06 | FR-LST-05 | Unit | Stoksuz WITHDRAWN yeniden yayınlanamaz | `availableTon=0` | `republish()` | `409 NO_AVAILABLE_STOCK` | Çalıştırma bekliyor | ⏳ | `ListingStateTest#withdrawnRepublishThrowsWithoutAvailableStock` |
| TC-LST-07 | FR-LST-03 | Unit (Param.) | 15 geçersiz state × işlem kombinasyonu | İlgili lifecycle | Aksiyon çağrısı | `409 INVALID_STATE_TRANSITION` | Çalıştırma bekliyor | ⏳ | `ListingStateTest#invalidTransitionsThrowConflict` |
| TC-LST-08 | FR-LST-04 | Unit (Param.) | 8 `lifecycle` × stok kombinasyonu | Stok snapshot | `resolve()` | Doğru `ListingDisplayStatus` | Çalıştırma bekliyor | ⏳ | `ListingStatusResolverTest#resolvesDisplayStatusCorrectly` |
| TC-LST-09 | FR-LST-01 | Unit | İlan oluşturmada stok & audit çağrısı | Geçerli request | `create()` | `StockService.initialize`, `AuditService.record` | Çalıştırma bekliyor | ⏳ | `ListingServiceImplTest#createInitializesStockAndAudits` |
| TC-LST-10 | FR-LST-03 | Unit | Başkasının ilanını yayınlama | Farklı `userId` | `publish()` | `403 ForbiddenException` | Çalıştırma bekliyor | ⏳ | `ListingServiceImplTest#publishOtherUsersListingThrowsForbidden` |
| TC-LST-11 | FR-LST-05 | Unit | Rezerveli ilanı servis üzerinden geri çekme | `reservedTon=4` | `withdraw()` | `409 HAS_ACTIVE_RESERVATIONS` | Çalıştırma bekliyor | ⏳ | `ListingServiceImplTest#withdrawWithActiveReservationThrowsConflict` |
| TC-LST-12 | FR-LST-04 | Unit | Başkasının DRAFT ilanını görme | Non-owner, non-admin | `getDetail()` | `404 NotFoundException` | Çalıştırma bekliyor | ⏳ | `ListingServiceImplTest#getDetailDraftByStrangerThrowsNotFound` |
| TC-LST-13 | FR-LST-02 | Unit | 9. fotoğraf ekleme sınırı | 8 foto mevcut | `addPhoto()` | `409 MAX_PHOTOS_EXCEEDED` | Çalıştırma bekliyor | ⏳ | `ListingServiceImplTest#addNinthPhotoThrowsConflict` |
| TC-LST-14 | FR-LST-04 | Unit | `ListingSoldOutEvent` dinleyici | Event yayınlandı | `onListingSoldOut()` | `closeBySoldOut(201L)` | Çalıştırma bekliyor | ⏳ | `ListingSoldOutListenerTest#closesListingOnSoldOutEvent` |
| TC-LST-15 | FR-LST-01 | Integration | Satıcı yeni ilan oluşturur | Fixture `201–203` | `POST /api/listings` | `201`, `displayStatus=DRAFT`, stok `12.5` | Çalıştırma bekliyor | ⏳ | `ListingControllerIT#createListingReturns201` |
| TC-LST-16 | FR-LST-01 | Integration | Geçersiz çap validasyonu | `diameterMm=15` | `POST /api/listings` | `400`, `fieldErrors` dolu | Çalıştırma bekliyor | ⏳ | `ListingControllerIT#invalidDiameterReturns400` |
| TC-LST-17 | FR-LST-04 | Integration | DRAFT görünürlük kısıtı | Fixture `202` | `GET /api/listings/202` | Başkasına `404`, sahibine `200` | Çalıştırma bekliyor | ⏳ | `ListingControllerIT#draftVisibilityIsRestricted` |
| TC-LST-18 | FR-LST-03 | Integration | DRAFT silinir, PUBLISHED silinemez | Fixture `201, 202` | `DELETE /api/listings/{id}` | `204` / `409 INVALID_STATE_TRANSITION` | Çalıştırma bekliyor | ⏳ | `ListingControllerIT#deleteDraftSucceedsAndPublishedFails` |
| TC-LST-19 | FR-LST-05 | Integration | Yayınla → geri çek → yeniden yayınla + event | `@RecordApplicationEvents` | 3 POST çağrısı | `ListingPublishedEvent` & `ListingWithdrawnEvent` yayınlandı | Çalıştırma bekliyor | ⏳ | `ListingLifecycleIT#publishWithdrawRepublishEmitsEvents` |
| TC-LST-20 | FR-LST-05 | Integration | Rezerveli ilan geri çekilemez | Fixture `203` | `POST /api/listings/203/withdraw` | `409 HAS_ACTIVE_RESERVATIONS` | Çalıştırma bekliyor | ⏳ | `ListingLifecycleIT#withdrawReservedListingReturns409` |
