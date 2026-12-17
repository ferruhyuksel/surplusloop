package com.surplusloop.reservation.application;

import com.surplusloop.contracts.listing.ListingQueryService;
import com.surplusloop.contracts.listing.ListingSummary;
import com.surplusloop.contracts.user.UserQueryService;
import com.surplusloop.contracts.user.UserSummary;
import com.surplusloop.reservation.api.dto.ReservationResponse;
import com.surplusloop.reservation.domain.Reservation;
import com.surplusloop.reservation.domain.ReservationStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * {@link Reservation} -> {@link ReservationResponse} dönüştürücüsü.
 * Başka modüllerden yalnızca {@code contracts/} servislerini kullanır.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Component
@RequiredArgsConstructor
public class ReservationMapper {

    private final ListingQueryService listingQueryService;
    private final UserQueryService userQueryService;
    private final Clock clock;

    public ReservationResponse toResponse(Reservation reservation, ListingSummary listing, Long viewerUserId) {
        UserSummary buyer = userQueryService.getSummary(reservation.getBuyerId());
        UserSummary seller = userQueryService.getSummary(reservation.getSellerId());
        List<String> actions = resolveAllowedActions(reservation, viewerUserId, clock.instant());

        return new ReservationResponse(
                reservation.getId(),
                reservation.getListingId(),
                listing.title(),
                listing.diameterMm(),
                listing.steelGrade(),
                listing.city(),
                listing.district(),
                reservation.getBuyerId(),
                buyer.fullName(),
                buyer.companyName(),
                reservation.getSellerId(),
                seller.fullName(),
                seller.companyName() != null ? seller.companyName() : listing.sellerCompanyName(),
                reservation.getQuantityTon(),
                reservation.getUnitPriceSnapshot(),
                reservation.totalAmountTry(),
                reservation.getBuyerNote(),
                reservation.getStatus(),
                reservation.getExpiresAt(),
                reservation.getDecidedAt(),
                reservation.getDecisionReason(),
                reservation.getCreatedAt(),
                reservation.getUpdatedAt(),
                actions
        );
    }

    public ReservationResponse toResponse(Reservation reservation, Long viewerUserId) {
        ListingSummary listing = listingQueryService.getSummary(reservation.getListingId());
        return toResponse(reservation, listing, viewerUserId);
    }

    public List<String> resolveAllowedActions(Reservation reservation, Long viewerUserId, Instant now) {
        if (viewerUserId == null || reservation.isExpiredAt(now)) {
            return List.of();
        }
        List<String> actions = new ArrayList<>();
        boolean isBuyer = viewerUserId.equals(reservation.getBuyerId());
        boolean isSeller = viewerUserId.equals(reservation.getSellerId());

        if (reservation.getStatus() == ReservationStatus.PENDING) {
            if (isSeller) {
                actions.add("ACCEPT");
                actions.add("REJECT");
            }
            if (isBuyer) {
                actions.add("CANCEL");
            }
        } else if (reservation.getStatus() == ReservationStatus.ACCEPTED) {
            if (isSeller) {
                actions.add("CREATE_AGREEMENT");
                actions.add("CANCEL");
            } else if (isBuyer) {
                actions.add("CANCEL");
            }
        }
        return List.copyOf(actions);
    }
}
