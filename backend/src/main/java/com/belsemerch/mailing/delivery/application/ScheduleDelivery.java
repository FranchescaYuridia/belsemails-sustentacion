package com.belsemerch.mailing.delivery.application;

import com.belsemerch.mailing.delivery.domain.DeliveryJob;
import com.belsemerch.mailing.delivery.domain.Recipient;
import com.belsemerch.mailing.delivery.domain.TemplateRenderer;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public final class ScheduleDelivery {
    private final DeliverySource source;
    private final JobStore store;
    private final TemplateRenderer renderer;
    private final Clock clock;

    public ScheduleDelivery(DeliverySource source, JobStore store, TemplateRenderer renderer, Clock clock) {
        this.source = source;
        this.store = store;
        this.renderer = renderer;
        this.clock = clock;
    }

    public UUID execute(String actorEmail, Request request) {
        int actorId = source.actorId(actorEmail);
        if (store.alreadyQueued(request.id(), actorId)) {
            return request.id();
        }

        Instant now = clock.instant();
        if (request.scheduledAt() != null && !request.scheduledAt().isAfter(now)) {
            throw new IllegalArgumentException("La fecha programada debe estar en el futuro.");
        }
        List<Recipient> selected = source.recipients(
                request.tagIds(), request.matchMode(), request.contactType(), request.clientKind(),
                actorEmail, request.salesAdvisorId())
                .stream()
                .filter(recipient -> request.contactIds().contains(recipient.id()))
                .toList();
        if (selected.size() != request.contactIds().size() || selected.isEmpty()) {
            throw new IllegalArgumentException("La selección cambió. Vuelve a consultar los destinatarios.");
        }
        long addresses = selected.stream()
                .map(recipient -> recipient.email().trim().toLowerCase(Locale.ROOT))
                .collect(Collectors.toSet()).size();
        if (addresses != selected.size()) {
            throw new IllegalArgumentException("La selección contiene correos duplicados. Revisa los contactos.");
        }

        var campaign = source.campaign(request.campaignId());
        var targets = selected.stream()
                .map(recipient -> new DeliveryJob.Target(UUID.randomUUID(), recipient, renderer.render(campaign, recipient)))
                .toList();
        Instant dueAt = request.scheduledAt() == null ? now : request.scheduledAt();
        store.enqueue(new DeliveryJob(request.id(), actorId, campaign, dueAt, targets));
        return request.id();
    }

    public record Request(UUID id, int campaignId, Set<Integer> tagIds, String matchMode,
                          String contactType, String clientKind, Set<Integer> contactIds, Instant scheduledAt,
                          Integer salesAdvisorId) {
    }
}
