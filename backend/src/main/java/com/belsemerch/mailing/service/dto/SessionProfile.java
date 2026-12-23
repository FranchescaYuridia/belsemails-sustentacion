package com.belsemerch.mailing.service.dto;

import java.util.List;

public record SessionProfile(
        String name,
        String email,
        String role,
        List<String> permissions
) {
}
