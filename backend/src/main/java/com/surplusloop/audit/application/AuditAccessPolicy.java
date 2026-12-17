package com.surplusloop.audit.application;

import com.surplusloop.contracts.agreement.AgreementQueryService;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.reservation.ReservationLifecycleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Kim hangi varlığın geçmişini görebilir? Sadece taraflar (ve ADMIN — çağıran kontrol eder).
 * Her modülün kendi kontrat servisi kullanılır → audit modülü kimsenin iç sınıfını bilmez.
 */
@Component
@RequiredArgsConstructor
public class AuditAccessPolicy {

    private final ListingQueryService listings;
    private final ReservationLifecycleService reservations;
    private final AgreementQueryService agreements;

    /** Varlık yoksa kontrat servisi NotFoundException fırlatır → 404. */
    public boolean isParty(EntityType type, Long entityId, Long userId) {
        return switch (type) {
            case LISTING -> userId.equals(listings.getSummary(entityId).sellerId());
            case RESERVATION -> reservations.isParty(entityId, userId);
            case AGREEMENT -> agreements.isParty(entityId, userId);
        };
    }
}
