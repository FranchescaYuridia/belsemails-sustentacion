package com.belsemerch.mailing.persistence.enums;

public enum PermissionName {
    TEMPLATE_READ,
    TEMPLATE_CREATE,
    TEMPLATE_UPDATE,
    TEMPLATE_DELETE,

    CAMPAIGN_READ,
    CAMPAIGN_CREATE,
    CAMPAIGN_UPDATE,
    CAMPAIGN_DELETE,

    // Clientes: empresas, contactos y etiquetas.
    CLIENT_READ,
    CLIENT_CREATE,
    CLIENT_UPDATE,
    CLIENT_DELETE,

    CLIENT_PORTFOLIO_READ,
    // Baja o reactivación de correos, sin permiso para editar el resto del cliente.
    CLIENT_OPT_OUT,
    MAILING_READ,
    MAILING_SEND
}
