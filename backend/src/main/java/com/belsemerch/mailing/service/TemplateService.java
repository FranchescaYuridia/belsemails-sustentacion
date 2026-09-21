package com.belsemerch.mailing.service;

import com.belsemerch.mailing.exception.badRequest.InvalidTemplateException;
import com.belsemerch.mailing.exception.notFound.TemplateNotFoundException;
import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.persistence.entity.Variable;
import com.belsemerch.mailing.persistence.enums.TemplateStatus;
import com.belsemerch.mailing.persistence.repository.TemplateRepository;
import com.belsemerch.mailing.persistence.repository.VariableRepository;
import com.belsemerch.mailing.service.dto.TemplateRequest;
import com.belsemerch.mailing.service.dto.TemplateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TemplateService {
    private final TemplateRepository templateRepository;
    private final VariableRepository variableRepository;
    private static final String VARIABLE_FORMAT = "\\{\\{([A-Z_]+)\\}\\}";


    public List<TemplateResponse> getAll() {
        return this.templateRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Template findById(Integer id) {
        return templateRepository.findById(id)
                .orElseThrow(() -> new TemplateNotFoundException("Template doesn't exist, id: " + id));
    }

    public TemplateResponse getById(Integer id) {
        Template template = findById(id);
        return toResponse(template);
    }

    public TemplateResponse create(TemplateRequest request) {
        Set<Variable> variables = findVariablesUsedInHtml(request.getHtmlStructure());
        validateRequiredData(request,variables);

        Template template = new Template();
        template.setTemplateName(request.getTemplateName());
        template.setDescription(request.getDescription());
        template.setHtmlStructure(request.getHtmlStructure());
        template.setStatus(request.getStatus());
        template.setVariables(variables);
        Template savedTemplate = templateRepository.save(template);
        return toResponse(savedTemplate);
    }

    public TemplateResponse update(Integer id, TemplateRequest request) {
        Template existingTemplate = findById(id);
        Set<Variable> variables = findVariablesUsedInHtml(request.getHtmlStructure());

        validateRequiredData(request,variables);

        existingTemplate.setTemplateName(request.getTemplateName());
        existingTemplate.setDescription(request.getDescription());
        existingTemplate.setHtmlStructure(request.getHtmlStructure());
        existingTemplate.setStatus(request.getStatus());
        existingTemplate.setVariables(variables);
        Template updatedTemplate = templateRepository.save(existingTemplate);

        return toResponse(updatedTemplate);
    }

    public void delete(Integer id) {
        Template template = findById(id);
        templateRepository.delete(template);
    }


    private void validateRequiredData(TemplateRequest request, Set<Variable> variables) {

        if (request.getStatus() == null) {
            throw new InvalidTemplateException("Template status is required");
        }

        if (request.getStatus() == TemplateStatus.READY) {

            if (request.getTemplateName() == null
                    || request.getTemplateName().isBlank()) {
                throw new InvalidTemplateException(
                        "Ready template must have a name"
                );
            }

            if (request.getHtmlStructure() == null
                    || request.getHtmlStructure().isBlank()) {
                throw new InvalidTemplateException(
                        "Ready template must have HTML content"
                );
            }

            if (variables.isEmpty()) {
                throw new InvalidTemplateException(
                        "Ready template must contain at least one variable"
                );
            }
        }
    }

    private Set<Variable> findVariablesUsedInHtml(String htmlStructure) {

        Set<String> variableNames = new HashSet<>();

        if (htmlStructure == null || htmlStructure.isBlank()) {
            return new HashSet<>();
        }

        Pattern pattern = Pattern.compile(VARIABLE_FORMAT);
        Matcher matcher = pattern.matcher(htmlStructure);

        while (matcher.find()) {
            //group(1) quita conceptualmente las llaves y obtiene el nombre capturado
            variableNames.add(matcher.group(1));
        }

        Set<Variable> foundVariables = this.variableRepository.findAllByVariableNameIn(variableNames);

        if (foundVariables.size() != variableNames.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The HTML contains variables that do not exist");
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
