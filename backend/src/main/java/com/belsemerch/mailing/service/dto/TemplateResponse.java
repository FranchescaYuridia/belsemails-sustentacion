package com.belsemerch.mailing.service.dto;

import com.belsemerch.mailing.persistence.enums.TemplateStatus;

import java.util.Set;

public record TemplateResponse(
        int templateId,
        String templateName,
        String description,
        String htmlStructure,
        TemplateStatus status,
        Set<String> variables) {
}
