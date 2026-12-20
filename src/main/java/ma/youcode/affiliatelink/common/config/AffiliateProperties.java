package ma.youcode.affiliatelink.common.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

@ConfigurationProperties(prefix = "affiliate.rules")
@Validated
public record AffiliateProperties(

        @NotNull
        Duration attributionWindow,

        @NotNull
        Duration billableClickInterval,

        @Min(1)
        int postbacksPerMinute

) {
}