package ma.youcode.affiliatelink.affiliate.event.listener;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.service.ParticipationService;
import ma.youcode.affiliatelink.offer.event.CampaignArchived;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CampaignArchivedListener {

    private final ParticipationService participationService;

    @ApplicationModuleListener
    public void onCampaignArchived(CampaignArchived event) {
        participationService.deactivateByCampaignId(event.campaignId());
    }
}