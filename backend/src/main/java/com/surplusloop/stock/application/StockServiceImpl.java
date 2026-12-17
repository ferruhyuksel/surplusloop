package com.surplusloop.stock.application;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.common.exception.NotFoundException;
import com.surplusloop.contracts.events.ListingSoldOutEvent;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.stock.domain.ListingStock;
import com.surplusloop.stock.infrastructure.ListingStockRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * {@link StockService} gerçek implementasyonu (Bölüm 7.2, 12.4-A).
 * Miktar değiştiren tüm metotlar önce {@code SELECT ... FOR UPDATE} ile satırı kilitler.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-01
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final ListingStockRepository stockRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void initialize(Long listingId, BigDecimal totalTon) {
        if (stockRepository.existsById(listingId)) {
            throw new ConflictException("STOCK_ALREADY_INITIALIZED", "Stock already exists for listing " + listingId);
        }
        ListingStock stock = ListingStock.create(listingId, totalTon);
        stockRepository.save(stock);
        log.debug("Initialized stock listingId={} totalTon={}", listingId, stock.getTotalTon());
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void changeTotal(Long listingId, BigDecimal newTotalTon) {
        ListingStock stock = lockOrThrow(listingId);
        boolean wasSoldOut = stock.isSoldOut();
        stock.changeTotal(newTotalTon);
        stockRepository.save(stock);
        if (!wasSoldOut && stock.isSoldOut()) {
            log.info("Listing sold out after total update listingId={}", listingId);
            eventPublisher.publishEvent(new ListingSoldOutEvent(listingId));
        }
    }

    @Override
    @Transactional(readOnly = true)
    public StockSnapshot get(Long listingId) {
        return stockRepository.findById(listingId)
                .map(ListingStock::toSnapshot)
                .orElseThrow(() -> new NotFoundException("Stock for listing " + listingId + " not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<Long, StockSnapshot> getAll(Collection<Long> listingIds) {
        if (listingIds == null || listingIds.isEmpty()) {
            return Map.of();
        }
        return stockRepository.findAllById(listingIds).stream()
                .collect(Collectors.toMap(ListingStock::getListingId, ListingStock::toSnapshot));
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void revertSale(Long listingId, BigDecimal quantityTon) {
        ListingStock stock = lockOrThrow(listingId);
        stock.revertSale(quantityTon);
        stockRepository.save(stock);
        log.info("Reverted sold stock listingId={} quantityTon={}", listingId, quantityTon);
    }

    private ListingStock lockOrThrow(Long listingId) {
        return stockRepository.findByListingIdForUpdate(listingId)
                .orElseThrow(() -> new NotFoundException("Stock for listing " + listingId + " not found"));
    }
}
