package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.persistence.enums.ContactType;
import com.belsemerch.mailing.security.AudienceScope;
import com.belsemerch.mailing.security.CurrentAccess;
import com.belsemerch.mailing.service.RecipientService;
import com.belsemerch.mailing.service.dto.RecipientSelectionResponse;
import com.belsemerch.mailing.service.dto.TagMatchMode;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;

@RestController
@RequestMapping("/recipients")
@RequiredArgsConstructor
public class RecipientController {
    private final RecipientService recipientService;
    private final AudienceScope audience;

    // Ejemplo: GET /recipients/preview?tagIds=1&mode=ANY&clientKind=COMPANY
    @PreAuthorize("hasAuthority('CLIENT_READ') or hasAuthority('CLIENT_PORTFOLIO_READ')")
    @GetMapping("/preview")
    public ResponseEntity<RecipientSelectionResponse> preview(
            @RequestParam(required = false) Set<Integer> tagIds,
            @RequestParam(defaultValue = "ANY") TagMatchMode mode,
            @RequestParam(required = false) ContactType contactType,
            @RequestParam(required = false) ClientKind clientKind,
            @RequestParam(required = false) Integer salesAdvisorId
    ) {
        String portfolio = audience.advisorEmail(salesAdvisorId, CurrentAccess.email());
        return ResponseEntity.ok(recipientService.preview(tagIds, mode, contactType, clientKind, portfolio));
    }
}
