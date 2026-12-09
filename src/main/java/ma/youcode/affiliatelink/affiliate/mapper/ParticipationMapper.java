package ma.youcode.affiliatelink.affiliate.mapper;

import ma.youcode.affiliatelink.affiliate.dto.response.ParticipationResponse;
import ma.youcode.affiliatelink.affiliate.entity.Participation;
import org.springframework.stereotype.Component;

@Component
public class ParticipationMapper {

    public ParticipationResponse toResponse(Participation participation) {
        return new ParticipationResponse(participation.getId(), participation.getPublisherId(),
                participation.getCampaignId(), participation.getLinkCode(), participation.isActive(),
                participation.getCreatedAt());
    }
}
