package com.surplusloop.commission.infrastructure;

import com.surplusloop.commission.domain.CommissionRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface CommissionRecordRepository
        extends JpaRepository<CommissionRecord, Long>, JpaSpecificationExecutor<CommissionRecord> {

    Optional<CommissionRecord> findByAgreementId(Long agreementId);
}
