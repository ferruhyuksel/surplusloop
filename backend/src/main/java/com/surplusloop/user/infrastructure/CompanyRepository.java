package com.surplusloop.user.infrastructure;

import com.surplusloop.user.domain.Company;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompanyRepository extends JpaRepository<Company, Long> {
    boolean existsByTaxNumber(String taxNumber);
}
