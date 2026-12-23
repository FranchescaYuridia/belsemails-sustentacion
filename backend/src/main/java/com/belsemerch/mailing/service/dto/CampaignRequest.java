package com.belsemerch.mailing.service.dto;

import com.belsemerch.mailing.persistence.enums.CampaignCategory;
import lombok.Data;

@Data
public class CampaignRequest {
    private String campaignName;
    private CampaignCategory campaignCategory;
    private String subject;
    private String campaignContent;
    private Integer templateId;
}
