package com.belsemerch.mailing.delivery.application;

import com.belsemerch.mailing.delivery.domain.DeliveryStatus;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DeliveryHistory {
    List<Summary> list(int limit, long offset);

    List<Summary> upcoming(Instant now);

    List<Summary> recent(int limit);

    Optional<Summary> find(UUID jobId);

    List<RecipientResult> recipients(UUID jobId, int limit, long offset);

    int cancelPending(UUID jobId);

    boolean unsubscribe(UUID token);

    record Summary(UUID jobId, String campaignName, String subject, Instant scheduledAt, Instant createdAt,
                   long total, long pending, long sending, long sent, long failed,
                   long skipped, long cancelled, long review) {
    }

    record RecipientResult(int contactId, String name, String email, DeliveryStatus status,
                           int attempts, String reason, Instant finishedAt) {
    }
}
