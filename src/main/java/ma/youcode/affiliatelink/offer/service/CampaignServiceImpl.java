package ma.youcode.affiliatelink.offer.service;

import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.common.exception.CampaignNotFoundException;
import ma.youcode.affiliatelink.common.exception.InvalidStatusExcetion;
import ma.youcode.affiliatelink.common.exception.ResourceNotFoundException;
import ma.youcode.affiliatelink.offer.dto.CampaignResponse;
import ma.youcode.affiliatelink.offer.dto.CreateCampaignRequest;
import ma.youcode.affiliatelink.offer.dto.UpdateCampaignStatusRequest;
import ma.youcode.affiliatelink.offer.entity.Campaign;
import ma.youcode.affiliatelink.offer.entity.Offer;
import ma.youcode.affiliatelink.offer.enums.CampaignStatus;
import ma.youcode.affiliatelink.offer.event.CampaignPaused;
import ma.youcode.affiliatelink.offer.repository.CampaignRepository;
import ma.youcode.affiliatelink.offer.repository.OfferRepository;

import io.micrometer.core.instrument.MeterRegistry;

@Slf4j
@Service
@RequiredArgsConstructor
public class CampaignServiceImpl implements CampaignService {
    private final OfferRepository offerRepository;
    private final CampaignRepository campaignRepository;
    private final ApplicationEventPublisher eventPublisher;
    private final MeterRegistry meterRegistry;

    // public CampaignServiceImpl(OfferRepository offerRepository,
    // CampaignRepository campaignRepository) {
    // this.offerRepository = offerRepository;
    // this.campaignRepository = campaignRepository;
    // }

    @Override
    @Transactional
    public CampaignResponse createCampaign(Long offerId, CreateCampaignRequest request) {
        Offer offer = offerRepository.findById(offerId)
                .orElseThrow(() -> new ResourceNotFoundException("Offre introuvable avec l'id : " + offerId));

        if (!request.endDate().isAfter(request.startDate())) {
            throw new InvalidStatusExcetion("La date de fin doit etre apres la date de debut");
        }

        // LocalDate start = LocalDate.now();
        Campaign campaign = new Campaign(request.name().trim(), request.startDate(), request.endDate(),
                request.budget(), request.payoutModel(), request.payoutValue());

        offer.addCampaign(campaign);

        Campaign saveCampaign = campaignRepository.save(campaign);

        log.info(
                "event=CAMPAIGN_CREATED campaignId={} status={}",
                saveCampaign.getId(),
                saveCampaign.getStatus());

        return new CampaignResponse(saveCampaign.getId(), offer.getId(), saveCampaign.getName(),
                saveCampaign.getStartDate(), saveCampaign.getEndDate(), saveCampaign.getBudget(),
                saveCampaign.getPayoutModel(), saveCampaign.getPayoutValue(), saveCampaign.getStatus());
    }

    @Override
    @Transactional(readOnly = true)
    public List<CampaignResponse> getCampaigns(CampaignStatus status) {
        List<Campaign> campaigns;
        if (status == null) {
            campaigns = campaignRepository.findAll();
        } else {
            campaigns = campaignRepository.findByStatus(status);
        }

        return campaigns.stream()
                .map(campaign -> new CampaignResponse(campaign.getId(), campaign.getOffer().getId(), campaign.getName(),
                        campaign.getStartDate(), campaign.getEndDate(), campaign.getBudget(), campaign.getPayoutModel(),
                        campaign.getPayoutValue(), campaign.getStatus()))
                .toList();
    }

    @Override
    @Transactional
    public void updateCampaignStatus(Long camId, UpdateCampaignStatusRequest request) {
        Campaign campaign = campaignRepository.findById(camId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found with id: " + camId));

        CampaignStatus newStatus = request.status();

        if (campaign.getStatus() == newStatus) {
            throw new InvalidStatusExcetion("Campaign already has this status");
        }

        campaign.setStatus(newStatus);

        campaignRepository.save(campaign);

        log.info(
                "event=CAMPAIGN_STATUS_UPDATED campaignId={} status={}",
                campaign.getId(),
                newStatus);

    }

    @Override
    @Transactional
    public void pauseCampaign(Long campaignId) {

        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new CampaignNotFoundException("Campain not found" + campaignId));

        // Une campagne dejà arrêtee ne genère pas un nouvel evenement.
        if (campaign.getStatus() != CampaignStatus.ACTIVE) {

            log.debug(
                    "event=CAMPAIGN_PAUSE_SKIPPED campaignId={} currentStatus={}",
                    campaignId,
                    campaign.getStatus());
            return;
        }

        campaign.pause();

        meterRegistry.counter(
                "affiliate.campagnes.pauses",
                "cause",
                "budget_epuise").increment();

        eventPublisher.publishEvent(
                new CampaignPaused(campaign.getId()));

        log.warn(
                "event=CAMPAIGN_AUTO_PAUSED campaignId={} reason=BUDGET_EXHAUSTED status={}",
                campaign.getId(),
                CampaignStatus.PAUSED);
    }

    @Override
    @Transactional
    public void pauseCampaignsByAdvertiser(Long advertiserId) {

        // 1. Recuperer les campagnes ACTIVE de l'annonceur
        List<Campaign> campaigns = campaignRepository.findAllByOfferAdvertiserIdAndStatus(
                advertiserId,
                CampaignStatus.ACTIVE);

        // 2. Suspendre chaque campagne
        for (Campaign campaign : campaigns) {
            campaign.pause();

            meterRegistry.counter(
                    "affiliate.campagnes.pauses",
                    "cause",
                    "advertiser_suspendu").increment();

            // 3. Publier l'evenement
            eventPublisher.publishEvent(
                    new CampaignPaused(campaign.getId()));

            log.warn(
                    "event=CAMPAIGN_AUTO_PAUSED campaignId={} reason=ADVERTISER_SUSPENDED status={}",
                    campaign.getId(),
                    CampaignStatus.PAUSED);
        }

        log.debug(
                "event=ADVERTISER_CAMPAIGNS_PAUSE_COMPLETED pausedCampaignCount={}",
                campaigns.size());
    }

}
