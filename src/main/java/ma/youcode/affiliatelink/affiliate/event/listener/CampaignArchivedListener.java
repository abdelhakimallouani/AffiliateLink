package ma.youcode.affiliatelink.affiliate.event.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.affiliate.service.ParticipationService;
import ma.youcode.affiliatelink.offer.event.CampaignArchived;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class CampaignArchivedListener {

    private final ParticipationService participationService;

    @ApplicationModuleListener
    public void onCampaignArchived(CampaignArchived event) {
        // Log avant le traitement
        log.info(
                "event=CAMPAIGN_ARCHIVED_LISTENER campaignId={}",
                event.campaignId());

        participationService.deactivateByCampaignId(event.campaignId());

        // Log après le traitement
        log.info(
                "event=CAMPAIGN_ARCHIVED_PROCESSED campaignId={}",
                event.campaignId());
    }
}