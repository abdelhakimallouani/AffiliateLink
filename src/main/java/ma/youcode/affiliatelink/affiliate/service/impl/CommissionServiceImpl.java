package ma.youcode.affiliatelink.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.affiliate.dto.response.CommissionResponse;
import ma.youcode.affiliatelink.affiliate.entity.Click;
import ma.youcode.affiliatelink.affiliate.entity.Commission;
import ma.youcode.affiliatelink.affiliate.entity.Conversion;
import ma.youcode.affiliatelink.affiliate.enums.CommissionStatus;
import ma.youcode.affiliatelink.common.exception.CampaignNotFoundException;
import ma.youcode.affiliatelink.common.exception.CommissionAlreadyProcessedException;
import ma.youcode.affiliatelink.common.exception.CommissionNotFoundException;
import ma.youcode.affiliatelink.common.exception.InvalidRejectionReasonException;
import ma.youcode.affiliatelink.common.exception.UnauthorizedCampaignAccessException;
import ma.youcode.affiliatelink.affiliate.repository.CommissionRepository;
import ma.youcode.affiliatelink.affiliate.service.BudgetService;
import ma.youcode.affiliatelink.affiliate.service.CommissionService;
import ma.youcode.affiliatelink.offer.api.CampaignPostbackInfo;
import ma.youcode.affiliatelink.offer.api.OfferApi;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import io.micrometer.core.instrument.MeterRegistry;
import ma.youcode.affiliatelink.offer.enums.PayoutModel;

import java.math.BigDecimal;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommissionServiceImpl implements CommissionService {

    private final CommissionRepository commissionRepository;
    private final BudgetService budgetService;
    private final OfferApi offerApi;
    private final MeterRegistry meterRegistry;

    @Override
    @Transactional
    public boolean createForConversion(Conversion conversion, Long campaignId, BigDecimal amount) {

        if (commissionRepository.existsByConversion_Id(conversion.getId())) {
            log.debug("event=COMMISSION_CREATION_SKIPPED reason=DUPLICATE_CONVERSION");

            return false;
        }

        boolean reserved = budgetService.tryReserve(campaignId, amount);

        if (!reserved) {
            log.debug("event=COMMISSION_CREATION_SKIPPED reason=INSUFFICIENT_BUDGET campaignId={}", campaignId);
            return false;
        }

        Commission commission = new Commission(campaignId, conversion, null, amount, CommissionStatus.EN_ATTENTE);

        commissionRepository.save(commission);

        incrementCommissionMetric(campaignId);

        log.info("event=COMMISSION_CREATED commissionId={} campaignId={} amount={} status={}", commission.getId(),
                campaignId, amount, CommissionStatus.EN_ATTENTE);

        return true;
    }

    @Override
    @Transactional
    public boolean createForClick(Click click, Long campaignId, BigDecimal amount) {

        if (!click.isBillable()) {

            log.debug("event=COMMISSION_CREATION_SKIPPED reason=NON_BILLABLE_CLICK");

            return false;
        }

        if (commissionRepository.existsByClick_Id(click.getId())) {
            log.debug("event=COMMISSION_CREATION_SKIPPED reason=DUPLICATE_CLICK");
            return false;
        }

        boolean reserved = budgetService.tryReserve(campaignId, amount);

        if (!reserved) {
            log.debug("event=COMMISSION_CREATION_SKIPPED reason=INSUFFICIENT_BUDGET campaignId={}",
                    campaignId);
            return false;
        }

        Commission commission = new Commission(campaignId, null, click, amount, CommissionStatus.EN_ATTENTE);

        commissionRepository.save(commission);

        incrementCommissionMetric(campaignId);

        log.info(
                "event=COMMISSION_CREATED commissionId={} campaignId={} amount={} status={}",
                commission.getId(),
                campaignId,
                amount,
                CommissionStatus.EN_ATTENTE);

        return true;
    }

    @Override
    @Transactional
    public void validateCommission(Long commissionId, Long advertiserId) {

        Commission commission = commissionRepository
                .findByIdForUpdate(commissionId)
                .orElseThrow(() -> new CommissionNotFoundException("Commission not found with id: " + commissionId));

        verifyCampaignOwnership(commission, advertiserId);

        verifyPendingStatus(commission);

        commission.setStatus(CommissionStatus.VALIDEE);

        meterRegistry.counter(
                "affiliate.commissions.decisions",
                "decision",
                "validee").increment();

        log.info(
                "event=COMMISSION_VALIDATED commissionId={} campaignId={} status={}",
                commission.getId(),
                commission.getCampaignId(),
                CommissionStatus.VALIDEE);

    }

    @Override
    @Transactional
    public void rejectCommission(Long commissionId, Long advertiserId, String reason) {

        if (reason == null || reason.isBlank()) {
            throw new InvalidRejectionReasonException("Rejection reason is required");
        }

        Commission commission = commissionRepository.findByIdForUpdate(commissionId)
                .orElseThrow(() -> new CommissionNotFoundException("Commission not found"));

        verifyCampaignOwnership(commission, advertiserId);

        verifyPendingStatus(commission);

        budgetService.release(commission.getCampaignId(), commission.getAmount());

        commission.setStatus(CommissionStatus.REFUSEE);
        commission.setRejectionReason(reason.trim());

        meterRegistry.counter(
                "affiliate.commissions.decisions",
                "decision",
                "refusee").increment();

        log.warn(
                "event=COMMISSION_REJECTED commissionId={} campaignId={} status={}",
                commission.getId(),
                commission.getCampaignId(),
                CommissionStatus.REFUSEE);
    }

    private void verifyPendingStatus(Commission commission) {

        if (commission.getStatus() != CommissionStatus.EN_ATTENTE) {
            log.debug(
                    "event=COMMISSION_PROCESSING_SKIPPED reason=ALREADY_PROCESSED commissionId={}",
                    commission.getId());
            throw new CommissionAlreadyProcessedException(
                    "Commission " + commission.getId() + " has already been processed");
        }
    }

    private void verifyCampaignOwnership(Commission commission, Long advertiserId) {

        CampaignPostbackInfo campaign = offerApi.getCampaignPostbackInfo(commission.getCampaignId())
                .orElseThrow(() -> new CampaignNotFoundException(
                        "Campaign not found with id: " + commission.getCampaignId()));

        if (!campaign.advertiserId().equals(advertiserId)) {
            throw new UnauthorizedCampaignAccessException("You are not the owner of this campaign");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CommissionResponse getCommissionById(Long commissionId, Long advertiserId) {

        Commission commission = commissionRepository.findById(commissionId)
                .orElseThrow(() -> new CommissionNotFoundException("Commission not found"));

        verifyCampaignOwnership(commission, advertiserId);

        return CommissionResponse.from(commission);
    }

    private void incrementCommissionMetric(Long campaignId) {

        CampaignPostbackInfo campaign = offerApi.getCampaignPostbackInfo(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException(
                        "Campaign not found with id: " + campaignId));

        String modele = switch (campaign.remunerationModel()) {
            case "CPC" -> "CPC";
            case "CPL" -> "CPL";
            case "CPA", "CPA_FIXED", "CPA_PERCENT" -> "CPA";
            default -> throw new IllegalArgumentException(
                    "Unsupported remuneration model: " + campaign.remunerationModel());
        };

        meterRegistry.counter("affiliate.commissions", "modele", modele).increment();
    }
}
