package com.surplusloop.agreement.infrastructure;

import com.surplusloop.agreement.domain.AgreementStatus;
import com.surplusloop.agreement.domain.SaleAgreement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SaleAgreementRepository
        extends JpaRepository<SaleAgreement, Long>, JpaSpecificationExecutor<SaleAgreement> {

    boolean existsByReservationIdAndStatusNot(Long reservationId, AgreementStatus status);

    @Query("select count(a) > 0 from SaleAgreement a where a.id = :id and (a.sellerId = :userId or a.buyerId = :userId)")
    boolean isParty(@Param("id") Long id, @Param("userId") Long userId);
}
