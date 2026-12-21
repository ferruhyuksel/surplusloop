# Test Raporu — Satış Anlaşması ve Komisyon (Furkan)

| TC ID | FR | Tür | Senaryo | Beklenen | Gerçek | Durum | Sınıf#metot |
|---|---|---|---|---|---|---|---|
| TC-COM-01 | FR-COM-01 | Unit | PERCENTAGE hesaplama ve HALF_UP yuvarlama | 100.000 → 3.000,00; 333,50 → 10,01 | Aynı | ✅ | CommissionStrategiesTest#percentageCalculatesAndRoundsHalfUp |
| TC-COM-02 | FR-COM-01 | Unit | Sıfır/negatif tutar ve >0.20 oran reddi | ValidationException (400) | Aynı | ✅ | CommissionStrategiesTest#percentageRejectsNonPositiveAmountAndInvalidRate |
| TC-COM-03 | FR-COM-01 | Unit | TIERED sınır değerleri (100.000 / 100.000,01 / 500.000 / 500.000,01) | Doğru dilim oranıyla hesaplanır | Aynı | ✅ | CommissionStrategiesTest#tieredCalculatesBoundaryValuesAccurately |
| TC-COM-04 | FR-COM-02 | Unit | Artmayan dilim veya son upTo != null | ValidationException (400) | Aynı | ✅ | CommissionStrategiesTest#tieredRejectsInvalidTierConfigurations |
| TC-COM-05 | FR-COM-01 | Unit | FIXED_PLUS_PERCENTAGE hesaplama ve negatif fixed reddi | 100.000 → 1.750,00; negatif → 400 | Aynı | ✅ | CommissionStrategiesTest#fixedPlusPercentageCalculatesAndRejectsNegativeFixed |
| TC-COM-06 | FR-COM-01 | Unit | CommissionStrategyResolver tüm tipleri çözümler, null'da hata | Doğru strateji sınıfı / 400 | Aynı | ✅ | CommissionStrategyResolverTest#resolvesAllRegisteredStrategyTypes |
| TC-COM-07 | FR-COM-01 | Integration | GET /api/commission/preview herkese açık, 0 tutar 400 | 200 (3000.00) ve 400 | Aynı | ✅ | CommissionAdminIT#previewIsPublicAndValidatesAmount |
| TC-COM-08 | FR-COM-02 | Integration | Admin komisyon uçlarına girişsiz (401) ve BUYER (403) engeli | 401 ve 403 | Aynı | ✅ | CommissionAdminIT#adminEndpointsRejectUnauthorizedAndNonAdminUsers |
| TC-COM-09 | FR-COM-02 | Integration | TIERED config sonrası yeni önizleme değişir, eski kayıt aynı kalır (snapshot) | Yeni 3200.00, eski 2400.00 (PERCENTAGE) | Aynı | ✅ | CommissionAdminIT#changingActiveConfigAppliesToNewPreviewsWithoutModifyingPastRecords |
| TC-COM-10 | FR-COM-02 | Integration | Komisyon kayıtlarını status ile filtreleme | FINAL: 1 kayıt, VOIDED: 0 kayıt | Aynı | ✅ | CommissionAdminIT#adminCanFilterCommissionRecordsByStatus |
| TC-AGR-01 | FR-AGR-01..04 | Unit | AgreementTransitionPolicy rol/durum matrisi ve DELIVERED iptal engeli | Geçerli geçiş OK, yanlış rol 403, DELIVERED iptal 409 | Aynı | ✅ | AgreementTransitionPolicyTest#enforcesRoleAndStateAcrossLifecycle |
| TC-AGR-02 | FR-AGR-01 | Unit | Anlaşma tarafı olmayan kullanıcı reddi | allowedActions boş, validate 403 | Aynı | ✅ | AgreementTransitionPolicyTest#rejectsOutsiderForAllActions |
| TC-AGR-03 | FR-AGR-01 | Unit | İlan sahibi olmayan satıcı anlaşma öneremez | ForbiddenException (403) | Aynı | ✅ | AgreementServiceImplTest#proposeRejectsNonOwnerSeller |
| TC-AGR-04 | FR-AGR-01 | Unit | Aynı rezervasyona ikinci aktif anlaşma önerilemez | ConflictException (409) | Aynı | ✅ | AgreementServiceImplTest#proposeRejectsDuplicateActiveAgreement |
| TC-AGR-05 | FR-AGR-01..03 | Integration | Uçtan uca propose → confirm → schedule → deliver → complete + stok & FINAL komisyon | Tüm adımlar 200/201, stok sold=4, komisyon FINAL | Aynı | ✅ | AgreementFlowIT#fullAgreementLifecycleFromProposeToComplete |
| TC-AGR-06 | FR-AGR-04 | Integration | AGREED anlaşmanın iptali stoğu iade eder ve komisyonu VOIDED yapar | sold=0, available=10, komisyon VOIDED | Aynı | ✅ | AgreementFlowIT#cancellingAgreedAgreementRevertsStockAndVoidsCommission |
| TC-AGR-07 | FR-AGR-01 | Integration | confirm sırasında markConverted hata verirse tam rollback | 409, anlaşma PROPOSED, komisyon kaydı yok, sold=0 | Aynı | ✅ | AgreementRollbackIT#confirmRollsBackCompletelyWhenMarkConvertedFails |
| TC-AGR-08 | FR-AGR-01 | Unit | Rezervasyon ACCEPTED değil / süresi dolmuşsa propose 409 | ConflictException (RESERVATION_NOT_ACCEPTED) | Aynı | ✅ | AgreementServiceImplTest#proposePropagatesReservationNotAcceptedConflict |
| TC-AGR-09 | FR-AGR-04 | Unit | DELIVERED sonrası cancel 409 | ConflictException (409) | Aynı | ✅ | AgreementServiceImplTest#cancelAfterDeliveredThrowsConflict |
| TC-AGR-10 | FR-AGR-03 | Unit | recordDelivery miktar uyuşmazlığı 400 | ValidationException (400) | Aynı | ✅ | AgreementServiceImplTest#recordDeliveryRejectsMismatchedQuantity |
| TC-AGR-11 | FR-AGR-03 | Unit | recordDelivery eksik proofFileId 400 | ValidationException (400) | Aynı | ✅ | AgreementServiceImplTest#recordDeliveryRejectsMissingProofFile |
| TC-AGR-12 | FR-AGR-02 | Unit | scheduleDelivery geçmiş tarih / geçersiz plaka 400 | ValidationException (400) | Aynı | ✅ | AgreementServiceImplTest#scheduleDeliveryRejectsPastDate / RejectsInvalidTurkishPlate |
| TC-AGR-13 | FR-AGR-04 | Integration | PROPOSED → iptal: rezervasyon ACCEPTED, stok değişmez, audit + event | 200, CANCELLED, komisyon yok | Aynı | ✅ | AgreementCancelIT#cancelFromProposedKeepsReservationAcceptedAndStockUnchanged |
| TC-AGR-14 | FR-AGR-04 | Integration | DELIVERY_SCHEDULED → iptal: revertSale + VOIDED komisyon + audit + event | 200, sold=0, available=10, VOIDED | Aynı | ✅ | AgreementCancelIT#cancelFromDeliveryScheduledRevertsStockAndVoidsCommission |
| TC-AGR-15 | FR-AGR-04 | Integration | DELIVERED ve COMPLETED → iptal engeli | 409 INVALID_STATE_TRANSITION | Aynı | ✅ | AgreementCancelIT#cancelFromDeliveredReturnsConflictAndLeavesStateUnchanged / cancelFromCompletedReturnsConflict |
| TC-AGR-16 | FR-AGR-04 | Integration | Gerekçesiz iptal (400) ve taraf olmayan iptal (403) | 400 ve 403 | Aynı | ✅ | AgreementCancelIT#cancelWithoutReasonReturnsBadRequest / cancelByOutsiderReturnsForbidden |
