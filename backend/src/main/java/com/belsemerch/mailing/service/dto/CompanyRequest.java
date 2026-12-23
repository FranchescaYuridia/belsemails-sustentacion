package com.belsemerch.mailing.service.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record CompanyRequest(
        @NotBlank(message = "RUC is required")
        @Pattern(regexp = "\\d{11}", message = "RUC must have exactly 11 digits")
        String ruc,

        @NotBlank(message = "Company name is required")
        @Size(max = 200, message = "Company name cannot exceed 200 characters")
        String companyName,

        // Ids de las etiquetas de la empresa (puede ir vacio o null).
        Set<Integer> tagIds
) {
}
