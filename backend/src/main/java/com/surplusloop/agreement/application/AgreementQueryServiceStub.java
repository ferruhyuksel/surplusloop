package com.surplusloop.agreement.application;

import com.surplusloop.contracts.agreement.AgreementQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

// agreement/application/AgreementQueryServiceStub.java  (sahibi Furkan — gerçek gelince sil)
@Service @RequiredArgsConstructor
public class AgreementQueryServiceStub implements AgreementQueryService {
    private final JdbcTemplate jdbc;

    public boolean isParty(Long agreementId, Long userId) {
        Integer n = jdbc.queryForObject(
            "SELECT count(*) FROM sale_agreements WHERE id=? AND (seller_id=? OR buyer_id=?)",
            Integer.class, agreementId, userId, userId);
        return n != null && n > 0;
    }
}
