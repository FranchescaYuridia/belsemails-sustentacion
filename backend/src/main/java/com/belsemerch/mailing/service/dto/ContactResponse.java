package com.belsemerch.mailing.service.dto;

import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.persistence.enums.ContactType;

import java.util.List;

public record ContactResponse(
        Integer contactId,
        String contactName,
        String contactEmail,
        ContactType contactType,
        ClientKind clientKind,
        boolean acceptsEmails,
        Integer companyId,
        String companyName,
        // Etiquetas propias: sector o lo que más pide. El formulario guarda solo estas.
        List<TagSummary> tags,
        // Etiquetas de la empresa. El filtro de destinatarios usa la unión de ambas.
        List<TagSummary> companyTags,
        Integer salesAdvisorId,
        String salesAdvisorName
) {
}
