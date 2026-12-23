package com.belsemerch.mailing.security;

import com.belsemerch.mailing.service.SalesAdvisorService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Resuelve a qué cartera pertenece una selección de destinatarios. */
@Component
@RequiredArgsConstructor
public class AudienceScope {
    private final SalesAdvisorService salesAdvisorService;

    /**
     * El asesor siempre queda en su cartera, aunque envíe otro asesor.
     * Marketing y Sistemas pueden elegir una cartera o ver todas.
     */
    public String advisorEmail(Integer requestedAdvisorId, String actorEmail) {
        if (!CurrentAccess.managesAllClients()) {
            return actorEmail;
        }
        if (requestedAdvisorId == null) {
            return null;
        }
        return salesAdvisorService.emailOf(requestedAdvisorId);
    }
}
