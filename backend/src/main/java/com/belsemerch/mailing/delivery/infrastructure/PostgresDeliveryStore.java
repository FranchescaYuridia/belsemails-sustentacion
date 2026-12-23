package com.belsemerch.mailing.delivery.infrastructure;

import com.belsemerch.mailing.delivery.application.DeliveryHistory;
import com.belsemerch.mailing.delivery.application.DispatchQueue;
import com.belsemerch.mailing.delivery.application.JobStore;
import com.belsemerch.mailing.delivery.domain.DeliveryJob;
import com.belsemerch.mailing.delivery.domain.DeliveryStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Duration;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PostgresDeliveryStore implements JobStore, DispatchQueue, DeliveryHistory {
    private static final long QUOTA_LOCK = 622605107L;
    private static final Duration CLAIM_TIMEOUT = Duration.ofMinutes(5);
    private static final String SUMMARY = """
            SELECT j.job_id, j.campaign_name, j.subject, j.scheduled_at, j.created_at,
                   count(d.token) AS total,
                   count(*) FILTER (WHERE d.status = 'PENDING') AS pending,
                   count(*) FILTER (WHERE d.status = 'SENDING') AS sending,
                   count(*) FILTER (WHERE d.status = 'SENT') AS sent,
                   count(*) FILTER (WHERE d.status = 'FAILED') AS failed,
                   count(*) FILTER (WHERE d.status = 'SKIPPED') AS skipped,
                   count(*) FILTER (WHERE d.status = 'CANCELLED') AS cancelled,
                   count(*) FILTER (WHERE d.status = 'REVIEW') AS review
            FROM mailing_job j LEFT JOIN mailing_delivery d ON d.job_id = j.job_id
            """;
    private static final RowMapper<Summary> SUMMARY_ROW = (rs, row) -> new Summary(
            rs.getObject("job_id", UUID.class), rs.getString("campaign_name"), rs.getString("subject"),
            instant(rs, "scheduled_at"), instant(rs, "created_at"), rs.getLong("total"),
            rs.getLong("pending"), rs.getLong("sending"), rs.getLong("sent"), rs.getLong("failed"),
            rs.getLong("skipped"), rs.getLong("cancelled"), rs.getLong("review"));

    private final JdbcTemplate db;

    public PostgresDeliveryStore(JdbcTemplate db) {
        this.db = db;
    }

    @Override
    public boolean alreadyQueued(UUID id, int actorId) {
        List<Integer> owners = db.queryForList("SELECT actor_id FROM mailing_job WHERE job_id = ?", Integer.class, id);
        if (owners.isEmpty()) {
            return false;
        }
        if (owners.getFirst() != actorId) {
            throw new IllegalArgumentException("El identificador de envío ya está en uso.");
        }
        return true;
    }

    @Override
    @Transactional
    public void enqueue(DeliveryJob job) {
        int inserted = db.update("""
                INSERT INTO mailing_job (job_id, actor_id, campaign_id, campaign_name, subject, scheduled_at)
                VALUES (?, ?, ?, ?, ?, ?) ON CONFLICT (job_id) DO NOTHING
                """, job.id(), job.actorId(), job.campaign().id(), job.campaign().name(),
                job.campaign().subject(), utc(job.dueAt()));
        if (inserted == 0) {
            alreadyQueued(job.id(), job.actorId());
            return;
        }

        db.batchUpdate("""
                INSERT INTO mailing_delivery
                (token, job_id, contact_id, recipient_name, recipient_email, html, next_attempt_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, job.targets(), 100, (statement, target) -> {
            statement.setObject(1, target.unsubscribeToken());
            statement.setObject(2, job.id());
            statement.setInt(3, target.recipient().id());
            statement.setString(4, target.recipient().name());
            statement.setString(5, target.recipient().email());
            statement.setString(6, target.html());
            statement.setObject(7, utc(job.dueAt()));
        });
    }

    @Override
    @Transactional
    public Optional<Claim> claim(Instant now, int limit, Duration window) {
        // Reserva y conteo comparten transacción y bloqueo entre instancias.
        db.queryForList("SELECT pg_advisory_xact_lock(?)", QUOTA_LOCK);
        db.update("""
                UPDATE mailing_delivery SET status = 'REVIEW', finished_at = ?,
                    reason = 'Proceso interrumpido. Verifica el resultado antes de reenviar.'
                WHERE status = 'SENDING' AND claimed_at < ?
                """, utc(now), utc(now.minus(CLAIM_TIMEOUT)));

        Long attempts = db.queryForObject("""
                SELECT count(*) FROM mailing_attempt WHERE reserved_at > ?
                """, Long.class, utc(now.minus(window)));
        if (attempts != null && attempts >= limit) {
            return Optional.empty();
        }

        var claim = db.query("""
                WITH next_delivery AS (
                    SELECT token FROM mailing_delivery
                    WHERE status = 'PENDING' AND next_attempt_at <= ?
                    ORDER BY next_attempt_at, token LIMIT 1 FOR UPDATE SKIP LOCKED
                )
                UPDATE mailing_delivery d
                SET status = 'SENDING', claimed_at = ?, attempts = attempts + 1, reason = NULL
                FROM next_delivery n, mailing_job j
                WHERE d.token = n.token AND d.job_id = j.job_id
                RETURNING d.token, d.contact_id, d.recipient_email, j.subject, d.html, d.attempts
                """, (rs, row) -> new Claim(rs.getObject("token", UUID.class), rs.getInt("contact_id"),
                rs.getString("recipient_email"), rs.getString("subject"), rs.getString("html"), rs.getInt("attempts")),
                utc(now), utc(now)).stream().findFirst();

        claim.ifPresent(delivery -> db.update("""
                INSERT INTO mailing_attempt (token, attempt_number, reserved_at) VALUES (?, ?, ?)
                """, delivery.token(), delivery.attempts(), utc(now)));
        return claim;
    }

    @Override
    public boolean stillEligible(Claim claim) {
        return Boolean.TRUE.equals(db.queryForObject("""
                SELECT EXISTS (SELECT 1 FROM contact WHERE contact_id = ? AND accepts_emails
                    AND lower(contact_email) = lower(?))
                """, Boolean.class, claim.contactId(), claim.email()));
    }

    @Override
    public void finish(UUID token, DeliveryStatus status, String reason, Instant now) {
        if (status == DeliveryStatus.SKIPPED) {
            releaseUnusedAttempt(token, reason, now);
            return;
        }
        db.update("""
                UPDATE mailing_delivery SET status = ?, reason = ?, finished_at = ?
                WHERE token = ? AND status = 'SENDING'
                """, status.name(), reason, utc(now), token);
    }

    private void releaseUnusedAttempt(UUID token, String reason, Instant now) {
        db.update("""
                WITH skipped AS (
                    UPDATE mailing_delivery SET status = 'SKIPPED', reason = ?, finished_at = ?, attempts = attempts - 1
                    WHERE token = ? AND status = 'SENDING'
                    RETURNING token, attempts + 1 AS reservation
                )
                DELETE FROM mailing_attempt a USING skipped s
                WHERE a.token = s.token AND a.attempt_number = s.reservation
                """, reason, utc(now), token);
    }

    @Override
    public void retry(UUID token, String reason, Instant nextAttemptAt) {
        db.update("""
                UPDATE mailing_delivery SET status = 'PENDING', reason = ?, next_attempt_at = ?, claimed_at = NULL
                WHERE token = ? AND status = 'SENDING'
                """, reason, utc(nextAttemptAt), token);
    }

    @Override
    public List<Summary> list(int limit, long offset) {
        return db.query(SUMMARY + """
                GROUP BY j.job_id ORDER BY j.created_at DESC, j.job_id DESC LIMIT ? OFFSET ?
                """, SUMMARY_ROW, limit, offset);
    }

    @Override
    public List<Summary> upcoming(Instant now) {
        return db.query(SUMMARY + """
                GROUP BY j.job_id
                HAVING count(*) FILTER (WHERE d.status = 'PENDING') > 0 AND j.scheduled_at > ?
                ORDER BY j.scheduled_at, j.job_id
                """, SUMMARY_ROW, utc(now));
    }

    @Override
    public List<Summary> recent(int limit) {
        return db.query(SUMMARY + """
                GROUP BY j.job_id ORDER BY j.created_at DESC, j.job_id DESC LIMIT ?
                """, SUMMARY_ROW, limit);
    }

    @Override
    public Optional<Summary> find(UUID jobId) {
        return db.query(SUMMARY + "WHERE j.job_id = ? GROUP BY j.job_id", SUMMARY_ROW, jobId)
                .stream().findFirst();
    }

    @Override
    public List<RecipientResult> recipients(UUID jobId, int limit, long offset) {
        return db.query("""
                SELECT contact_id, recipient_name, recipient_email, status, attempts, reason, finished_at
                FROM mailing_delivery WHERE job_id = ?
                ORDER BY recipient_name, contact_id LIMIT ? OFFSET ?
                """, (rs, row) -> new RecipientResult(rs.getInt("contact_id"), rs.getString("recipient_name"),
                rs.getString("recipient_email"), DeliveryStatus.valueOf(rs.getString("status")),
                rs.getInt("attempts"), rs.getString("reason"), instant(rs, "finished_at")), jobId, limit, offset);
    }

    @Override
    public int cancelPending(UUID jobId) {
        return db.update("""
                UPDATE mailing_delivery SET status = 'CANCELLED', finished_at = now(), reason = NULL
                WHERE job_id = ? AND status = 'PENDING'
                """, jobId);
    }

    @Override
    @Transactional
    public boolean unsubscribe(UUID token) {
        var emails = db.queryForList("""
                SELECT recipient_email FROM mailing_delivery
                WHERE token = ? AND status IN ('SENDING', 'SENT', 'REVIEW')
                """, String.class, token);
        if (emails.isEmpty()) {
            return false;
        }
        db.update("UPDATE contact SET accepts_emails = false WHERE lower(contact_email) = lower(?)", emails.getFirst());
        return true;
    }

    private static OffsetDateTime utc(Instant instant) {
        return instant.atOffset(ZoneOffset.UTC);
    }

    private static Instant instant(ResultSet rs, String column) throws SQLException {
        var timestamp = rs.getObject(column, OffsetDateTime.class);
        return timestamp == null ? null : timestamp.toInstant();
    }
}
