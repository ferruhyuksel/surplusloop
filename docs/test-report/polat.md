# Test Raporu — Polat (`search` ve `notification` Modülleri)

> Hedef: Bölüm 15.4 gereği en az **16 test**. Hazırlanan paket: **59 test** (25 unit, 34 integration).
> Sonuç: 19.12.2026, lokal `./mvnw verify` → **BUILD SUCCESS**, tüm proje 110 test, Polat'ın 56 testi geçti (✅). 19.12.2026 düzeltmeleriyle eklenen TC-SRC-34..36 henüz çalıştırılmadı (⏳); `./mvnw verify` sonrası güncellenecek. İlk çalıştırmada TC-NTF-23 başarısızdı: `AFTER_COMMIT` dinleyicisi bildirimi bitmiş işleme yazıyordu; `InAppNotificationChannel.send` `REQUIRES_NEW` yapılarak düzeltildi.
> Fixture: `backend/src/test/resources/sql/polat/search-fixture.sql` (ID aralığı 300–399). Aranabilir ilanlar: 301, 302, 303, 304, 309, 310 (+ `turkish-city-fixture.sql` ile 311, sadece `SearchRulesConsistencyIT`); dışarıda kalanlar: 305 (tükendi), 306 (DRAFT), 307 (WITHDRAWN), 308 (CLOSED).

