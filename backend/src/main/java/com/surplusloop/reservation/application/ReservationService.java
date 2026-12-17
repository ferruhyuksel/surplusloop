package com.surplusloop.reservation.application;

import com.surplusloop.common.PageResponse;
import com.surplusloop.reservation.api.dto.CancelReservationRequest;
import com.surplusloop.reservation.api.dto.CreateReservationRequest;
import com.surplusloop.reservation.api.dto.RejectReservationRequest;
import com.surplusloop.reservation.api.dto.ReservationResponse;
import com.surplusloop.reservation.domain.ReservationStatus;
import org.springframework.data.domain.Pageable;

/**
 * Rezervasyon uygulama servisi sözleşmesi.
 */
public interface ReservationService {

    ReservationResponse create(Long listingId, CreateReservationRequest request);

    PageResponse<ReservationResponse> getMine(ReservationStatus status, Pageable pageable);

    PageResponse<ReservationResponse> getIncoming(ReservationStatus status, Long listingId, Pageable pageable);

    ReservationResponse getById(Long reservationId);

    ReservationResponse accept(Long reservationId);

    ReservationResponse reject(Long reservationId, RejectReservationRequest request);

    ReservationResponse cancel(Long reservationId, CancelReservationRequest request);
}
