
package ma.youcode.affiliatelink.offer.event.listener;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.event.BudgetEpuise;
import ma.youcode.affiliatelink.offer.service.CampaignService;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BudgetEpuiseListener {

    private final CampaignService campaignService;

    @ApplicationModuleListener
    public void onBudgetEpuise(BudgetEpuise event) {
        campaignService.pauseCampaign(event.campaignId());
    }
}