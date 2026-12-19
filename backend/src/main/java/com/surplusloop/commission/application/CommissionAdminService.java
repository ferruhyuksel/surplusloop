package com.surplusloop.commission.application;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.surplusloop.commission.api.dto.CommissionConfigOverviewResponse;
import com.surplusloop.commission.api.dto.CommissionConfigResponse;
import com.surplusloop.commission.api.dto.CommissionRecordResponse;
import com.surplusloop.commission.api.dto.CreateCommissionConfigRequest;
import com.surplusloop.commission.domain.CommissionConfig;
import com.surplusloop.commission.domain.CommissionRecord;
import com.surplusloop.commission.domain.CommissionRecordStatus;
import com.surplusloop.commission.domain.CommissionStrategy;
import com.surplusloop.commission.domain.CommissionStrategyResolver;
import com.surplusloop.commission.infrastructure.CommissionConfigRepository;
import com.surplusloop.commission.infrastructure.CommissionRecordRepository;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.common.exception.ValidationException;
import com.surplusloop.contracts.user.CurrentUserProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CommissionAdminService {

    private final CommissionConfigRepository configRepository;
    private final CommissionRecordRepository recordRepository;
    private final CommissionStrategyResolver strategyResolver;
    private final CurrentUserProvider currentUserProvider;
    private final ObjectMapper objectMapper;
    private final Clock clock;

    @Transactional(readOnly = true)
    public CommissionConfigOverviewResponse getOverview() {
        CommissionConfig active = configRepository.findByActiveTrue()
                .orElseThrow(() -> new NotFoundException("Active commission configuration not found"));
        List<CommissionConfigResponse> history = configRepository.findAllByOrderByValidFromDesc().stream()
                .map(this::toConfigResponse)
                .toList();
        return new CommissionConfigOverviewResponse(toConfigResponse(active), history);
    }

    @Transactional
    public CommissionConfigResponse createConfig(CreateCommissionConfigRequest request) {
        CommissionStrategy strategy = strategyResolver.resolve(request.strategyType());
        strategy.validateParameters(request.parameters());

        String serializedParams = writeJson(request.parameters());

        configRepository.findByActiveTrue().ifPresent(existing -> {
            existing.deactivate();
            configRepository.saveAndFlush(existing);
        });

        CommissionConfig saved = configRepository.save(new CommissionConfig(
                request.strategyType(),
                serializedParams,
                request.payer(),
                true,
                Instant.now(clock),
                currentUserProvider.currentUserId()
        ));
        return toConfigResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<CommissionRecordResponse> listRecords(CommissionRecordStatus status, Instant from, Instant to) {
        Specification<CommissionRecord> spec = Specification.where(null);
        if (status != null) {
            spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        }
        if (from != null) {
            spec = spec.and((root, query, cb) -> cb.greaterThanOrEqualTo(root.get("calculatedAt"), from));
        }
        if (to != null) {
            spec = spec.and((root, query, cb) -> cb.lessThanOrEqualTo(root.get("calculatedAt"), to));
        }
        return recordRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "calculatedAt")).stream()
                .map(this::toRecordResponse)
                .toList();
    }

    private CommissionConfigResponse toConfigResponse(CommissionConfig config) {
        return new CommissionConfigResponse(
                config.getId(),
                config.getStrategyType(),
                readJson(config.getParametersJson()),
                config.getParametersJson(),
                config.getPayer(),
                config.isActive(),
                config.getValidFrom(),
                config.getCreatedBy()
        );
    }

    private CommissionRecordResponse toRecordResponse(CommissionRecord record) {
        return new CommissionRecordResponse(
                record.getId(),
                record.getAgreementId(),
                record.getBaseAmountTry(),
                record.getCommissionAmountTry(),
                record.getStrategyType(),
                record.getParametersJson(),
                record.getPayer(),
                record.getStatus(),
                record.getCalculatedAt()
        );
    }

    private String writeJson(JsonNode node) {
        try {
            return objectMapper.writeValueAsString(node);
        } catch (JsonProcessingException e) {
            throw new ValidationException("Failed to serialize commission parameters");
        }
    }

    private JsonNode readJson(String raw) {
        try {
            return objectMapper.readTree(raw);
        } catch (JsonProcessingException e) {
            throw new ValidationException("Invalid commission parameters JSON");
        }
    }
}
