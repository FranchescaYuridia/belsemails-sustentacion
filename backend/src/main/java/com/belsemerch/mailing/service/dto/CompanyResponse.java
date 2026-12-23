package com.belsemerch.mailing.service.dto;

import java.util.List;

public record CompanyResponse(
        Integer companyId,
        String ruc,
        String companyName,
        List<TagSummary> tags
) {
}
