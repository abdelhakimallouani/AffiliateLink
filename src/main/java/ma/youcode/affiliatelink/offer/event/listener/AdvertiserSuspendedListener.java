package ma.youcode.affiliatelink.offer.event.listener;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.offer.service.CampaignService;
import ma.youcode.affiliatelink.profile.event.AdvertiserSuspended;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdvertiserSuspendedListener {

    private final CampaignService campaignService;

    @ApplicationModuleListener
    public void onAdvertiserSuspended(AdvertiserSuspended event) {
        campaignService.pauseCampaignsByAdvertiser(event.advertiserId());
    }
}