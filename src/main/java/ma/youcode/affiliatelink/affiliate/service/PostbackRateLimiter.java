package ma.youcode.affiliatelink.affiliate.service;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.config.PostbackRateLimitProperties;
import ma.youcode.affiliatelink.affiliate.dto.response.RateLimitDecision;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class PostbackRateLimiter {

    private final PostbackRateLimitProperties properties;

    private final Clock clock = Clock.systemUTC();

    private final ConcurrentHashMap<Number, Window> windows = new ConcurrentHashMap<>();

    public RateLimitDecision checkLimit(Number advertiserId) {

        if (advertiserId == null) {
            throw new IllegalArgumentException("Advertiser ID is required");
        }

        if (!properties.enabled()) {
            return RateLimitDecision.permit();
        }

        if (properties.limit() <= 0 || properties.windowSeconds() <= 0) {
            throw new IllegalStateException("Invalid rate limit configuration");
        }

        long now = clock.millis();
        long windowMillis = properties.windowSeconds() * 1000L;

        AtomicReference<RateLimitDecision> decision = new AtomicReference<>();

        windows.compute(advertiserId, (id, currentWindow) -> {

            // Première requête ou fenêtre expirée
            if (currentWindow == null || now - currentWindow.startedAt() >= windowMillis) {

                decision.set(RateLimitDecision.permit());

                return new Window(now, 1);
            }

            // La limite n'est pas encore atteinte
            if (currentWindow.count() < properties.limit()) {

                decision.set(RateLimitDecision.permit());

                return new Window(currentWindow.startedAt(), currentWindow.count() + 1);
            }

            // Limite atteinte
            long elapsed = now - currentWindow.startedAt();
            long remainingMillis = windowMillis - elapsed;

            long retryAfter = Math.max(1, (remainingMillis + 999) / 1000);

            decision.set(RateLimitDecision.reject(retryAfter));

            return currentWindow;
        });

        return decision.get();
    }

    private record Window(long startedAt, int count) {
    }
}
