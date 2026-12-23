package ma.youcode.affiliatelink.offer.event.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.offer.service.CampaignService;
import ma.youcode.affiliatelink.profile.event.AdvertiserSuspended;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Slf4j 
@Component
@RequiredArgsConstructor
public class AdvertiserSuspendedListener {

    private final CampaignService campaignService;

    @ApplicationModuleListener
    public void onAdvertiserSuspended(AdvertiserSuspended event) {
        log.info(
                "event=ADVERTISER_SUSPENDED_LISTENER advertiserId={}",
                event.advertiserId());
        campaignService.pauseCampaignsByAdvertiser(event.advertiserId());
    }
}