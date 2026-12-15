package ma.youcode.affiliatelink.affiliate.service;

import ma.youcode.affiliatelink.affiliate.dto.response.CommissionResponse;
import ma.youcode.affiliatelink.affiliate.entity.Click;
import ma.youcode.affiliatelink.affiliate.entity.Conversion;

import java.math.BigDecimal;

public interface CommissionService {

    boolean createForConversion(Conversion conversion, Long campaignId, BigDecimal amount);

    boolean createForClick(Click click, Long campaignId, BigDecimal amount);

    void validateCommission(Long commissionId, Long advertiserId);

    void rejectCommission(Long commissionId, Long advertiserId, String reason);

    CommissionResponse getCommissionById(Long commissionId, Long advertiserId);
}
