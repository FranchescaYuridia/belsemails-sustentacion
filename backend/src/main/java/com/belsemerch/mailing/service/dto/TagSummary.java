package com.belsemerch.mailing.service.dto;

/** Version corta de una etiqueta, para mostrarla dentro de una empresa o un contacto. */
public record TagSummary(
        Integer tagId,
        String tagName
) {
}
