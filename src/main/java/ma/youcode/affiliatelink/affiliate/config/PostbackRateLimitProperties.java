package ma.youcode.affiliatelink.affiliate.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "affiliate.postback.rate-limit")
public record PostbackRateLimitProperties(boolean enabled, int limit, long windowSeconds) {
}
