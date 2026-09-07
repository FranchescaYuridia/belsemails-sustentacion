package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.persistence.entity.Template;
import com.belsemerch.mailing.service.TemplateService;
import com.belsemerch.mailing.service.dto.TemplateRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/templates")
@RequiredArgsConstructor
public class TemplateController {
    private final TemplateService templateService;

    @GetMapping
    public ResponseEntity<List<Template>> getAll(){
        List<Template> templates = this.templateService.getAll();
        return ResponseEntity.ok(templates);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Template> getById(@PathVariable Integer id){
        Template template = this.templateService.getById(id);
        return ResponseEntity.ok(template);
    }

    @PostMapping
    public ResponseEntity<Template> create(@RequestBody TemplateRequest request){
        Template createdTemplate = this.templateService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTemplate);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Template> update(@PathVariable Integer id, @RequestBody TemplateRequest request){
        Template updatedTemplate = this.templateService.update(id, request);
        return ResponseEntity.ok(updatedTemplate);
}

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete (@PathVariable Integer id){
        this.templateService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
