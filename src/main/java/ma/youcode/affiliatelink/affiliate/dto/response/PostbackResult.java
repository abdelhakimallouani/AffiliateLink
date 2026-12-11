package ma.youcode.affiliatelink.affiliate.dto.response;

public record PostbackResult(
    PostbackResponse response,
    boolean duplicate
) {}

