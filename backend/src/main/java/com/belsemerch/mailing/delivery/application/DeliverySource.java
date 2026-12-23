package com.belsemerch.mailing.delivery.application;

import com.belsemerch.mailing.delivery.domain.CampaignMessage;
import com.belsemerch.mailing.delivery.domain.Recipient;

import java.util.List;
import java.util.Set;

public interface DeliverySource {
    int actorId(String email);

    CampaignMessage campaign(int campaignId);

    List<Recipient> recipients(Set<Integer> tagIds, String matchMode, String contactType, String clientKind,
                               String actorEmail, Integer salesAdvisorId);
}
