package ma.youcode.affiliatelink.affiliate.dto.response;

import ma.youcode.affiliatelink.affiliate.entity.Conversion;
import ma.youcode.affiliatelink.affiliate.enums.ConversionType;

import java.time.LocalDateTime;

public record PostbackResponse(Long id, Long advertiserId, String orderId, ConversionType type,
        LocalDateTime createdAt) {
    public static PostbackResponse from(Conversion conversion) {
        return new PostbackResponse(conversion.getId(), conversion.getAdvertiserId(), conversion.getOrderId(),
                conversion.getType(), conversion.getCreatedAt());
    }
}
