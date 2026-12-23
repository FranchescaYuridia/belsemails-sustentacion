package com.belsemerch.mailing.delivery.application;

import com.belsemerch.mailing.delivery.domain.DeliveryStatus;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface DispatchQueue {
    Optional<Claim> claim(Instant now, int limit, Duration window);

    boolean stillEligible(Claim claim);

    void finish(UUID token, DeliveryStatus status, String reason, Instant now);

    void retry(UUID token, String reason, Instant nextAttemptAt);

    record Claim(UUID token, int contactId, String email, String subject, String html, int attempts) {
    }
}
