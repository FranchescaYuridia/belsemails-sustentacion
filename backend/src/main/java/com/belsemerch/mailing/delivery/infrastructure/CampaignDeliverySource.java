package com.belsemerch.mailing.delivery.infrastructure;

import com.belsemerch.mailing.delivery.application.DeliverySource;
import com.belsemerch.mailing.delivery.domain.CampaignMessage;
import com.belsemerch.mailing.delivery.domain.Recipient;
import com.belsemerch.mailing.exception.notFound.NotFoundException;
import com.belsemerch.mailing.persistence.entity.BelseUser;
import com.belsemerch.mailing.persistence.entity.Contact;
import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.persistence.enums.ContactType;
import com.belsemerch.mailing.persistence.repository.UserRepository;
import com.belsemerch.mailing.security.AudienceScope;
import com.belsemerch.mailing.service.CampaignService;
import com.belsemerch.mailing.service.RecipientService;
import com.belsemerch.mailing.service.dto.TagMatchMode;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Component
public class CampaignDeliverySource implements DeliverySource {
    private final CampaignService campaigns;
    private final RecipientService recipients;
    private final UserRepository users;
    private final AudienceScope audience;

    public CampaignDeliverySource(CampaignService campaigns, RecipientService recipients, UserRepository users,
                                  AudienceScope audience) {
        this.campaigns = campaigns;
        this.recipients = recipients;
        this.users = users;
        this.audience = audience;
    }

    @Override
    public int actorId(String email) {
        return users.findByEmail(email).map(BelseUser::getUserId)
                .orElseThrow(() -> new NotFoundException("El usuario de la sesión ya no existe."));
    }

    @Override
    public CampaignMessage campaign(int campaignId) {
        var campaign = campaigns.findById(campaignId);
        return new CampaignMessage(campaignId, campaign.getCampaignName(), campaign.getSubject(),
                campaign.getCampaignContent(), campaign.getCampaignStructure());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Recipient> recipients(Set<Integer> tagIds, String matchMode, String contactType, String clientKind,
                                      String actorEmail, Integer salesAdvisorId) {
        ContactType type = contactType == null || contactType.isBlank() ? null : ContactType.valueOf(contactType);
        ClientKind kind = clientKind == null || clientKind.isBlank() ? null : ClientKind.valueOf(clientKind);
        String portfolio = audience.advisorEmail(salesAdvisorId, actorEmail);
        return recipients.eligibleContacts(tagIds, TagMatchMode.valueOf(matchMode), type, kind, portfolio)
                .stream().map(this::toRecipient).toList();
    }

    private Recipient toRecipient(Contact contact) {
        var advisor = contact.getSalesAdvisor();
        String companyName = contact.getCompany() == null ? "Sin empresa" : contact.getCompany().getCompanyName();
        return new Recipient(contact.getContactId(), contact.getContactName(), contact.getContactEmail(),
                companyName, advisor.getUser().getUserName(), advisor.getCommercialEmail());
    }
}
