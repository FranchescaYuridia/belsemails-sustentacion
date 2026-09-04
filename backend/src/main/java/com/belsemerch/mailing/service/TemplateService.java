package com.belsemerch.mailing.service;

import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.persistence.entity.Variable;
import com.belsemerch.mailing.persistence.enums.TemplateStatus;
import com.belsemerch.mailing.persistence.repository.TemplateRepository;
import com.belsemerch.mailing.persistence.repository.VariableRepository;
import com.belsemerch.mailing.web.dto.TemplateRequest;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Set;

@Service
public class TemplateService {
    private final TemplateRepository templateRepository;
    private final VariableRepository variableRepository;

    public TemplateService(TemplateRepository templateRepository,VariableRepository variableRepository) {
        this.templateRepository = templateRepository;
        this.variableRepository = variableRepository;
    }

    public List<Template> getAll(){
        return this.templateRepository.findAll();
    }

    public Template getById(Integer id){
        return templateRepository.findById(id).orElseThrow();
    }

    public Template create(TemplateRequest request){

        Set<Variable> variables = this.variableRepository.findAllByVariableNameIn(request.getVariables());

        if(variables.size() != request.getVariables().size()){
            throw new IllegalArgumentException("One or more variables do not exist");
        }

        if(request.getStatus() == TemplateStatus.READY && request.getVariables().isEmpty() ){
            throw  new IllegalArgumentException("Template must contain at least one variable");
        }

        Template template = new Template();
        template.setTemplateName(request.getTemplateName());
        template.setDescription(request.getDescription());
        template.setHtmlStructure(request.getHtmlStructure());
        template.setStatus(request.getStatus());
        template.setVariables(variables);
        return  templateRepository.save(template);
    }

    public Template update(Integer id,TemplateRequest request){
        Template existingTemplate = getById(id);
        Set<Variable> variables = this.variableRepository.findAllByVariableNameIn(request.getVariables());

        if(variables.size() != request.getVariables().size()){
            throw new IllegalArgumentException("Variables size not match");
        }
        if(request.getStatus() == TemplateStatus.READY && request.getVariables().isEmpty() ){
            throw  new IllegalArgumentException("Template must contain at least one variable");
        }

        existingTemplate.setTemplateName(request.getTemplateName());
        existingTemplate.setDescription(request.getDescription());
        existingTemplate.setHtmlStructure(request.getHtmlStructure());
        existingTemplate.setStatus(request.getStatus());
        existingTemplate.setVariables(variables);
        return templateRepository.save(existingTemplate);
    }

    public void delete(Integer id){
        templateRepository.deleteById(id);
    }
}
