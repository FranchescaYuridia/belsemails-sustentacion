package com.belsemerch.mailing.service.dto;

import com.belsemerch.mailing.persistence.enums.TemplateStatus;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Data
public class TemplateRequest {
    private String templateName;
    private String description;
    private String htmlStructure;
    private TemplateStatus status;
}
