package com.belsemerch.mailing.delivery.application;

import com.belsemerch.mailing.delivery.domain.OutboundMail;

public interface MailGateway {
    Result send(OutboundMail mail);

    enum Result {
        ACCEPTED, TEMPORARY_REJECTION, PERMANENT_REJECTION, UNKNOWN
    }
}
