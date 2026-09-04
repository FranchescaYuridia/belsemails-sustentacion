package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.service.TemplateService;
import com.belsemerch.mailing.web.dto.TemplateRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/templates")
public class TemplateController {
    private final TemplateService templateService;

    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @GetMapping("")
    public List<Template> getAll(){
        return templateService.getAll();
    }

    @GetMapping("/{id}")
    public Template getById(@PathVariable Integer id){
        return templateService.getById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Template create(@RequestBody TemplateRequest request){
        return templateService.create(request);
    }

    @PutMapping("/{id}")
    public Template update(@PathVariable Integer id, @RequestBody TemplateRequest request){
        return templateService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id){
        templateService.delete(id);
    }
}
