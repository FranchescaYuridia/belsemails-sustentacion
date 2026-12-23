package com.belsemerch.mailing.service.dto;

import com.belsemerch.mailing.persistence.enums.CampaignCategory;

public record CampaignResponse(
        int campaignId,
        String campaignName,
        CampaignCategory campaignCategory,
        String subject,
        String campaignContent,
        String campaignStructure,
        Integer templateId,
        String templateName) {
}
