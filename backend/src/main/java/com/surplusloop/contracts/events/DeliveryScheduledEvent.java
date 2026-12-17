package com.surplusloop.contracts.events;

import java.time.LocalDate;

/** Yayıncı: Furkan */
public record DeliveryScheduledEvent(Long agreementId, Long buyerId, LocalDate scheduledDate) {}
