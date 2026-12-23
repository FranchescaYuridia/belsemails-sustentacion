package com.belsemerch.mailing.service.dto;

import java.util.List;

public record RoleAccessResponse(
        String roleName,
        List<String> permissions
) {
}
