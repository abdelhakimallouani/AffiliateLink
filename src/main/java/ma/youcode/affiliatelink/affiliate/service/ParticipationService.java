package ma.youcode.affiliatelink.affiliate.service;

import ma.youcode.affiliatelink.affiliate.dto.response.ParticipationResponse;

import java.util.List;

public interface ParticipationService {

    ParticipationResponse joinCampaign(Long campaignId, String email);

    List<ParticipationResponse> getMyParticipations(String email);

    ParticipationResponse getParticipation(Long id, String email);

    void deactivateParticipation(Long id, String email);

    void deactivateByCampaignId(Long campaignId);
}
