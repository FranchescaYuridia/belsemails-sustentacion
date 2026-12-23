package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.badRequest.InvalidTemplateException;
import com.belsemerch.mailing.exception.conflict.ConflictException;
import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.persistence.entity.Variable;
import com.belsemerch.mailing.persistence.enums.TemplateStatus;
import com.belsemerch.mailing.persistence.repository.CampaignRepository;
import com.belsemerch.mailing.persistence.repository.TemplateRepository;
import com.belsemerch.mailing.persistence.repository.VariableRepository;
import com.belsemerch.mailing.service.dto.TemplateRequest;
import com.belsemerch.mailing.service.dto.TemplateResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TemplateServiceTest {

    @Mock
    private TemplateRepository templateRepository;
    @Mock
    private VariableRepository variableRepository;
    @Mock
    private CampaignRepository campaignRepository;

    @InjectMocks
    private TemplateService templateService;

    @Test
    void draftWithoutNameIsRejected() {
        TemplateRequest request = request(null, "", TemplateStatus.DRAFT);

        assertThrows(InvalidTemplateException.class, () -> templateService.create(request));
        verify(templateRepository, never()).save(any());
    }

    @Test
    void draftWithoutHtmlIsSavedAsEmptyText() {
        TemplateRequest request = request("Borrador", null, TemplateStatus.DRAFT);
        when(templateRepository.save(any(Template.class))).thenAnswer(call -> call.getArgument(0));

        TemplateResponse response = templateService.create(request);

        assertEquals("", response.htmlStructure());
    }

    @Test
    void unknownVariablesAreReportedByName() {
        TemplateRequest request = request("Plantilla", "Hola {{NO_EXISTE}}", TemplateStatus.DRAFT);
        when(variableRepository.findAllByVariableNameIn(Set.of("NO_EXISTE"))).thenReturn(Set.of());

        InvalidTemplateException error =
                assertThrows(InvalidTemplateException.class, () -> templateService.create(request));

        assertTrue(error.getMessage().contains("NO_EXISTE"));
    }

    @Test
    void readyTemplateNeedsAPersonalizedVariable() {
        String html = "{{CAMPAIGN_NAME}} {{CAMPAIGN_CONTENT}}";
        TemplateRequest request = request("Lista", html, TemplateStatus.READY);
        when(variableRepository.findAllByVariableNameIn(Set.of("CAMPAIGN_NAME", "CAMPAIGN_CONTENT")))
                .thenReturn(Set.of(variable("CAMPAIGN_NAME"), variable("CAMPAIGN_CONTENT")));

        assertThrows(InvalidTemplateException.class, () -> templateService.create(request));
    }

    @Test
    void templateUsedByCampaignsCannotBeDeleted() {
        when(templateRepository.findById(5)).thenReturn(Optional.of(new Template()));
        when(campaignRepository.existsByTemplate_TemplateId(5)).thenReturn(true);

        assertThrows(ConflictException.class, () -> templateService.delete(5));
        verify(templateRepository, never()).delete(any());
    }

    private TemplateRequest request(String name, String html, TemplateStatus status) {
        TemplateRequest request = new TemplateRequest();
        request.setTemplateName(name);
        request.setHtmlStructure(html);
        request.setStatus(status);
        return request;
    }

    private Variable variable(String name) {
        Variable variable = new Variable();
        variable.setVariableName(name);
        return variable;
    }
}