| TC ID | FR | Tür | Senaryo (test metodu adı) | Sınıf#metot | Durum |
|---|---|---|---|---|---|
| TC-SRC-01 | FR-SRC-03 | Unit | matchesWhenAllCriteriaSatisfied | `SearchCriteriaMatcherTest#matchesWhenAllCriteriaSatisfied` | ✅ |
| TC-SRC-02 | FR-SRC-03 | Unit | doesNotMatchWhenAvailableBelowMinimum | `SearchCriteriaMatcherTest#doesNotMatchWhenAvailableBelowMinimum` | ✅ |
| TC-SRC-03 | FR-SRC-03 | Unit | doesNotMatchWrongDiameterOrPriceOrCity | `SearchCriteriaMatcherTest#doesNotMatchWrongDiameterOrPriceOrCity` | ✅ |
| TC-SRC-04 | FR-SRC-03 | Unit | neverMatchesNonPublishedOrSoldOutListings | `SearchCriteriaMatcherTest#neverMatchesNonPublishedOrSoldOutListings` | ✅ |
| TC-SRC-05 | FR-SRC-03 | Unit | certificateRequirementIsRespected | `SearchCriteriaMatcherTest#certificateRequirementIsRespected` | ✅ |
| TC-SRC-06 | FR-SRC-03 | Unit | hasAnyFilterIgnoresTextQuery | `SearchCriteriaMatcherTest#hasAnyFilterIgnoresTextQuery` | ✅ |
| TC-SRC-07 | FR-NTF-01 | Unit | matchingBuyerIsNotified | `ListingMatchListenerTest#matchingBuyerIsNotified` | ✅ |
| TC-SRC-08 | FR-NTF-01 | Unit | sellerIsNeverNotifiedAboutOwnListing | `ListingMatchListenerTest#sellerIsNeverNotifiedAboutOwnListing` | ✅ |
| TC-SRC-09 | FR-NTF-01 | Unit | nonMatchingSearchSendsNothing | `ListingMatchListenerTest#nonMatchingSearchSendsNothing` | ✅ |
| TC-SRC-10 | FR-NTF-01 | Unit | userWithTwoMatchingSearchesGetsOneNotification | `ListingMatchListenerTest#userWithTwoMatchingSearchesGetsOneNotification` | ✅ |
| TC-SRC-11 | FR-NTF-01 | Unit | suspendedBuyerIsSkipped | `ListingMatchListenerTest#suspendedBuyerIsSkipped` | ✅ |
| TC-SRC-12 | FR-NTF-01 | Unit | failureInHandlerDoesNotPropagateFromEventMethod | `ListingMatchListenerTest#failureInHandlerDoesNotPropagateFromEventMethod` | ✅ |
| TC-SRC-13 | FR-SRC-01 | Integration | onlyPublishedListingsWithAvailableStockAreReturned_noLoginNeeded | `ListingSearchIT#onlyPublishedListingsWithAvailableStockAreReturned_noLoginNeeded` | ✅ |
| TC-SRC-14 | FR-SRC-01 | Integration | multipleDiametersAreCombinedWithOr | `ListingSearchIT#multipleDiametersAreCombinedWithOr` | ✅ |
| TC-SRC-15 | FR-SRC-01 | Integration | gradeAndCityFiltersAreCombinedWithAnd | `ListingSearchIT#gradeAndCityFiltersAreCombinedWithAnd` | ✅ |
| TC-SRC-16 | FR-SRC-01 | Integration | priceAvailabilityAndCertificateFilters | `ListingSearchIT#priceAvailabilityAndCertificateFilters` | ✅ |
| TC-SRC-17 | FR-SRC-01 | Integration | conditionAndLengthTypeFilters | `ListingSearchIT#conditionAndLengthTypeFilters` | ✅ |
| TC-SRC-18 | FR-SRC-01 | Integration | textSearchMatchesTitleCaseInsensitively | `ListingSearchIT#textSearchMatchesTitleCaseInsensitively` | ✅ |
| TC-SRC-19 | FR-SRC-01 | Integration | sortingModes | `ListingSearchIT#sortingModes` | ✅ |
| TC-SRC-20 | FR-SRC-01 | Integration | paginationWorks | `ListingSearchIT#paginationWorks` | ✅ |
| TC-SRC-21 | FR-SRC-01 | Integration | coverPhotoUrlIsExposed | `ListingSearchIT#coverPhotoUrlIsExposed` | ✅ |
| TC-SRC-22 | FR-SRC-01 | Integration | invalidParametersReturn400 | `ListingSearchIT#invalidParametersReturn400` | ✅ |
| TC-SRC-23 | FR-SRC-01 | Integration | sqlInjectionAttemptIsTreatedAsPlainText | `ListingSearchIT#sqlInjectionAttemptIsTreatedAsPlainText` | ✅ |
| TC-SRC-24 | FR-SRC-01 | Integration | specificationAndMatcherAgree | `SearchRulesConsistencyIT#specificationAndMatcherAgree` | ✅ |
| TC-SRC-25 | FR-SRC-03 | Integration | buyerCanCreateAndListOwnSavedSearch | `SavedSearchControllerIT#buyerCanCreateAndListOwnSavedSearch` | ✅ |
| TC-SRC-26 | FR-SRC-03 | Integration | searchWithoutAnyCriterionIsRejected | `SavedSearchControllerIT#searchWithoutAnyCriterionIsRejected` | ✅ |
| TC-SRC-27 | FR-SRC-03 | Integration | invalidValuesAreRejected | `SavedSearchControllerIT#invalidValuesAreRejected` | ✅ |
| TC-SRC-28 | FR-SRC-03 | Integration | eleventhSavedSearchIsConflict | `SavedSearchControllerIT#eleventhSavedSearchIsConflict` | ✅ |
| TC-SRC-29 | FR-SRC-03 | Integration | othersCannotChangeOrDelete_ownerCan | `SavedSearchControllerIT#othersCannotChangeOrDelete_ownerCan` | ✅ |
| TC-SRC-30 | FR-SRC-03 | Integration | onlyBuyersAndLoggedInUsersAllowed | `SavedSearchControllerIT#onlyBuyersAndLoggedInUsersAllowed` | ✅ |
| TC-SRC-31 | FR-NTF-01 | Integration | matchingBuyerIsNotifiedOnce_ownerAndOthersAreNot | `ListingMatchFlowIT#matchingBuyerIsNotifiedOnce_ownerAndOthersAreNot` | ✅ |
| TC-SRC-32 | FR-NTF-01 | Integration | publishingSameListingAgainDoesNotNotifyTwice | `ListingMatchFlowIT#publishingSameListingAgainDoesNotNotifyTwice` | ✅ |
| TC-SRC-33 | FR-NTF-01 | Integration | inactiveSavedSearchIsIgnored | `ListingMatchFlowIT#inactiveSavedSearchIsIgnored` | ✅ |
| TC-SRC-34 | FR-NTF-01 | Unit | failureForOneBuyerDoesNotBlockOthers | `ListingMatchListenerTest#failureForOneBuyerDoesNotBlockOthers` | ⏳ |
| TC-SRC-35 | FR-SRC-01 | Integration | specificationAndMatcherAgree (Türkçe harf vakaları: AYDIN, aydın, izmir, İZMİR) | `SearchRulesConsistencyIT#specificationAndMatcherAgree` | ⏳ |
| TC-SRC-36 | FR-SRC-01 | Integration | uppercaseTurkishCityFindsListing | `SearchRulesConsistencyIT#uppercaseTurkishCityFindsListing` | ⏳ |
| TC-NTF-01 | FR-NTF-02 | Unit | inAppAlwaysPresent | `NotificationChannelFactoryTest#inAppAlwaysPresent` | ✅ |
| TC-NTF-02 | FR-NTF-02 | Unit | emailDisabledMeansOnlyInApp | `NotificationChannelFactoryTest#emailDisabledMeansOnlyInApp` | ✅ |
| TC-NTF-03 | FR-NTF-02 | Unit | emailEnabledAddsEmailOnlyForImportantTypes | `NotificationChannelFactoryTest#emailEnabledAddsEmailOnlyForImportantTypes` | ✅ |
| TC-NTF-04 | FR-NTF-02 | Unit | reservationCreatedGoesToSeller | `NotificationEventListenerTest#reservationCreatedGoesToSeller` | ✅ |
| TC-NTF-05 | FR-NTF-02 | Unit | reservationAcceptedAndRejectedGoToBuyer | `NotificationEventListenerTest#reservationAcceptedAndRejectedGoToBuyer` | ✅ |
| TC-NTF-06 | FR-NTF-02 | Unit | cancelledGoesToNotifyUserOnly | `NotificationEventListenerTest#cancelledGoesToNotifyUserOnly` | ✅ |
| TC-NTF-07 | FR-NTF-02 | Unit | expiredGoesToBothParties | `NotificationEventListenerTest#expiredGoesToBothParties` | ✅ |
| TC-NTF-08 | FR-NTF-02 | Unit | agreementEventsGoToCounterparty | `NotificationEventListenerTest#agreementEventsGoToCounterparty` | ✅ |
| TC-NTF-09 | FR-NTF-02 | Unit | deliveryEventsGoToBuyer | `NotificationEventListenerTest#deliveryEventsGoToBuyer` | ✅ |
| TC-NTF-10 | FR-NTF-02 | Unit | completedGoesToBothAndCancelledToNotifyUser | `NotificationEventListenerTest#completedGoesToBothAndCancelledToNotifyUser` | ✅ |
| TC-NTF-11 | FR-NTF-02 | Unit | userSuspendedNotifiesThatUser | `NotificationEventListenerTest#userSuspendedNotifiesThatUser` | ✅ |
| TC-NTF-12 | FR-NTF-02 | Unit | serviceFailureDoesNotPropagate | `NotificationEventListenerTest#serviceFailureDoesNotPropagate` | ✅ |
| TC-NTF-13 | FR-NTF-02 | Integration | listsOnlyOwnNotifications | `NotificationControllerIT#listsOnlyOwnNotifications` | ✅ |
| TC-NTF-14 | FR-NTF-02 | Integration | unreadCountReflectsState | `NotificationControllerIT#unreadCountReflectsState` | ✅ |
| TC-NTF-15 | FR-NTF-02 | Integration | markReadWorksForOwnerAndIsForbiddenForOthers | `NotificationControllerIT#markReadWorksForOwnerAndIsForbiddenForOthers` | ✅ |
| TC-NTF-16 | FR-NTF-02 | Integration | readAllOnlyAffectsCaller | `NotificationControllerIT#readAllOnlyAffectsCaller` | ✅ |
| TC-NTF-17 | FR-NTF-02 | Integration | requiresLogin_andValidatesPaging | `NotificationControllerIT#requiresLogin_andValidatesPaging` | ✅ |
| TC-NTF-18 | FR-NTF-02 | Integration | reservationCreatedEventCreatesNotificationForSeller | `NotificationFlowIT#reservationCreatedEventCreatesNotificationForSeller` | ✅ |
| TC-NTF-19 | FR-NTF-02 | Integration | sameEventTwiceDoesNotDuplicate | `NotificationFlowIT#sameEventTwiceDoesNotDuplicate` | ✅ |
| TC-NTF-20 | FR-NTF-02 | Integration | completedTransactionNotifiesBothParties | `NotificationFlowIT#completedTransactionNotifiesBothParties` | ✅ |
| TC-NTF-21 | FR-NTF-02 | Integration | suspendedUserGetsAccountNotification | `NotificationFlowIT#suspendedUserGetsAccountNotification` | ✅ |
| TC-NTF-22 | FR-NTF-02 | Integration | rolledBackPublisherTransactionProducesNoNotification | `NotificationFlowIT#rolledBackPublisherTransactionProducesNoNotification` | ✅ |
| TC-NTF-23 | FR-NTF-02 | Integration | committedPublisherTransactionProducesNotification | `NotificationFlowIT#committedPublisherTransactionProducesNotification` | ✅ |

## Kapsanan hata / güvenlik senaryoları
- Geçersiz çap, çelik sınıfı, sıralama, negatif fiyat, `size` > 50 → `400` (`ListingSearchIT#invalidParametersReturn400`).
- SQL injection denemesi (`' OR 1=1--`) düz metin olarak aranır, 0 sonuç (`sqlInjectionAttemptIsTreatedAsPlainText`).
- Kayıtlı aramada 11. kayıt `409`, başkasının kaydı `403`, ölçütsüz arama `400`, SELLER rolü `403`, girişsiz `401`.
- Bildirimde başkasının bildirimini okundu işaretleme `403`, olmayan id `404`, girişsiz `401`.
- Yayıncı işlem rollback olursa bildirim üretilmez (`NotificationFlowIT#rolledBackPublisherTransactionProducesNoNotification`).
- Tekrar bildirim engeli: aynı event iki kez yayınlansa tek kayıt; bir kullanıcının iki araması eşleşse tek `LISTING_MATCH`.

## Bilinen eksikler
- NFR-PERF-01 (1.000 ilanla arama < 1 sn) için ölçüm henüz yapılmadı.
- Frontend için otomatik test yok; `npm run lint` ve `npm run build` yeşil.
