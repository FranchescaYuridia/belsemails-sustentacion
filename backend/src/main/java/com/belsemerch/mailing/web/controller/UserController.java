package com.belsemerch.mailing.web.controller;

import com.belsemerch.mailing.service.UserDirectoryService;
import com.belsemerch.mailing.service.dto.RoleAccessResponse;
import com.belsemerch.mailing.service.dto.RolePermissionsRequest;
import com.belsemerch.mailing.service.dto.UserAccountResponse;
import com.belsemerch.mailing.service.dto.UserWriteRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@PreAuthorize("hasAuthority('ROLE_SISTEMAS')")
public class UserController {
    private final UserDirectoryService userDirectoryService;

    @GetMapping
    public List<UserAccountResponse> list() {
        return userDirectoryService.list();
    }

    @GetMapping("/roles")
    public List<RoleAccessResponse> roles() {
        return userDirectoryService.listRoles();
    }

    @GetMapping("/permissions")
    public List<String> permissions() {
        return userDirectoryService.listPermissions();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserAccountResponse create(@Valid @RequestBody UserWriteRequest request) {
        return userDirectoryService.create(request);
    }

    @PutMapping("/{userId}")
    public UserAccountResponse update(
            @PathVariable Integer userId,
            @Valid @RequestBody UserWriteRequest request,
            Principal principal
    ) {
        return userDirectoryService.update(userId, request, principal.getName());
    }

    @DeleteMapping("/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer userId, Principal principal) {
        userDirectoryService.delete(userId, principal.getName());
    }

    @PutMapping("/roles/{roleName}/permissions")
    public RoleAccessResponse updatePermissions(
            @PathVariable String roleName,
            @Valid @RequestBody RolePermissionsRequest request
    ) {
        return userDirectoryService.updatePermissions(roleName, request);
    }
}
