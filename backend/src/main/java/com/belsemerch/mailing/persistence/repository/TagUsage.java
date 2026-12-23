package com.belsemerch.mailing.persistence.repository;

/** Cuantas empresas usan una etiqueta (resultado de una consulta agrupada). */
public record TagUsage(Integer tagId, Long companyCount) {
}
