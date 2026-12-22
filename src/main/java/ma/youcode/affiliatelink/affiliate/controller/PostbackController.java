package ma.youcode.affiliatelink.affiliate.controller;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.affiliate.dto.request.PostbackRequest;
import ma.youcode.affiliatelink.affiliate.dto.response.PostbackResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PostbackResult;
import ma.youcode.affiliatelink.affiliate.dto.response.RateLimitDecision;
import ma.youcode.affiliatelink.common.enums.PostbackRejectionReason;
import ma.youcode.affiliatelink.affiliate.service.ConversionService;
import ma.youcode.affiliatelink.affiliate.service.PostbackRateLimiter;
import ma.youcode.affiliatelink.common.exception.PostbackRateLimitException;
import ma.youcode.affiliatelink.common.exception.PostbackRejectedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;

@Slf4j
@RestController
@RequestMapping("/api/postbacks")
@RequiredArgsConstructor
public class PostbackController {

    private final ConversionService conversionService;
    private final PostbackRateLimiter postbackRateLimiter;
    private final MeterRegistry meterRegistry;
    private final ObservationRegistry observationRegistry;

    @PostMapping
    public ResponseEntity<PostbackResponse> declarePostback(
            @Valid @RequestBody PostbackRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        Timer.Sample sample = Timer.start(meterRegistry);

        String resultat = "refuse";
        String raison = PostbackRejectionReason.AUCUNE.name();

        Observation observation = Observation
                .createNotStarted("affiliate.postback", observationRegistry)
                .contextualName("postback")
                .start();

        // Le clickId est une donnée de diagnostic, jamais un tag de métrique.
        observation.highCardinalityKeyValue(
                "click.id",
                request.clickId().toString());

        try (Observation.Scope scope = observation.openScope()) {

            observation.event(Observation.Event.of("postback.received"));

            Number profileIdClaim = jwt.getClaim("profileId");

            if (profileIdClaim == null) {
                throw new IllegalStateException(
                        "profileId claim is missing from JWT");
            }

            RateLimitDecision decision = postbackRateLimiter.checkLimit(profileIdClaim);

            if (!decision.allowed()) {
                Counter.builder("affiliate.postbacks.limites")
                        .register(meterRegistry)
                        .increment();

                log.warn("event=POSTBACK_REJECTED reason=RATE_LIMIT_EXCEEDED");

                throw new PostbackRateLimitException(
                        decision.retryAfterSeconds());
            }

            Long advertiserId = profileIdClaim.longValue();

            PostbackResult result = conversionService.declareConversion(advertiserId, request);

            if (result.duplicate()) {
                resultat = "doublon";
                observation.event(
                        Observation.Event.of("postback.duplicate"));
            } else {
                resultat = "accepte";
            }

            HttpStatus status = result.duplicate()
                    ? HttpStatus.OK
                    : HttpStatus.CREATED;

            return ResponseEntity
                    .status(status)
                    .body(result.response());

        } catch (PostbackRejectedException exception) {

            raison = exception.getRejectionReason().name();
            observation.error(exception);

            throw exception;

        } catch (RuntimeException exception) {

            observation.error(exception);
            throw exception;

        } finally {

            observation.lowCardinalityKeyValue("resultat", resultat);
            observation.lowCardinalityKeyValue("raison", raison);

            Timer.builder("affiliate.postbacks")
                    .description("Durée de traitement des postbacks")
                    .tag("resultat", resultat)
                    .tag("raison", raison)
                    .register(meterRegistry);

            sample.stop(
                    Timer.builder("affiliate.postbacks")
                            .tag("resultat", resultat)
                            .tag("raison", raison)
                            .register(meterRegistry));

            observation.stop();
        }
    }
}