package com.belsemerch.mailing.delivery.domain;

import java.net.URI;
import java.util.UUID;

public record OutboundMail(UUID token, String recipient, String subject, String html, URI unsubscribeUrl) {
}
