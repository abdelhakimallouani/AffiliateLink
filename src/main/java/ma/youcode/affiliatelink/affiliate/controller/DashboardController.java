package ma.youcode.affiliatelink.affiliate.controller;

import lombok.RequiredArgsConstructor;

import ma.youcode.affiliatelink.affiliate.dto.response.AdvertiserDashboardResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PublisherDailyClicksResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PublisherDailyCommissionsResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PublisherDashboardResponse;
import ma.youcode.affiliatelink.affiliate.service.DashboardService;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    // PUBLISHER DASHBOARD

    @GetMapping("/publisher")
    @PreAuthorize("hasRole('PUBLISHER')")
    public ResponseEntity<PublisherDashboardResponse> getPublisherDashboard(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long publisherId = getProfileId(jwt);

        Pageable pageable = createPageable(page, size);

        PublisherDashboardResponse response = dashboardService.getPublisherDashboard(publisherId, pageable);

        return ResponseEntity.ok(response);
    }

    // ADVERTISER DASHBOARD

    @GetMapping("/advertiser")
    @PreAuthorize("hasRole('ADVERTISER')")
    public ResponseEntity<AdvertiserDashboardResponse> getAdvertiserDashboard(
            @AuthenticationPrincipal Jwt jwt,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Long advertiserId = getProfileId(jwt);

        Pageable pageable = createPageable(page, size);

        AdvertiserDashboardResponse response = dashboardService.getAdvertiserDashboard(advertiserId, pageable);

        return ResponseEntity.ok(response);
    }

    // PRIVATE HELPERS

    private Long getProfileId(Jwt jwt) {

        Object profileId = jwt.getClaim("profileId");

        if (!(profileId instanceof Number number)) {
            throw new IllegalStateException("profileId claim is missing or invalid from JWT");
        }

        return number.longValue();
    }

    private Pageable createPageable(int page, int size) {

        if (page < 0) {
            throw new IllegalArgumentException("Page must be greater than or equal to zero");
        }

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Page size must be between 1 and 100");
        }

        return PageRequest.of(page, size);
    }

    @GetMapping("/publisher/campaigns/{campaignId}/clicks/daily")
    @PreAuthorize("hasRole('PUBLISHER')")
    public ResponseEntity<PublisherDailyClicksResponse> getPublisherDailyClicks(@AuthenticationPrincipal Jwt jwt,
            @PathVariable Long campaignId, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long publisherId = getProfileId(jwt);
        Pageable pageable = createPageable(page, size);

        return ResponseEntity.ok(dashboardService.getPublisherDailyClicks(publisherId, campaignId, pageable));
    }

    @GetMapping("/publisher/campaigns/{campaignId}/commissions/daily")
    @PreAuthorize("hasRole('PUBLISHER')")
    public ResponseEntity<PublisherDailyCommissionsResponse> getPublisherDailyCommissions(
            @AuthenticationPrincipal Jwt jwt, @PathVariable Long campaignId, @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        Long publisherId = getProfileId(jwt);
        Pageable pageable = createPageable(page, size);

        return ResponseEntity.ok(dashboardService.getPublisherDailyCommissions(publisherId, campaignId, pageable));
    }
}