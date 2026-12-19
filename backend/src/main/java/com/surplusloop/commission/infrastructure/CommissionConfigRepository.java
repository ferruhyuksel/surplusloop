package com.surplusloop.commission.infrastructure;

import com.surplusloop.commission.domain.CommissionConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommissionConfigRepository extends JpaRepository<CommissionConfig, Long> {

    Optional<CommissionConfig> findByActiveTrue();

    List<CommissionConfig> findAllByOrderByValidFromDesc();
}
