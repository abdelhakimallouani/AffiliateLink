package ma.youcode.affiliatelink.affiliate.controller;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.dto.response.BudgetResponse;
import ma.youcode.affiliatelink.affiliate.service.BudgetService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/campaigns")
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @GetMapping("/{campaignId}/budget")
    @PreAuthorize("hasRole('ADVERTISER')")
    public ResponseEntity<BudgetResponse> getRemainingBudget(
            @PathVariable Long campaignId,
            @AuthenticationPrincipal Jwt jwt) {

        Number profileId = jwt.getClaim("profileId");

        if (profileId == null) {
            throw new IllegalStateException(
                    "profileId claim is missing from JWT");
        }

        BigDecimal remaining = budgetService.getRemainingBudget(campaignId, profileId.longValue());

        return ResponseEntity.ok(new BudgetResponse(campaignId, remaining));
    }
}
