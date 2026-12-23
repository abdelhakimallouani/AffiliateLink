
package ma.youcode.affiliatelink.offer.event.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.common.event.BudgetEpuise;
import ma.youcode.affiliatelink.offer.service.CampaignService;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class BudgetEpuiseListener {

    private final CampaignService campaignService;

    @ApplicationModuleListener
    public void onBudgetEpuise(BudgetEpuise event) {
        log.info(
                "event=BUDGET_EXHAUSTED_LISTENER campaignId={}",
                event.campaignId());
        campaignService.pauseCampaign(event.campaignId());
    }
}