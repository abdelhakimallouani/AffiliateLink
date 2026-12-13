package ma.youcode.affiliatelink.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.entity.Click;
import ma.youcode.affiliatelink.affiliate.entity.Commission;
import ma.youcode.affiliatelink.affiliate.entity.Conversion;
import ma.youcode.affiliatelink.affiliate.enums.CommissionStatus;
import ma.youcode.affiliatelink.affiliate.repository.CommissionRepository;
import ma.youcode.affiliatelink.affiliate.service.BudgetService;
import ma.youcode.affiliatelink.affiliate.service.CommissionService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class CommissionServiceImpl implements CommissionService {

    private final CommissionRepository commissionRepository;
    private final BudgetService budgetService;

    @Override
    @Transactional
    public boolean createForConversion(Conversion conversion, Long campaignId, BigDecimal amount) {

        if (commissionRepository.existsByConversion_Id(conversion.getId())) {
            return false;
        }

        boolean reserved = budgetService.tryReserve(campaignId, amount);

        if (!reserved) {
            return false;
        }

        Commission commission = new Commission(campaignId, conversion, null, amount, CommissionStatus.EN_ATTENTE);

        commissionRepository.save(commission);

        return true;
    }

    @Override
    @Transactional
    public boolean createForClick(Click click, Long campaignId, BigDecimal amount) {

        if (!click.isBillable()) {
            return false;
        }

        if (commissionRepository.existsByClick_Id(click.getId())) {
            return false;
        }

        boolean reserved = budgetService.tryReserve(campaignId, amount);

        if (!reserved) {
            return false;
        }

        Commission commission = new Commission(campaignId, null, click, amount, CommissionStatus.EN_ATTENTE);

        commissionRepository.save(commission);

        return true;
    }
}
