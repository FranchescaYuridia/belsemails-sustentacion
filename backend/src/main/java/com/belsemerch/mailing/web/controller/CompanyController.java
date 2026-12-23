package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.service.CompanyService;
import com.belsemerch.mailing.service.dto.CompanyRequest;
import com.belsemerch.mailing.service.dto.CompanyResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/companies")
@RequiredArgsConstructor
public class CompanyController {
    private final CompanyService companyService;

    @PreAuthorize("hasAuthority('CLIENT_READ') or hasAuthority('CLIENT_PORTFOLIO_READ')")
    @GetMapping
    public ResponseEntity<List<CompanyResponse>> getAll() {
        return ResponseEntity.ok(companyService.getAll());
    }

    @PreAuthorize("hasAuthority('CLIENT_READ') or hasAuthority('CLIENT_PORTFOLIO_READ')")
    @GetMapping("/{id}")
    public ResponseEntity<CompanyResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(companyService.getById(id));
    }

    @PreAuthorize("hasAuthority('CLIENT_CREATE') and hasAuthority('CLIENT_READ')")
    @PostMapping
    public ResponseEntity<CompanyResponse> create(@Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(companyService.create(request));
    }

    @PreAuthorize("hasAuthority('CLIENT_UPDATE') and hasAuthority('CLIENT_READ')")
    @PutMapping("/{id}")
    public ResponseEntity<CompanyResponse> update(@PathVariable Integer id,
                                                  @Valid @RequestBody CompanyRequest request) {
        return ResponseEntity.ok(companyService.update(id, request));
    }

    @PreAuthorize("hasAuthority('CLIENT_DELETE') and hasAuthority('CLIENT_READ')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        companyService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
