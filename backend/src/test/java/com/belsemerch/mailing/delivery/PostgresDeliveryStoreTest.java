package com.belsemerch.mailing.delivery;

import com.belsemerch.mailing.delivery.application.DispatchQueue.Claim;
import com.belsemerch.mailing.delivery.domain.CampaignMessage;
import com.belsemerch.mailing.delivery.domain.DeliveryJob;
import com.belsemerch.mailing.delivery.domain.Recipient;
import com.belsemerch.mailing.delivery.infrastructure.PostgresDeliveryStore;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.core.io.FileSystemResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

import static com.belsemerch.mailing.delivery.domain.DeliveryStatus.SENT;
import static org.junit.jupiter.api.Assertions.*;

@EnabledIfEnvironmentVariable(named = "BELSE_TEST_DB_URL", matches = "jdbc:postgresql:.*")
class PostgresDeliveryStoreTest {
    @Test
    void twoWorkersShareQuotaAndRestartDoesNotResendAnAcceptedMail() throws Exception {
        String url = System.getenv("BELSE_TEST_DB_URL");
        String user = System.getenv().getOrDefault("BELSE_TEST_DB_USER", "postgres");
        String password = System.getenv().getOrDefault("BELSE_TEST_DB_PASSWORD", "");
        String schema = "belse_test_" + UUID.randomUUID().toString().replace("-", "");
        var admin = new JdbcTemplate(new DriverManagerDataSource(url, user, password));
        admin.execute("CREATE SCHEMA " + schema);
        try {
            var data = new DriverManagerDataSource(url + (url.contains("?") ? "&" : "?") + "currentSchema=" + schema,
                    user, password);
            new ResourceDatabasePopulator(new FileSystemResource("db/00_schema.sql"),
                    new FileSystemResource("db/03_delivery.sql")).execute(data);
            verifyDispatch(new JdbcTemplate(data), new TransactionTemplate(new DataSourceTransactionManager(data)));
        } finally {
            admin.execute("DROP SCHEMA " + schema + " CASCADE");
        }
    }

    private void verifyDispatch(JdbcTemplate jdbc, TransactionTemplate transaction) throws Exception {
        var store = new PostgresDeliveryStore(jdbc);
        var now = Instant.parse("2026-12-07T17:00:00Z");
        UUID jobId = UUID.randomUUID();
        var campaign = new CampaignMessage(1, "Prueba", "Asunto", "hola", "<p>hola</p>");
        var job = new DeliveryJob(jobId, 1, campaign, now, List.of(target(1), target(2), target(3)));
        transaction.executeWithoutResult(ignored -> store.enqueue(job));
        transaction.executeWithoutResult(ignored -> store.enqueue(job));
        assertEquals(3, store.find(jobId).orElseThrow().total());
        assertTrue(transaction.execute(ignored -> store.claim(now.minusSeconds(1), 1, Duration.ofHours(2))).isEmpty());

        Callable<Optional<Claim>> claim = () -> transaction.execute(
                ignored -> store.claim(now, 1, Duration.ofHours(2)));
        try (var workers = Executors.newFixedThreadPool(2)) {
            var first = workers.submit(claim);
            var second = workers.submit(claim);
            var claims = List.of(first.get(), second.get()).stream().flatMap(Optional::stream).toList();
            assertEquals(1, claims.size());
            store.finish(claims.getFirst().token(), SENT, null, now);
            var recreatedStore = new PostgresDeliveryStore(jdbc);
            assertTrue(transaction.execute(
                    ignored -> recreatedStore.claim(now.plusSeconds(1), 1, Duration.ofHours(2))).isEmpty());
            var next = transaction.execute(
                    ignored -> recreatedStore.claim(now.plus(Duration.ofHours(2)), 1, Duration.ofHours(2)));
            assertNotEquals(claims.getFirst().token(), next.orElseThrow().token());
            assertEquals(1, recreatedStore.cancelPending(jobId));
            var summary = recreatedStore.find(jobId).orElseThrow();
            assertEquals(1, summary.sent());
            assertEquals(1, summary.sending());
            assertEquals(1, summary.cancelled());
        }
    }

    private DeliveryJob.Target target(int id) {
        var recipient = new Recipient(id, "Contacto " + id, "contacto" + id + "@example.test", "Empresa", "Asesor", null);
        return new DeliveryJob.Target(UUID.randomUUID(), recipient, "<p>hola</p>");
    }
}
