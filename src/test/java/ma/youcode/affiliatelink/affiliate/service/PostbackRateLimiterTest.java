
package ma.youcode.affiliatelink.affiliate.service;

import ma.youcode.affiliatelink.affiliate.config.PostbackRateLimitProperties;
import ma.youcode.affiliatelink.affiliate.dto.response.RateLimitDecision;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PostbackRateLimiterTest {

    private PostbackRateLimitProperties properties;
    private PostbackRateLimiter limiter;

    @BeforeEach
    void setUp() {
        properties = mock(PostbackRateLimitProperties.class);

        when(properties.enabled()).thenReturn(true);
        when(properties.limit()).thenReturn(5);
        when(properties.windowSeconds()).thenReturn(60L);

        limiter = new PostbackRateLimiter(properties);
    }

    @Test
    void shouldAllowFirstFiveRequests() {

        // Given
        Long advertiserId = 1L;

        // When / Then
        for (int i = 0; i < 5; i++) {
            RateLimitDecision decision =
                    limiter.checkLimit(advertiserId);

            assertTrue(decision.allowed());
        }
    }

    @Test
    void shouldRejectSixthRequest() {

        // Given
        Long advertiserId = 1L;

        for (int i = 0; i < 5; i++) {
            limiter.checkLimit(advertiserId);
        }

        // When
        RateLimitDecision decision =
                limiter.checkLimit(advertiserId);

        // Then
        assertFalse(decision.allowed());
        assertTrue(decision.retryAfterSeconds() > 0);
        assertTrue(decision.retryAfterSeconds() <= 60);
    }

    @Test
    void shouldKeepSeparateLimitsForEachAdvertiser() {

        // Given
        Long salmaId = 1L;
        Long karimId = 2L;

        for (int i = 0; i < 5; i++) {
            limiter.checkLimit(salmaId);
        }

        // When
        RateLimitDecision salmaDecision =
                limiter.checkLimit(salmaId);

        RateLimitDecision karimDecision =
                limiter.checkLimit(karimId);

        // Then
        assertFalse(salmaDecision.allowed());
        assertTrue(karimDecision.allowed());
    }

    @Test
    void shouldAllowRequestsWhenRateLimitIsDisabled() {

        // Given
        when(properties.enabled()).thenReturn(false);

        // When
        RateLimitDecision decision =
                limiter.checkLimit(1L);

        // Then
        assertTrue(decision.allowed());
    }
}
