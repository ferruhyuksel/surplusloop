package com.surplusloop.agreement.infrastructure;

import com.surplusloop.agreement.domain.Delivery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface DeliveryRepository extends JpaRepository<Delivery, Long> {

    Optional<Delivery> findByAgreementId(Long agreementId);
}
