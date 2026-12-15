
package ma.youcode.affiliatelink.affiliate.event.listener;

import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.affiliate.event.BudgetEpuise;
import ma.youcode.affiliatelink.affiliate.event.BudgetMisAJour;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
public class BudgetEventListener {

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBudgetUpdated(BudgetMisAJour event) {

        log.info("Budget updated for campaign {}. Remaining amount: {} MAD", event.campaignId(),
                event.remainingAmount());
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onBudgetExhausted(BudgetEpuise event) {

        log.warn("Budget exhausted for campaign {}", event.campaignId());
    }
}
