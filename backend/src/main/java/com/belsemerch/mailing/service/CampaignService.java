package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.badRequest.InvalidCampaignException;
import com.belsemerch.mailing.exception.notFound.CampaignNotFoundException;
import com.belsemerch.mailing.persistence.entity.Campaign;
import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.persistence.enums.TemplateStatus;
import com.belsemerch.mailing.persistence.repository.CampaignRepository;
import com.belsemerch.mailing.service.dto.CampaignRequest;
import com.belsemerch.mailing.service.dto.CampaignResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CampaignService {
    private final CampaignRepository campaignRepository;
    private final TemplateService templateService;

    @Transactional(readOnly = true)
    public List<CampaignResponse> getAll() {
        return campaignRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Campaign findById(Integer id) {
        return campaignRepository.findById(id)
                .orElseThrow(() -> new CampaignNotFoundException(
                        "Campaign doesn't exist, id: " + id
                ));
    }

    @Transactional(readOnly = true)
    public CampaignResponse getById(Integer id) {
        return toResponse(findById(id));
    }

    @Transactional
    public CampaignResponse create(CampaignRequest request) {
        validateRequiredData(request);

        Template template = templateService.findById(request.getTemplateId());
        validateTemplate(template);

        Campaign campaign = new Campaign();
        campaign.setCampaignName(request.getCampaignName());
        campaign.setCampaignCategory(request.getCampaignCategory());
        campaign.setSubject(request.getSubject());
        campaign.setCampaignContent(request.getCampaignContent());
        //Aqui es donde se guarda la copia de la plantilla
        campaign.setCampaignStructure(template.getHtmlStructure());
        campaign.setTemplate(template);

        Campaign savedCampaign = campaignRepository.save(campaign);

        return toResponse(savedCampaign);
    }

    @Transactional
    public CampaignResponse update(Integer id, CampaignRequest request) {
        validateRequiredData(request);

        Campaign campaign = findById(id);
        Template template = templateService.findById(request.getTemplateId());
        validateTemplate(template);

        // Solo copia otra estructura si eligieron otra plantilla
        if (campaign.getTemplate().getTemplateId() != template.getTemplateId()) {
            campaign.setCampaignStructure(template.getHtmlStructure());
        }

        campaign.setCampaignName(request.getCampaignName());
        if (request.getCampaignCategory() != null) {
            campaign.setCampaignCategory(request.getCampaignCategory());
        }
        campaign.setSubject(request.getSubject());
        campaign.setCampaignContent(request.getCampaignContent());
        campaign.setTemplate(template);

        Campaign updatedCampaign = campaignRepository.save(campaign);

        return toResponse(updatedCampaign);
    }

    @Transactional
    public void delete(Integer id) {
        Campaign campaign = findById(id);
        campaignRepository.delete(campaign);
    }

    private CampaignResponse toResponse(Campaign campaign) {
        Template template = campaign.getTemplate();

        return new CampaignResponse(
                campaign.getCampaignId(),
                campaign.getCampaignName(),
                campaign.getCampaignCategory(),
                campaign.getSubject(),
                campaign.getCampaignContent(),
                campaign.getCampaignStructure(),
                template.getTemplateId(),
                template.getTemplateName()
        );
    }

    private void validateTemplate(Template template) {
        if (template.getStatus() != TemplateStatus.READY) {
            throw new InvalidCampaignException(
                    "Only ready templates can be used"
            );
        }
    }

    private void validateRequiredData(CampaignRequest request) {
        if (request.getCampaignName() == null
                || request.getCampaignName().isBlank()) {
            throw new InvalidCampaignException(
                    "Campaign name is required"
            );
        }

        if (request.getSubject() == null
                || request.getSubject().isBlank()) {
            throw new InvalidCampaignException(
                    "Campaign subject is required"
            );
        }

        if (request.getCampaignContent() == null
                || request.getCampaignContent().isBlank()) {
            throw new InvalidCampaignException(
                    "Campaign content is required"
            );
        }

        if (request.getTemplateId() == null) {
            throw new InvalidCampaignException(
                    "You must select a template"
            );
        }
    }
}
