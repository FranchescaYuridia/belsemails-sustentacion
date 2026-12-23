package com.belsemerch.mailing.delivery.domain;

public record CampaignMessage(int id, String name, String subject, String content, String html) {
    public CampaignMessage {
        if (subject == null || subject.isBlank() || subject.indexOf('\r') >= 0 || subject.indexOf('\n') >= 0) {
            throw new IllegalArgumentException("El asunto del correo es inválido.");
        }
        if (html == null || html.isBlank()) {
            throw new IllegalArgumentException("La campaña necesita una plantilla con contenido.");
        }
    }
}
