package ma.youcode.affiliatelink.affiliate.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.affiliate.dto.request.PostbackRequest;
import ma.youcode.affiliatelink.affiliate.dto.response.PostbackResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PostbackResult;
import ma.youcode.affiliatelink.affiliate.dto.response.RateLimitDecision;
import ma.youcode.affiliatelink.common.exception.PostbackRateLimitException;
import ma.youcode.affiliatelink.affiliate.service.ConversionService;
import ma.youcode.affiliatelink.affiliate.service.PostbackRateLimiter;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@Slf4j 
@RestController
@RequestMapping("/api/postbacks")
@RequiredArgsConstructor
public class PostbackController {

    private final ConversionService conversionService;
    private final PostbackRateLimiter postbackRateLimiter;

    @PostMapping
    public ResponseEntity<PostbackResponse> declarePostback(@Valid @RequestBody PostbackRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Number profileIdClaim = jwt.getClaim("profileId");

        RateLimitDecision decision = postbackRateLimiter.checkLimit(profileIdClaim);

        if (!decision.allowed()) {
            log.warn("event=POSTBACK_REJECTED reason=RATE_LIMIT_EXCEEDED");

            throw new PostbackRateLimitException(decision.retryAfterSeconds());
        }

        System.out.println("JWT claims: " + jwt.getClaims().keySet());
        System.out.println("JWT subject: " + jwt.getSubject());

        if (profileIdClaim == null) {
            throw new IllegalStateException("profileId claim is missing from JWT");
        }

        Long advertiserId = profileIdClaim.longValue();

        PostbackResult result = conversionService.declareConversion(advertiserId, request);

        HttpStatus status = result.duplicate() ? HttpStatus.OK : HttpStatus.CREATED;

        return ResponseEntity.status(status).body(result.response());
    }
}
