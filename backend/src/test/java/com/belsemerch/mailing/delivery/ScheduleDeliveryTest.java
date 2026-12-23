package com.belsemerch.mailing.delivery;

import com.belsemerch.mailing.delivery.application.DeliverySource;
import com.belsemerch.mailing.delivery.application.JobStore;
import com.belsemerch.mailing.delivery.application.ScheduleDelivery;
import com.belsemerch.mailing.delivery.domain.CampaignMessage;
import com.belsemerch.mailing.delivery.domain.DeliveryJob;
import com.belsemerch.mailing.delivery.domain.Recipient;
import com.belsemerch.mailing.delivery.domain.TemplateRenderer;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ScheduleDeliveryTest {
    private static final Instant NOW = Instant.parse("2026-12-07T17:00:00Z");
    private static final Set<Integer> TAGS = Set.of(5, 8);
    private static final String EMAIL = "marketing@example.test";

    private final DeliverySource source = mock(DeliverySource.class);
    private final JobStore store = mock(JobStore.class);
    private final ScheduleDelivery schedule = new ScheduleDelivery(source, store, new TemplateRenderer(),
            Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void freezesPersonalizedContentForTheConfirmedAudience() {
        var request = new ScheduleDelivery.Request(UUID.randomUUID(), 7, TAGS, "ALL", "COMMERCIAL", null,
                Set.of(20), NOW.plusSeconds(300), null);
        when(source.actorId(EMAIL)).thenReturn(3);
        when(source.campaign(7)).thenReturn(new CampaignMessage(7, "Promo", "Aviso", "Primera línea\nhttps://example.test",
                "<h1>{{CAMPAIGN_NAME}}</h1><p>{{CONTACT_NAME}}</p>{{CAMPAIGN_CONTENT}}"));
        when(source.recipients(TAGS, "ALL", "COMMERCIAL", null, EMAIL, null)).thenReturn(List.of(
                recipient(20, "<Ana> $1 {{COMPANY_NAME}}", "ana@example.test"),
                recipient(21, "Otro contacto", "otro@example.test")
        ));

        assertEquals(request.id(), schedule.execute(EMAIL, request));
        var saved = ArgumentCaptor.forClass(DeliveryJob.class);
        verify(store).enqueue(saved.capture());
        var job = saved.getValue();
        assertEquals(request.scheduledAt(), job.dueAt());
        assertEquals(1, job.targets().size());
        assertEquals("""
                <h1>Promo</h1><p>&lt;Ana&gt; $1 {{COMPANY_NAME}}</p>Primera línea<br><a href="https://example.test">https://example.test</a>""",
                job.targets().getFirst().html());
    }

    @Test
    void retryWithSameIdDoesNotQueueAfterTheOriginalDate() {
        UUID id = UUID.randomUUID();
        when(source.actorId(EMAIL)).thenReturn(3);
        when(store.alreadyQueued(id, 3)).thenReturn(true);
        var request = new ScheduleDelivery.Request(id, 7, TAGS, "ANY", null, null, Set.of(20), NOW.minusSeconds(10), null);

        assertEquals(id, schedule.execute(EMAIL, request));
        verify(store, never()).enqueue(any());
        verify(source, never()).campaign(anyInt());
    }

    @Test
    void rejectsChangedAudienceWithoutAddingDifferentContacts() {
        var request = new ScheduleDelivery.Request(UUID.randomUUID(), 7, TAGS, "ANY", null, null, Set.of(20), null, null);
        when(source.recipients(TAGS, "ANY", null, null, EMAIL, null)).thenReturn(List.of(recipient(21, "Otra", "other@example.test")));
        assertThrows(IllegalArgumentException.class, () -> schedule.execute(EMAIL, request));
        verify(store, never()).enqueue(any());
    }

    @Test
    void rejectsUnresolvedRequiredTemplateValue() {
        var renderer = new TemplateRenderer();
        var campaign = new CampaignMessage(7, "Promo", "Aviso", "Contenido", "<p>{{COMMERCIAL_EMAIL}}</p>");
        var recipient = new Recipient(20, "Ana", "ana@example.test", "Empresa", "Asesor", null);
        var error = assertThrows(IllegalArgumentException.class, () -> renderer.render(campaign, recipient));
        assertTrue(error.getMessage().contains("COMMERCIAL_EMAIL"));
    }

    private Recipient recipient(int id, String name, String email) {
        return new Recipient(id, name, email, "Empresa", "Asesor", "asesor@example.test");
    }
}
