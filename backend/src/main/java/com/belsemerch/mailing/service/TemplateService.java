package com.belsemerch.mailing.service;

import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.persistence.entity.Variable;
import com.belsemerch.mailing.persistence.enums.TemplateStatus;
import com.belsemerch.mailing.persistence.repository.TemplateRepository;
import com.belsemerch.mailing.persistence.repository.VariableRepository;
import com.belsemerch.mailing.web.dto.TemplateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class TemplateService {
    private final TemplateRepository templateRepository;
    private final VariableRepository variableRepository;
    private static final String VARIABLE_FORMAT = "\\{\\{([A-Z_]+)\\}\\}";

    public TemplateService(TemplateRepository templateRepository, VariableRepository variableRepository) {
        this.templateRepository = templateRepository;
        this.variableRepository = variableRepository;
    }


    public List<Template> getAll() {
        return this.templateRepository.findAll();
    }

    public Template getById(Integer id) {
        return templateRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Template not found"));
    }

    public Template create(TemplateRequest request) {

        //Antes de crear una plantilla se valida que tenga todos los datos necesarios
        validateRequiredData(request);
        //Aqui buscamos las variables usadas en la estructura HTML
        Set<Variable> variables = findVariablesUsedInHtml(request.getHtmlStructure());

        if (request.getStatus() == TemplateStatus.READY && variables.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ready template must contain at least one variable");
        }

        Template template = new Template();
        template.setTemplateName(request.getTemplateName());
        template.setDescription(request.getDescription());
        template.setHtmlStructure(request.getHtmlStructure());
        template.setStatus(request.getStatus());
        template.setVariables(variables);
        return templateRepository.save(template);
    }

    public Template update(Integer id, TemplateRequest request) {
        Template existingTemplate = getById(id);
        Set<Variable> variables = findVariablesUsedInHtml(request.getHtmlStructure());

        if (request.getStatus() == TemplateStatus.READY && variables.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Template must contain at least one variable");
        }

        existingTemplate.setTemplateName(request.getTemplateName());
        existingTemplate.setDescription(request.getDescription());
        existingTemplate.setHtmlStructure(request.getHtmlStructure());
        existingTemplate.setStatus(request.getStatus());
        existingTemplate.setVariables(variables);
        return templateRepository.save(existingTemplate);
    }

    public void delete(Integer id) {
        templateRepository.deleteById(id);
    }

    private void validateRequiredData(TemplateRequest request) {

        if (request.getStatus() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Template status is required");
        }

        if (request.getStatus() == TemplateStatus.READY && (request.getTemplateName() == null || request.getTemplateName().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ready template must have a name");
        }

        if (request.getStatus() == TemplateStatus.READY && (request.getHtmlStructure() == null || request.getHtmlStructure().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ready template must have HTML content");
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


}
