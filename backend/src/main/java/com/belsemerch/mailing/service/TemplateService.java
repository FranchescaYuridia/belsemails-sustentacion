package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.badRequest.InvalidTemplateException;
import com.belsemerch.mailing.exception.conflict.ConflictException;
import com.belsemerch.mailing.exception.notFound.TemplateNotFoundException;
import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.persistence.entity.Variable;
import com.belsemerch.mailing.persistence.enums.TemplateStatus;
import com.belsemerch.mailing.persistence.repository.CampaignRepository;
import com.belsemerch.mailing.persistence.repository.TemplateRepository;
import com.belsemerch.mailing.persistence.repository.VariableRepository;
import com.belsemerch.mailing.service.dto.TemplateRequest;
import com.belsemerch.mailing.service.dto.TemplateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TemplateService {
    private final TemplateRepository templateRepository;
    private final VariableRepository variableRepository;
    private final CampaignRepository campaignRepository;
    private static final Pattern VARIABLE_PATTERN = Pattern.compile("\\{\\{([A-Z_]+)\\}\\}");
    private static final Set<String> CAMPAIGN_VARIABLES = Set.of(
            "CAMPAIGN_NAME",
            "CAMPAIGN_CONTENT"
    );
    private static final int MAX_NAME_LENGTH = 255;


    @Transactional(readOnly = true)
    public List<TemplateResponse> getAll() {
        return this.templateRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Template findById(Integer id) {
        return templateRepository.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException("Template doesn't exist, id: " + id));
    }

    @Transactional(readOnly = true)
    public TemplateResponse getById(Integer id) {
        Template template = findById(id);
        return toResponse(template);
    }

    @Transactional
    public TemplateResponse create(TemplateRequest request) {
        Set<Variable> variables = findVariablesUsedInHtml(request.getHtmlStructure());
        validateRequiredData(request,variables);

        Template template = new Template();
        applyRequest(template, request, variables);
        Template savedTemplate = templateRepository.save(template);
        return toResponse(savedTemplate);
    }

    @Transactional
    public TemplateResponse update(Integer id, TemplateRequest request) {
        Template existingTemplate = findById(id);
        Set<Variable> variables = findVariablesUsedInHtml(request.getHtmlStructure());

        validateRequiredData(request,variables);

        applyRequest(existingTemplate, request, variables);
        Template updatedTemplate = templateRepository.save(existingTemplate);

        return toResponse(updatedTemplate);
    }

    @Transactional
    public void delete(Integer id) {
        Template template = findById(id);

        // Las campañas guardan una referencia a su plantilla: si se borra, la base lo rechaza.
        if (campaignRepository.existsByTemplate_TemplateId(id)) {
            throw new ConflictException(
                    "The template is used by one or more campaigns and cannot be deleted"
            );
        }

        templateRepository.delete(template);
    }

    private void applyRequest(Template template, TemplateRequest request, Set<Variable> variables) {
        template.setTemplateName(request.getTemplateName().trim());
        template.setDescription(request.getDescription());
        // La columna html_structure no acepta NULL: un borrador sin contenido se guarda vacio.
        template.setHtmlStructure(
                request.getHtmlStructure() == null ? "" : request.getHtmlStructure()
        );
        template.setStatus(request.getStatus());
        template.setVariables(variables);
    }

    private void validateRequiredData(TemplateRequest request, Set<Variable> variables) {

        Set<String> variableNames = variables.stream()
                .map(Variable::getVariableName)
                .collect(Collectors.toSet());

        // El nombre se exige siempre (tambien en borradores): la columna no acepta NULL.
        if (request.getTemplateName() == null
                || request.getTemplateName().isBlank()) {
            throw new InvalidTemplateException("Template name is required");
        }

        if (request.getTemplateName().trim().length() > MAX_NAME_LENGTH) {
            throw new InvalidTemplateException(
                    "Template name cannot exceed " + MAX_NAME_LENGTH + " characters"
            );
        }

        if (request.getStatus() == null) {
            throw new InvalidTemplateException("Template status is required");
        }

        if (request.getStatus() == TemplateStatus.READY) {

            if (request.getHtmlStructure() == null
                    || request.getHtmlStructure().isBlank()) {
                throw new InvalidTemplateException(
                        "Ready template must have HTML content"
                );
            }

            if (!variableNames.containsAll(CAMPAIGN_VARIABLES)) {
                throw new InvalidTemplateException(
                        "Ready template must contain the campaign title and content"
                );
            }

            boolean hasPersonalVariable = variables.stream()
                    .map(Variable::getVariableName)
                    .anyMatch(variableName ->
                            !CAMPAIGN_VARIABLES.contains(variableName)
                    );

            if (!hasPersonalVariable) {
                throw new InvalidTemplateException(
                        "Ready template must contain at least one personalized data field"
                );
            }
        }
    }

    private Set<Variable> findVariablesUsedInHtml(String htmlStructure) {

        Set<String> variableNames = new HashSet<>();

        if (htmlStructure == null || htmlStructure.isBlank()) {
            return new HashSet<>();
        }

        Matcher matcher = VARIABLE_PATTERN.matcher(htmlStructure);

        while (matcher.find()) {
            //group(1) quita conceptualmente las llaves y obtiene el nombre capturado
            variableNames.add(matcher.group(1));
        }

        Set<Variable> foundVariables = this.variableRepository.findAllByVariableNameIn(variableNames);

        if (foundVariables.size() != variableNames.size()) {
            // Se calcula cuales faltan para decirle a la usuaria exactamente que corregir.
            Set<String> unknown = new TreeSet<>(variableNames);
            foundVariables.forEach(variable -> unknown.remove(variable.getVariableName()));

            throw new InvalidTemplateException(
                    "The HTML contains variables that do not exist: " + String.join(", ", unknown)
            );
        }

        return foundVariables;
    }

    //Metodo para convertir la entidad a un dto
    private TemplateResponse toResponse(Template template) {
        Set<String> variableNames = template.getVariables()
                .stream()
                .map(Variable::getVariableName)
                .collect(Collectors.toSet());

        return new TemplateResponse(
                template.getTemplateId(),
                template.getTemplateName(),
                template.getDescription(),
                template.getHtmlStructure(),
                template.getStatus(),
                variableNames
        );
    }
}
