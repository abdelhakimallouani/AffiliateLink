package ma.youcode.affiliatelink.affiliate.controller;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.dto.response.ParticipationResponse;
import ma.youcode.affiliatelink.affiliate.service.ParticipationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ParticipationController {

    private final ParticipationService participationService;

    @PostMapping("/campaigns/{campaignId}/participations")
    @PreAuthorize("hasRole('PUBLISHER')")
    public ResponseEntity<ParticipationResponse> joinCampaign(@PathVariable Long campaignId,
            Authentication authentication) {
        ParticipationResponse response = participationService.joinCampaign(campaignId, authentication.getName());

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/participations/me")
    @PreAuthorize("hasRole('PUBLISHER')")
    public ResponseEntity<List<ParticipationResponse>> getMyParticipations(Authentication authentication) {
        return ResponseEntity.ok(participationService.getMyParticipations(authentication.getName()));
    }

    @GetMapping("/participations/{id}")
    @PreAuthorize("hasRole('PUBLISHER')")
    public ResponseEntity<ParticipationResponse> getParticipation(@PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(participationService.getParticipation(id, authentication.getName()));
    }

    @DeleteMapping("/participations/{id}")
    @PreAuthorize("hasRole('PUBLISHER')")
    public ResponseEntity<Void> deactivateParticipation(@PathVariable Long id, Authentication authentication) {
        participationService.deactivateParticipation(id, authentication.getName());

        return ResponseEntity.noContent().build();
    }
}