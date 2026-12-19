package com.surplusloop.agreement.application;

import com.surplusloop.agreement.infrastructure.SaleAgreementRepository;
import com.surplusloop.contracts.agreement.AgreementQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AgreementQueryServiceImpl implements AgreementQueryService {

    private final SaleAgreementRepository agreementRepository;

    @Override
    @Transactional(readOnly = true)
    public boolean isParty(Long agreementId, Long userId) {
        if (agreementId == null || userId == null) {
            return false;
        }
        return agreementRepository.isParty(agreementId, userId);
    }
}
