package ma.youcode.affiliatelink.affiliate.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(PostbackRateLimitProperties.class)
public class RateLimitConfig {
}
