package com.belsemerch.mailing.delivery.domain;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DeliveryJob(UUID id, int actorId, CampaignMessage campaign, Instant dueAt, List<Target> targets) {
    public DeliveryJob {
        targets = List.copyOf(targets);
    }

    public record Target(UUID unsubscribeToken, Recipient recipient, String html) {
    }
}
