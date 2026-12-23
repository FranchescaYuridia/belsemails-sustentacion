package com.belsemerch.mailing.delivery.web;

import com.belsemerch.mailing.delivery.application.DeliveryHistory;
import com.belsemerch.mailing.delivery.application.ScheduleDelivery;
import com.belsemerch.mailing.exception.badRequest.BadRequestException;
import com.belsemerch.mailing.exception.notFound.NotFoundException;
import com.belsemerch.mailing.persistence.enums.ClientKind;
import com.belsemerch.mailing.persistence.enums.ContactType;
import com.belsemerch.mailing.service.dto.TagMatchMode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/mailings")
public class DeliveryController {
    private static final int PAGE_SIZE = 25;
    private final ScheduleDelivery scheduleDelivery;
    private final DeliveryHistory history;
    private final boolean dispatchEnabled;

    public DeliveryController(ScheduleDelivery scheduleDelivery, DeliveryHistory history,
                              @Value("${app.delivery.enabled}") boolean dispatchEnabled) {
        this.scheduleDelivery = scheduleDelivery;
        this.history = history;
        this.dispatchEnabled = dispatchEnabled;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    @PreAuthorize("hasAuthority('MAILING_SEND') and hasAuthority('CAMPAIGN_READ') and (hasAuthority('CLIENT_READ') or hasAuthority('CLIENT_PORTFOLIO_READ'))")
    public Created schedule(@RequestBody @Valid ScheduleRequest request, Principal principal) {
        try {
            var command = new ScheduleDelivery.Request(request.requestId(), request.campaignId(), request.tagIds(),
                    request.mode().name(), request.contactType() == null ? null : request.contactType().name(),
                    request.clientKind() == null ? null : request.clientKind().name(),
                    request.contactIds(), request.scheduledAt(), request.salesAdvisorId());
            return new Created(scheduleDelivery.execute(principal.getName(), command));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException(exception.getMessage());
        }
    }

    @GetMapping
    @PreAuthorize("hasAuthority('MAILING_READ')")
    public HistoryPage history(@RequestParam(defaultValue = "0") int page) {
        var rows = history.list(PAGE_SIZE + 1, offset(page));
        return new HistoryPage(rows.stream().limit(PAGE_SIZE).toList(), rows.size() > PAGE_SIZE, dispatchEnabled);
    }

    @GetMapping("/summary")
    @PreAuthorize("hasAuthority('MAILING_READ')")
    public HomeSummary summary() {
        return new HomeSummary(history.upcoming(Instant.now()), history.recent(3));
    }

    @GetMapping("/{jobId}")
    @PreAuthorize("hasAuthority('MAILING_READ')")
    public DeliveryHistory.Summary detail(@PathVariable UUID jobId) {
        return find(jobId);
    }

    @GetMapping("/{jobId}/recipients")
    @PreAuthorize("hasAuthority('MAILING_READ')")
    public RecipientsPage recipients(@PathVariable UUID jobId, @RequestParam(defaultValue = "0") int page) {
        find(jobId);
        var rows = history.recipients(jobId, PAGE_SIZE + 1, offset(page));
        return new RecipientsPage(rows.stream().limit(PAGE_SIZE).toList(), rows.size() > PAGE_SIZE);
    }

    @PostMapping("/{jobId}/cancel")
    @PreAuthorize("hasAuthority('MAILING_SEND')")
    public Cancelled cancel(@PathVariable UUID jobId) {
        find(jobId);
        return new Cancelled(history.cancelPending(jobId));
    }

    private DeliveryHistory.Summary find(UUID jobId) {
        return history.find(jobId).orElseThrow(() -> new NotFoundException("El envío no existe."));
    }

    private long offset(int page) {
        if (page < 0) {
            throw new BadRequestException("La página debe ser mayor o igual a cero.");
        }
        return (long) page * PAGE_SIZE;
    }

    public record ScheduleRequest(@NotNull UUID requestId, @NotNull @Positive Integer campaignId,
                                  @Size(max = 100) Set<@NotNull @Positive Integer> tagIds,
                                  @NotNull TagMatchMode mode, ContactType contactType, ClientKind clientKind,
                                  @NotEmpty @Size(max = 10000) Set<@NotNull @Positive Integer> contactIds,
                                  Instant scheduledAt, @Positive Integer salesAdvisorId) {
    }

    public record Created(UUID jobId) {
    }

    public record Cancelled(int count) {
    }

    public record HistoryPage(List<DeliveryHistory.Summary> items, boolean hasMore, boolean dispatchEnabled) {
    }

    public record HomeSummary(List<DeliveryHistory.Summary> upcoming, List<DeliveryHistory.Summary> recent) {
    }

    public record RecipientsPage(List<DeliveryHistory.RecipientResult> items, boolean hasMore) {
    }
}
