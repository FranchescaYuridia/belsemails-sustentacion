package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.service.SalesAdvisorService;
import com.belsemerch.mailing.service.dto.SalesAdvisorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/sales-advisors")
@RequiredArgsConstructor
public class SalesAdvisorController {
    private final SalesAdvisorService salesAdvisorService;

    @PreAuthorize("hasAuthority('CLIENT_READ') or hasAuthority('CLIENT_PORTFOLIO_READ')")
    @GetMapping
    public ResponseEntity<List<SalesAdvisorResponse>> getAll() {
        return ResponseEntity.ok(salesAdvisorService.getAll());
    }
}
