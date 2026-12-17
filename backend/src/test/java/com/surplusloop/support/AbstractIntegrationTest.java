package com.surplusloop.support;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.testcontainers.containers.PostgreSQLContainer;

// test/.../support/AbstractIntegrationTest.java  (Ek C.4 — sahibi Ferruh)
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public abstract class AbstractIntegrationTest {
    /**
     * Tek (singleton) container: tüm test sınıfları aynı PostgreSQL'i ve aynı Spring context'ini paylaşır.
     * Not: Ek C.4'teki @Testcontainers + @Container her sınıfın sonunda container'ı durdurur; önbelleğe alınmış
     * Spring context'i ise eski porta bağlı kalır → ikinci test sınıfından itibaren bağlantı hatası. Bu yüzden
     * container JVM boyunca açık tutulur (Testcontainers/Ryuk JVM kapanınca temizler).
     */
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        postgres.start();
    }

    @Autowired protected MockMvc mvc;
    @Autowired protected ObjectMapper json;
    @Autowired protected JdbcTemplate jdbc;

    /** Örn: mvc.perform(post("/api/...").with(asUser(4, "BUYER"))) */
    protected static RequestPostProcessor asUser(long userId, String... roles) {
        return request -> {
            request.addHeader("X-Dev-User-Id", String.valueOf(userId));
            request.addHeader("X-Dev-Roles", String.join(",", roles));
            return request;
        };
    }

    @AfterEach
    void cleanDatabase() {
        jdbc.execute("""
            TRUNCATE commission_records, deliveries, sale_agreements, reservations, listing_stocks,
                     notifications, saved_searches, listing_documents, listing_photos, listings,
                     status_history, stored_files, user_roles, users, companies RESTART IDENTITY CASCADE""");
        // varsayılan komisyon config'i geri koy
        jdbc.update("INSERT INTO commission_configs (strategy_type, parameters_json, payer, active) " +
                    "SELECT 'PERCENTAGE','{\"rate\":0.03}','SELLER',TRUE WHERE NOT EXISTS (SELECT 1 FROM commission_configs WHERE active)");
    }
}
