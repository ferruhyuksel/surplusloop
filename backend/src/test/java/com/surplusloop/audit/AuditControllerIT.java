package com.surplusloop.audit;

import com.surplusloop.contracts.audit.AuditService;
import com.surplusloop.contracts.audit.EntityType;
import com.surplusloop.support.AbstractIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.support.TransactionTemplate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** TC-AUD-03..08 */
@Sql({"/sql/ferruh/users-fixture.sql", "/sql/ferruh/audit-fixture.sql"})
class AuditControllerIT extends AbstractIntegrationTest {

    @Autowired AuditService auditService;
    @Autowired TransactionTemplate tx;

    @Test
    void sellerSeesListingHistoryInOrder() throws Exception {
        mvc.perform(get("/api/audit/LISTING/150").with(asUser(101, "SELLER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].toStatus").value("DRAFT"))
                .andExpect(jsonPath("$[1].toStatus").value("PUBLISHED"))
                .andExpect(jsonPath("$[1].actorName").value("Test Satıcı"));
    }

    @Test
    void buyerSeesReservationAndAgreementHistorySystemActorIsNamed() throws Exception {
        mvc.perform(get("/api/audit/RESERVATION/160").with(asUser(102, "BUYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[1].actorName").value("Sistem"));
        mvc.perform(get("/api/audit/AGREEMENT/170").with(asUser(102, "BUYER")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void nonPartyIs403AndAdminCanSeeEverything() throws Exception {
        mvc.perform(get("/api/audit/AGREEMENT/170").with(asUser(103, "BUYER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/audit/LISTING/150").with(asUser(102, "BUYER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/audit/AGREEMENT/170").with(asUser(100, "ADMIN")))
                .andExpect(status().isOk());
    }

    @Test
    void unknownEntityIs404AndBadTypeIs400AndAnonymousIs401() throws Exception {
        mvc.perform(get("/api/audit/LISTING/199").with(asUser(101, "SELLER")))
                .andExpect(status().isNotFound());
        mvc.perform(get("/api/audit/INVOICE/1").with(asUser(101, "SELLER")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/audit/LISTING/150"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void auditRecordJoinsCallerTransactionAndHistoryIsAppendOnly() {
        // çağıranın transaction'ı geri alınırsa kayıt da geri alınır
        tx.executeWithoutResult(status -> {
            auditService.record(EntityType.LISTING, 150L, "PUBLISHED", "WITHDRAWN", 101L, null);
            status.setRollbackOnly();
        });
        assertThat(jdbc.queryForObject("SELECT count(*) FROM status_history WHERE to_status='WITHDRAWN'", Integer.class))
                .isZero();

        // DB trigger: değiştirilemez
        assertThatThrownBy(() -> jdbc.update("UPDATE status_history SET note='hile' WHERE entity_id=150"))
                .hasMessageContaining("append-only");
    }
}
