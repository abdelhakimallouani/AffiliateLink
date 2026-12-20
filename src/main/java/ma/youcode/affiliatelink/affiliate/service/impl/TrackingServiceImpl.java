package ma.youcode.affiliatelink.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.dto.response.ClickRedirect;
import ma.youcode.affiliatelink.affiliate.entity.Click;
import ma.youcode.affiliatelink.affiliate.entity.Participation;
import ma.youcode.affiliatelink.common.exception.AffiliateLinkNotFoundException;
import ma.youcode.affiliatelink.affiliate.repository.ClickRepository;
import ma.youcode.affiliatelink.affiliate.repository.ParticipationRepository;
import ma.youcode.affiliatelink.affiliate.service.CommissionService;
import ma.youcode.affiliatelink.affiliate.service.TrackingService;
import ma.youcode.affiliatelink.affiliate.util.IpHashUtil;
import ma.youcode.affiliatelink.offer.api.CampaignTrackingInfo;
import ma.youcode.affiliatelink.offer.api.OfferApi;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;


@Slf4j
@Service
@RequiredArgsConstructor
public class TrackingServiceImpl implements TrackingService {

        private static final Duration BILLABLE_WINDOW = Duration.ofMinutes(10);

        private final ParticipationRepository participationRepository;
        private final ClickRepository clickRepository;
        private final IpHashUtil ipHasher;
        private final OfferApi offerApi;
        private final CommissionService commissionService;

        @Override
        @Transactional
        public ClickRedirect registerClick(String linkCode, String ipAddress) {

                Participation participation = participationRepository
                                .findByLinkCode(linkCode)
                                .filter(Participation::isActive)
                                .orElseThrow(() -> new AffiliateLinkNotFoundException("Affiliate link not found"));

                if (!participation.isActive()) {
                        throw new AffiliateLinkNotFoundException(
                                        "This affiliate link is no longer active");
                }

                CampaignTrackingInfo campaign = offerApi.getCampaignTrackingInfo(participation.getCampaignId())
                                .filter(CampaignTrackingInfo::active)
                                .orElseThrow(() -> new AffiliateLinkNotFoundException("Campaign is not available"));

                String ipHash = ipHasher.hash(ipAddress);

                LocalDateTime since = LocalDateTime.now().minus(BILLABLE_WINDOW);

                boolean billable = !clickRepository
                                .existsRecentBillableClick(participation.getId(), ipHash, since);

                Click click = new Click(participation, ipHash, billable);

                Click savedClick = clickRepository.save(click);

                log.info("event=CLICK_TRACKED billable={}", billable);

                // commission uniquement pour les clics CPC facturables
                if (billable && "CPC".equals(campaign.remunerationModel())) {

                        commissionService.createForClick(savedClick, campaign.campaignId(),
                                        campaign.commissionAmount());
                }

                String redirectUrl = UriComponentsBuilder.fromUriString(campaign.landingUrl())
                                .queryParam("aff_click_id", click.getId()).build().encode().toUriString();

                return new ClickRedirect(click.getId(), redirectUrl);
        }
}
