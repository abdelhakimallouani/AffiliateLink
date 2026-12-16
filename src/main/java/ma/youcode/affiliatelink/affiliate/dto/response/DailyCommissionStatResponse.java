package ma.youcode.affiliatelink.affiliate.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DailyCommissionStatResponse(
        LocalDate date,
        long commissionsCount,
        BigDecimal totalAmount
) {
}