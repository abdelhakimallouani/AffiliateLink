package ma.youcode.affiliatelink.affiliate.dto.response;

import java.time.LocalDateTime;

public record ParticipationResponse(
        Long id,
        Long publisherId,
        Long campaignId,
        String linkCode,
        boolean active,
        LocalDateTime createdAt
) {}
