package com.belsemerch.mailing.service;

import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.persistence.repository.TemplateRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class TemplateService {
    private final TemplateRepository templateRepository;

    public TemplateService(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    public List<Template> getAll(){
        return this.templateRepository.findAll();
    }

    public Template getById(Integer id){
        return templateRepository.findById(id).orElseThrow();
    }

    public Template create(Template template){
        return templateRepository.save(template);
    }

    public Template update(Integer id,Template newTemplate){
        Template existingTemplate = getById(id);
        existingTemplate.setTemplateName(newTemplate.getTemplateName());
        existingTemplate.setHtmlStructure(newTemplate.getHtmlStructure());
        existingTemplate.setDescription(newTemplate.getDescription());
        return templateRepository.save(existingTemplate);
    }

    public void delete(Integer id){
        templateRepository.deleteById(id);
    }
}
