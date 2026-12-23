package com.belsemerch.mailing.service.dto;

/** Cuántas empresas y cuántos contactos usan esta etiqueta. */
public record TagResponse(
        Integer tagId,
        String tagName,
        long companyCount,
        long contactCount
) {
}
