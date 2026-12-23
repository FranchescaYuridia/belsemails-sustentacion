package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.service.TagService;
import com.belsemerch.mailing.service.dto.TagRequest;
import com.belsemerch.mailing.service.dto.TagResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;

    @PreAuthorize("hasAuthority('CLIENT_READ') or hasAuthority('CLIENT_PORTFOLIO_READ')")
    @GetMapping
    public ResponseEntity<List<TagResponse>> getAll() {
        return ResponseEntity.ok(tagService.getAll());
    }

    @PreAuthorize("hasAuthority('CLIENT_READ')")
    @PostMapping
    public ResponseEntity<TagResponse> create(@Valid @RequestBody TagRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(tagService.create(request));
    }

    @PreAuthorize("hasAuthority('CLIENT_READ')")
    @PutMapping("/{id}")
    public ResponseEntity<TagResponse> update(@PathVariable Integer id,
                                              @Valid @RequestBody TagRequest request) {
        return ResponseEntity.ok(tagService.update(id, request));
    }

    @PreAuthorize("hasAuthority('CLIENT_READ')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        tagService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
