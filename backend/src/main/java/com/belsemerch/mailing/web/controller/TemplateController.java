package com.belsemerch.mailing.web.controller;
import com.belsemerch.mailing.service.TemplateService;
import com.belsemerch.mailing.service.dto.TemplateRequest;
import com.belsemerch.mailing.service.dto.TemplateResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/templates")
@RequiredArgsConstructor
public class TemplateController {
    private final TemplateService templateService;

    @PreAuthorize("hasAuthority('TEMPLATE_READ')")
    @GetMapping
    public ResponseEntity<List<TemplateResponse>> getAll(){
        List<TemplateResponse> templates = this.templateService.getAll();
        return ResponseEntity.ok(templates);
    }

    @PreAuthorize("hasAuthority('TEMPLATE_READ')")
    @GetMapping("/{id}")
    public ResponseEntity<TemplateResponse> getById(@PathVariable Integer id){
        TemplateResponse template = this.templateService.getById(id);
        return ResponseEntity.ok(template);
    }

    @PreAuthorize("hasAuthority('TEMPLATE_CREATE')")
    @PostMapping
    public ResponseEntity<TemplateResponse> create(@RequestBody TemplateRequest request){
        TemplateResponse createdTemplate = this.templateService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdTemplate);
    }

    @PreAuthorize("hasAuthority('TEMPLATE_UPDATE')")
    @PutMapping("/{id}")
    public ResponseEntity<TemplateResponse> update(@PathVariable Integer id, @RequestBody TemplateRequest request){
        TemplateResponse updatedTemplate = this.templateService.update(id, request);
        return ResponseEntity.ok(updatedTemplate);
}

    @PreAuthorize("hasAuthority('TEMPLATE_DELETE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete (@PathVariable Integer id){
        this.templateService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
