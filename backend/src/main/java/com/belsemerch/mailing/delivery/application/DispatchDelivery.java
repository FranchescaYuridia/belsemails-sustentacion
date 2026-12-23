package com.belsemerch.mailing.delivery.application;

import com.belsemerch.mailing.delivery.domain.DeliveryStatus;
import com.belsemerch.mailing.delivery.domain.OutboundMail;

import java.net.URI;
import java.time.Clock;
import java.time.Duration;

public final class DispatchDelivery {
    private static final int MAX_ATTEMPTS = 3;
    private static final Duration RETRY_DELAY = Duration.ofMinutes(5);

    private final DispatchQueue queue;
    private final MailGateway gateway;
    private final Clock clock;
    private final int limit;
    private final Duration window;
    private final URI unsubscribeBase;

    public DispatchDelivery(DispatchQueue queue, MailGateway gateway, Clock clock,
                            int limit, Duration window, URI unsubscribeBase) {
        if (limit < 1 || window.isZero() || window.isNegative()) {
            throw new IllegalArgumentException("El límite SMTP y la duración deben ser positivos.");
        }
        this.queue = queue;
        this.gateway = gateway;
        this.clock = clock;
        this.limit = limit;
        this.window = window;
        this.unsubscribeBase = unsubscribeBase;
    }

    public boolean dispatchNext() {
        var claimed = queue.claim(clock.instant(), limit, window);
        if (claimed.isEmpty()) {
            return false;
        }
        var delivery = claimed.get();
        if (!queue.stillEligible(delivery)) {
            finish(delivery, DeliveryStatus.SKIPPED, "El contacto se dio de baja, cambió de correo o fue eliminado.");
            return true;
        }

        URI unsubscribeUrl = unsubscribeBase.resolve(delivery.token().toString());
        var mail = new OutboundMail(delivery.token(), delivery.email(), delivery.subject(), delivery.html(), unsubscribeUrl);
        switch (gateway.send(mail)) {
            case ACCEPTED -> finish(delivery, DeliveryStatus.SENT, null);
            case UNKNOWN -> finish(delivery, DeliveryStatus.REVIEW, "SMTP no confirmó el resultado. Verifica antes de reenviar.");
            case PERMANENT_REJECTION -> finish(delivery, DeliveryStatus.FAILED, "El servidor SMTP rechazó el correo.");
            case TEMPORARY_REJECTION -> {
                if (delivery.attempts() >= MAX_ATTEMPTS) {
                    finish(delivery, DeliveryStatus.FAILED, "Se agotaron los intentos tras rechazos temporales de SMTP.");
                } else {
                    queue.retry(delivery.token(), "Rechazo temporal de SMTP. Se reintentará automáticamente.",
                            clock.instant().plus(RETRY_DELAY));
                }
            }
        }
        return true;
    }

    private void finish(DispatchQueue.Claim delivery, DeliveryStatus status, String reason) {
        queue.finish(delivery.token(), status, reason, clock.instant());
    }
}
