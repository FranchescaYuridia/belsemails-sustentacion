package com.belsemerch.mailing.service.dto;

import java.util.List;

/**
 * Resultado de elegir destinatarios por etiquetas.
 *
 * companiesMatched  = empresas que cumplen el filtro de etiquetas
 * totalContacts     = contactos de esas empresas
 * excludedOptOut    = contactos descartados porque no aceptan correos
 * recipients        = contactos que SI recibirian el correo (totalContacts - excludedOptOut)
 */
public record RecipientSelectionResponse(
        int companiesMatched,
        int totalContacts,
        int excludedOptOut,
        List<ContactResponse> recipients
) {
}
