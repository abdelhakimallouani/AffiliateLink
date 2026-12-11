package ma.youcode.affiliatelink.affiliate.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import ma.youcode.affiliatelink.affiliate.enums.ConversionType;

import java.util.UUID;

public record PostbackRequest(

        @NotNull UUID clickId,

        @NotBlank @Size(max = 150) String orderId,

        @NotNull ConversionType type

) {
}
