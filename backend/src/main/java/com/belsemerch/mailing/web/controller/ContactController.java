package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.service.ContactService;
import com.belsemerch.mailing.service.dto.ContactRequest;
import com.belsemerch.mailing.service.dto.ContactResponse;
import com.belsemerch.mailing.service.dto.EmailConsentRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/contacts")
@RequiredArgsConstructor
public class ContactController {
    private final ContactService contactService;

    // Ejemplo: GET /contacts?tagId=3&acceptsEmails=true&search=ana
    @PreAuthorize("hasAuthority('CLIENT_READ')")
    @GetMapping
    public ResponseEntity<List<ContactResponse>> getAll(
            @RequestParam(required = false) Integer companyId,
            @RequestParam(required = false) Integer tagId,
            @RequestParam(required = false) Boolean acceptsEmails,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(contactService.getAll(companyId, tagId, acceptsEmails, search));
    }

    @PreAuthorize("hasAuthority('CLIENT_READ')")
    @GetMapping("/{id}")
    public ResponseEntity<ContactResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(contactService.getById(id));
    }

    @PreAuthorize("hasAuthority('CLIENT_PORTFOLIO_READ')")
    @GetMapping("/portfolio")
    public List<ContactResponse> getPortfolio(Principal principal) {
        return contactService.getPortfolio(principal.getName());
    }

    @PreAuthorize("hasAuthority('CLIENT_CREATE')")
    @PostMapping
    public ResponseEntity<ContactResponse> create(@Valid @RequestBody ContactRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(contactService.create(request));
    }

    @PreAuthorize("hasAuthority('CLIENT_UPDATE')")
    @PutMapping("/{id}")
    public ResponseEntity<ContactResponse> update(@PathVariable Integer id,
                                                  @Valid @RequestBody ContactRequest request) {
        return ResponseEntity.ok(contactService.update(id, request));
    }

    @PreAuthorize("hasAuthority('CLIENT_DELETE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        contactService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAuthority('CLIENT_OPT_OUT')")
    @PatchMapping("/{id}/email-consent")
    public ResponseEntity<ContactResponse> emailConsent(@PathVariable Integer id,
                                                        @Valid @RequestBody EmailConsentRequest request) {
        return ResponseEntity.ok(contactService.setEmailConsent(id, request.acceptsEmails()));
    }
}
