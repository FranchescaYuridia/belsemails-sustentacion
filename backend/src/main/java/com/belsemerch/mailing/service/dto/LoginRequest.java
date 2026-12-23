package com.belsemerch.mailing.service.dto;

public record LoginRequest(
        String email,
        String password
) {
}
