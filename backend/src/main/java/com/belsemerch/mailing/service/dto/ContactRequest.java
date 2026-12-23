package com.belsemerch.mailing.service.dto;

import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.persistence.enums.ContactType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record ContactRequest(
        @NotBlank(message = "Contact name is required")
        @Size(max = 200, message = "Contact name cannot exceed 200 characters")
        String contactName,

        @NotBlank(message = "Contact email is required")
        @Email(message = "Contact email is not valid")
        @Size(max = 100, message = "Contact email cannot exceed 100 characters")
        String contactEmail,

        @NotNull(message = "Contact type is required")
        ContactType contactType,

        // Si no se envia, se asume que acepta correos.
        Boolean acceptsEmails,

        @NotNull(message = "Client kind is required")
        ClientKind clientKind,

        Integer companyId,

        @NotNull(message = "Sales advisor is required")
        Integer salesAdvisorId,

        Set<Integer> tagIds
) {
}
