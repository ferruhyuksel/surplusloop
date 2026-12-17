package com.surplusloop.contracts.events;

/** Yayıncı: Furkan */
public record TransactionCompletedEvent(Long agreementId, Long sellerId, Long buyerId) {}
