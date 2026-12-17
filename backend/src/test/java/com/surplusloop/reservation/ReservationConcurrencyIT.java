package com.surplusloop.reservation;

import com.surplusloop.common.exception.ConflictException;
import com.surplusloop.contracts.stock.StockService;
import com.surplusloop.contracts.stock.StockSnapshot;
import com.surplusloop.reservation.api.dto.CancelReservationRequest;
import com.surplusloop.reservation.api.dto.CreateReservationRequest;
import com.surplusloop.reservation.application.ReservationService;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * TC-RSV-16..18, TC-RSV-27 — Gerçek PostgreSQL üzerinde karamsar kilit ({@code SELECT ... FOR UPDATE}) testleri.
 * // AI-assisted: docs/ai-log/emircan.md#AI-emircan-02
 */
@Sql("/sql/emircan/reservation-fixture.sql")
class ReservationConcurrencyIT extends AbstractIntegrationTest {

    @Autowired ReservationService reservationService;
    @Autowired StockService stockService;

    @RepeatedTest(20)
    void tenBuyersRequestThreeTonsEachFromTenTonStock() throws Exception {
        int threadCount = 10;
        ExecutorService pool = Executors.newFixedThreadPool(threadCount);
        CountDownLatch ready = new CountDownLatch(threadCount);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger insufficientConflicts = new AtomicInteger();
        List<Throwable> unexpectedErrors = new ArrayList<>();

        try {
            List<Future<Void>> futures = new ArrayList<>();
            for (int i = 0; i < threadCount; i++) {
                long buyerId = 410L + i;
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    runAs(buyerId, "BUYER", () -> {
                        try {
                            reservationService.create(401L, new CreateReservationRequest(new BigDecimal("3.000"), "Paralel"));
                            succeeded.incrementAndGet();
                        } catch (ConflictException ex) {
                            if ("INSUFFICIENT_QUANTITY".equals(ex.getCode())) {
                                insufficientConflicts.incrementAndGet();
                            } else {
                                synchronized (unexpectedErrors) {
                                    unexpectedErrors.add(ex);
                                }
                            }
                        } catch (Throwable t) {
                            synchronized (unexpectedErrors) {
                                unexpectedErrors.add(t);
                            }
                        }
                        return null;
                    });
                    return null;
                }));
            }

            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            for (Future<Void> f : futures) {
                f.get(15, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        assertThat(unexpectedErrors).isEmpty();
        assertThat(succeeded.get()).isEqualTo(3);
        assertThat(insufficientConflicts.get()).isEqualTo(7);

        StockSnapshot stock = stockService.get(401L);
        assertThat(stock.totalTon()).isEqualByComparingTo("10.000");
        assertThat(stock.reservedTon()).isEqualByComparingTo("9.000");
        assertThat(stock.soldTon()).isEqualByComparingTo("0.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("1.000");

        Integer activeCount = jdbc.queryForObject(
                "SELECT count(*) FROM reservations WHERE listing_id = 401 AND status = 'PENDING'",
                Integer.class);
        assertThat(activeCount).isEqualTo(3);
    }

    @Test
    void twoBuyersRequestSixTonsEachFromTenTonStockExactlyOneSucceeds() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();

        try {
            List<Future<Void>> futures = new ArrayList<>();
            for (long buyerId : List.of(410L, 411L)) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    runAs(buyerId, "BUYER", () -> {
                        try {
                            reservationService.create(401L, new CreateReservationRequest(new BigDecimal("6.000"), null));
                            succeeded.incrementAndGet();
                        } catch (ConflictException ex) {
                            if ("INSUFFICIENT_QUANTITY".equals(ex.getCode())) {
                                conflicts.incrementAndGet();
                            } else {
                                throw ex;
                            }
                        }
                        return null;
                    });
                    return null;
                }));
            }

            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            for (Future<Void> f : futures) {
                f.get(15, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        assertThat(succeeded.get()).isEqualTo(1);
        assertThat(conflicts.get()).isEqualTo(1);

        StockSnapshot stock = stockService.get(401L);
        assertThat(stock.reservedTon()).isEqualByComparingTo("6.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("4.000");
    }

    @Test
    void concurrentCancelAndNewReservationPreserveExactStockConsistency() throws Exception {
        // İlan 402: total=5.000, reserved=2.000 (rez 451, alıcı 402), available=3.000
        // Alıcı 402 rez 451'i iptal ederken Alıcı 403 aynı anda 4.000 ton talep eder.
        // Kilit sırası hangisi önce girerse girsin stok her zaman aktif rezervasyon toplamına eşit kalmalıdır.
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger newResSuccess = new AtomicInteger();

        try {
            Future<Void> cancelFuture = pool.submit(() -> {
                ready.countDown();
                start.await(5, TimeUnit.SECONDS);
                runAs(402L, "BUYER", () -> {
                    reservationService.cancel(451L, new CancelReservationRequest("İptal"));
                    return null;
                });
                return null;
            });

            Future<Void> createFuture = pool.submit(() -> {
                ready.countDown();
                start.await(5, TimeUnit.SECONDS);
                runAs(403L, "BUYER", () -> {
                    try {
                        reservationService.create(402L, new CreateReservationRequest(new BigDecimal("4.000"), null));
                        newResSuccess.incrementAndGet();
                    } catch (ConflictException ex) {
                        assertThat(ex.getCode()).isEqualTo("INSUFFICIENT_QUANTITY");
                    }
                    return null;
                });
                return null;
            });

            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            cancelFuture.get(15, TimeUnit.SECONDS);
            createFuture.get(15, TimeUnit.SECONDS);
        } finally {
            pool.shutdownNow();
        }

        StockSnapshot stock = stockService.get(402L);
        BigDecimal sumActive = jdbc.queryForObject(
                "SELECT COALESCE(SUM(quantity_ton), 0) FROM reservations WHERE listing_id = 402 AND status IN ('PENDING','ACCEPTED')",
                BigDecimal.class);
        assertThat(stock.reservedTon()).isEqualByComparingTo(sumActive);
        assertThat(stock.availableTon()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
        if (newResSuccess.get() == 1) {
            assertThat(stock.reservedTon()).isEqualByComparingTo("4.000");
        } else {
            assertThat(stock.reservedTon()).isEqualByComparingTo("0.000");
        }
    }

    @Test
    void sameBuyerConcurrentRequestsAllowOnlyOneAndReturnDuplicateActive() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger succeeded = new AtomicInteger();
        AtomicInteger duplicateConflicts = new AtomicInteger();
        List<Throwable> unexpectedErrors = new ArrayList<>();

        try {
            List<Future<Void>> futures = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                futures.add(pool.submit(() -> {
                    ready.countDown();
                    start.await(5, TimeUnit.SECONDS);
                    runAs(410L, "BUYER", () -> {
                        try {
                            reservationService.create(401L, new CreateReservationRequest(new BigDecimal("3.000"), null));
                            succeeded.incrementAndGet();
                        } catch (ConflictException ex) {
                            if ("DUPLICATE_ACTIVE_RESERVATION".equals(ex.getCode())) {
                                duplicateConflicts.incrementAndGet();
                            } else {
                                synchronized (unexpectedErrors) {
                                    unexpectedErrors.add(ex);
                                }
                            }
                        } catch (Throwable t) {
                            synchronized (unexpectedErrors) {
                                unexpectedErrors.add(t);
                            }
                        }
                        return null;
                    });
                    return null;
                }));
            }

            assertThat(ready.await(5, TimeUnit.SECONDS)).isTrue();
            start.countDown();
            for (Future<Void> f : futures) {
                f.get(15, TimeUnit.SECONDS);
            }
        } finally {
            pool.shutdownNow();
        }

        assertThat(unexpectedErrors).isEmpty();
        assertThat(succeeded.get()).isEqualTo(1);
        assertThat(duplicateConflicts.get()).isEqualTo(1);

        StockSnapshot stock = stockService.get(401L);
        assertThat(stock.reservedTon()).isEqualByComparingTo("3.000");
        assertThat(stock.availableTon()).isEqualByComparingTo("7.000");
    }

    private static <T> T runAs(Long userId, String role, Callable<T> action) throws Exception {
        var auth = new UsernamePasswordAuthenticationToken(
                userId, null, List.of(new SimpleGrantedAuthority("ROLE_" + role)));
        SecurityContextHolder.getContext().setAuthentication(auth);
        try {
            return action.call();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
