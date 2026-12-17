package com.surplusloop.contracts.agreement;

public interface AgreementQueryService {
    boolean isParty(Long agreementId, Long userId);
}
