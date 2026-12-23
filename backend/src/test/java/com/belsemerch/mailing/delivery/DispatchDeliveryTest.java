package com.belsemerch.mailing.delivery;

import com.belsemerch.mailing.delivery.application.DispatchDelivery;
import com.belsemerch.mailing.delivery.application.DispatchQueue;
import com.belsemerch.mailing.delivery.application.MailGateway;
import com.belsemerch.mailing.delivery.domain.OutboundMail;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.UUID;

import static com.belsemerch.mailing.delivery.domain.DeliveryStatus.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class DispatchDeliveryTest {
    private static final Instant NOW = Instant.parse("2026-12-07T17:00:00Z");
    private static final Duration WINDOW = Duration.ofHours(2);

    private final DispatchQueue queue = mock(DispatchQueue.class);
    private final MailGateway smtp = mock(MailGateway.class);
    private final DispatchDelivery worker = new DispatchDelivery(queue, smtp, Clock.fixed(NOW, ZoneOffset.UTC),
            100, WINDOW, URI.create("https://mail.example.test/api/v1/unsubscribe/"));

    @Test
    void sendsOneMessageAndRecordsSmtpAcceptance() {
        var claim = claim(1, true);
        when(smtp.send(any())).thenReturn(MailGateway.Result.ACCEPTED);

        assertTrue(worker.dispatchNext());

        var sent = ArgumentCaptor.forClass(OutboundMail.class);
        verify(smtp).send(sent.capture());
        assertEquals("ana@example.test", sent.getValue().recipient());
        assertTrue(sent.getValue().unsubscribeUrl().getPath().endsWith(claim.token().toString()));
        verify(queue).finish(claim.token(), SENT, null, NOW);
    }

    @Test
    void lateOptOutSkipsSmtp() {
        var claim = claim(1, false);
        assertTrue(worker.dispatchNext());
        verifyNoInteractions(smtp);
        verify(queue).finish(eq(claim.token()), eq(SKIPPED), anyString(), eq(NOW));
    }

    @Test
    void explicitTemporaryRejectionCanRetry() {
        var claim = claim(1, true);
        when(smtp.send(any())).thenReturn(MailGateway.Result.TEMPORARY_REJECTION);
        assertTrue(worker.dispatchNext());
        verify(queue).retry(eq(claim.token()), anyString(), eq(NOW.plusSeconds(300)));
    }

    @Test
    void temporaryRejectionAtAttemptLimitFinishesWithFailure() {
        var claim = claim(3, true);
        when(smtp.send(any())).thenReturn(MailGateway.Result.TEMPORARY_REJECTION);
        assertTrue(worker.dispatchNext());
        verify(queue).finish(eq(claim.token()), eq(FAILED), anyString(), eq(NOW));
        verify(queue, never()).retry(any(), anyString(), any());
    }

    @Test
    void ambiguousSmtpResultRequiresReviewInsteadOfRedelivery() {
        var claim = claim(1, true);
        when(smtp.send(any())).thenReturn(MailGateway.Result.UNKNOWN);
        assertTrue(worker.dispatchNext());
        verify(queue).finish(eq(claim.token()), eq(REVIEW), anyString(), eq(NOW));
        verify(queue, never()).retry(any(), anyString(), any());
    }

    @Test
    void capacityOrAnEmptyQueueStopsTheWorkerForThisTick() {
        when(queue.claim(NOW, 100, WINDOW)).thenReturn(Optional.empty());
        assertFalse(worker.dispatchNext());
        verifyNoInteractions(smtp);
    }

    private DispatchQueue.Claim claim(int attempts, boolean eligible) {
        var claim = new DispatchQueue.Claim(UUID.randomUUID(), 20, "ana@example.test", "Aviso", "<p>Hola</p>", attempts);
        when(queue.claim(NOW, 100, WINDOW)).thenReturn(Optional.of(claim));
        when(queue.stillEligible(claim)).thenReturn(eligible);
        return claim;
    }
}
