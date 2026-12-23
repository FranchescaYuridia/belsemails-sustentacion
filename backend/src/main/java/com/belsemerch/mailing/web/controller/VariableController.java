package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.service.VariableService;
import com.belsemerch.mailing.service.dto.VariableResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/variables")
@RequiredArgsConstructor
public class VariableController {
    private final VariableService variableService;

    @PreAuthorize("hasAuthority('TEMPLATE_READ')")
    @GetMapping
    public ResponseEntity<List<VariableResponse>> getAll() {
        return ResponseEntity.ok(variableService.getAll());
    }
}
