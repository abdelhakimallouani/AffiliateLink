package ma.youcode.affiliatelink.offer.service;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.offer.api.CampaignAvailability;
import ma.youcode.affiliatelink.offer.api.CampaignPostbackInfo;
import ma.youcode.affiliatelink.offer.api.CampaignTrackingInfo;
import ma.youcode.affiliatelink.offer.api.OfferApi;
import ma.youcode.affiliatelink.offer.entity.Campaign;
import ma.youcode.affiliatelink.offer.enums.CampaignStatus;
import ma.youcode.affiliatelink.offer.repository.CampaignRepository;

import java.math.BigDecimal;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OfferApiImpl implements OfferApi {

        private final CampaignRepository campaignRepository;

        @Override
        public CampaignAvailability getCampaignAvailability(Long campaignId) {

                return campaignRepository.findById(campaignId)
                                .map(campaign -> new CampaignAvailability(campaign.getId(), true,
                                                campaign.getStatus() == CampaignStatus.ACTIVE))
                                .orElseGet(() -> new CampaignAvailability(campaignId, false, false));
        }

        @Override
        public Optional<CampaignTrackingInfo> getCampaignTrackingInfo(Long campaignId) {
                return campaignRepository.findById(campaignId)
                                .map(campaign -> new CampaignTrackingInfo(
                                                campaign.getId(),
                                                campaign.getStatus() == CampaignStatus.ACTIVE,
                                                campaign.getOffer().getTargetUrl(),
                                                campaign.getPayoutModel().name(),
                                                campaign.getPayoutValue()));
        }

        @Override
        public Optional<CampaignPostbackInfo> getCampaignPostbackInfo(
                        Long campaignId) {
                return campaignRepository.findById(campaignId)
                                .map(campaign -> new CampaignPostbackInfo(
                                                campaign.getId(),
                                                campaign.getOffer().getAdvertiserId(), // à adapter à ton modèle
                                                campaign.getPayoutModel().name(), // à adapter
                                                campaign.getPayoutValue()));
        }

        @Override
        @Transactional(readOnly = true)
        public Optional<BigDecimal> getCampaignBudget(Long campaignId) {

                return campaignRepository.findById(campaignId).map(Campaign::getBudget);
        }
}
