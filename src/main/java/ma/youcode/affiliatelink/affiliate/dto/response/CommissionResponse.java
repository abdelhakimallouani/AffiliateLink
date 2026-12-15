package ma.youcode.affiliatelink.affiliate.dto.response;

import ma.youcode.affiliatelink.affiliate.entity.Commission;
import ma.youcode.affiliatelink.affiliate.enums.CommissionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CommissionResponse(Long id, Long campaignId, BigDecimal amount, CommissionStatus status,
        String rejectionReason, Long conversionId, String clickId, LocalDateTime createdAt) {

    public static CommissionResponse from(Commission commission) {
        return new CommissionResponse(commission.getId(), commission.getCampaignId(), commission.getAmount(),
                commission.getStatus(), commission.getRejectionReason(),
                commission.getConversion() != null ? commission.getConversion().getId() : null,
                commission.getClick() != null ? commission.getClick().getId().toString() : null,
                commission.getCreatedAt());
    }
}