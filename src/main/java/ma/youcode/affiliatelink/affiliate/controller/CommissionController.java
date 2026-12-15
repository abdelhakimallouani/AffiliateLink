package ma.youcode.affiliatelink.affiliate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.dto.request.RejectCommissionRequest;
import ma.youcode.affiliatelink.affiliate.dto.response.CommissionResponse;
import ma.youcode.affiliatelink.affiliate.service.CommissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/commissions")
@RequiredArgsConstructor
public class CommissionController {

    private final CommissionService commissionService;

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADVERTISER')")
    public ResponseEntity<CommissionResponse> getCommissionById(@PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        Long advertiserId = getAdvertiserId(jwt);

        CommissionResponse response = commissionService.getCommissionById(id, advertiserId);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{id}/validate")
    @PreAuthorize("hasRole('ADVERTISER')")
    public ResponseEntity<Void> validate(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {

        Long advertiserId = getAdvertiserId(jwt);

        commissionService.validateCommission(id, advertiserId);

        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADVERTISER')")
    public ResponseEntity<Void> reject(@PathVariable Long id, @Valid @RequestBody RejectCommissionRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Long advertiserId = getAdvertiserId(jwt);

        commissionService.rejectCommission(id, advertiserId, request.reason());

        return ResponseEntity.noContent().build();
    }

    private Long getAdvertiserId(Jwt jwt) {

        Number profileId = jwt.getClaim("profileId");

        if (profileId == null) {
            throw new IllegalStateException("profileId claim is missing from JWT");
        }

        return profileId.longValue();
    }
}
