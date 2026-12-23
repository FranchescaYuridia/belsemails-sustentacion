package com.belsemerch.mailing.web.controller;
import com.belsemerch.mailing.service.CampaignService;
import com.belsemerch.mailing.service.dto.CampaignRequest;
import com.belsemerch.mailing.service.dto.CampaignResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController
@RequestMapping("/campaigns")
@RequiredArgsConstructor
public class CampaignController {
    private final CampaignService campaignService;

    @PreAuthorize("hasAuthority('CAMPAIGN_READ')")
    @GetMapping
    public ResponseEntity<List<CampaignResponse>> getAll() {
        return ResponseEntity.ok(campaignService.getAll());
    }

    @PreAuthorize("hasAuthority('CAMPAIGN_READ')")
    @GetMapping("/{id}")
    public ResponseEntity<CampaignResponse> getById(@PathVariable Integer id) {
        return ResponseEntity.ok(campaignService.getById(id));
    }

    @PreAuthorize("hasAuthority('CAMPAIGN_CREATE')")
    @PostMapping
    public ResponseEntity<CampaignResponse> create(@RequestBody CampaignRequest request) {
        CampaignResponse createdCampaign =
                campaignService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdCampaign);
    }

    @PreAuthorize("hasAuthority('CAMPAIGN_UPDATE')")
    @PutMapping("/{id}")
    public ResponseEntity<CampaignResponse> update(@PathVariable Integer id, @RequestBody CampaignRequest request){
        CampaignResponse updatedCampaign = this.campaignService.update(id,request);
        return ResponseEntity.ok(updatedCampaign);
    }

    @PreAuthorize("hasAuthority('CAMPAIGN_DELETE')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        campaignService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
