package com.belsemerch.mailing.service.dto;

import java.util.List;

public record UserAccountResponse(
        Integer userId,
        String userName,
        String email,
        String roleName,
        List<String> permissions,
        boolean active
) {
}
