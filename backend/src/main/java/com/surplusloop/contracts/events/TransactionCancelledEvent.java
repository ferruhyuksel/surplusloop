package com.surplusloop.contracts.events;

/** Yayıncı: Furkan */
public record TransactionCancelledEvent(Long agreementId, Long cancelledByUserId, Long notifyUserId, String reason) {}
