package com.belsemerch.mailing.service.dto;

import jakarta.validation.constraints.NotNull;

public record EmailConsentRequest(@NotNull Boolean acceptsEmails) {
}
