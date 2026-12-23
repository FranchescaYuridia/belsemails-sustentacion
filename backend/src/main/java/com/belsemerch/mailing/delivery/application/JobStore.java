package com.belsemerch.mailing.delivery.application;

import com.belsemerch.mailing.delivery.domain.DeliveryJob;

import java.util.UUID;

public interface JobStore {
    boolean alreadyQueued(UUID id, int actorId);

    void enqueue(DeliveryJob job);
}
