package ma.youcode.affiliatelink.affiliate.service.impl;

import lombok.RequiredArgsConstructor;

import ma.youcode.affiliatelink.affiliate.dto.response.*;
import ma.youcode.affiliatelink.affiliate.entity.Participation;
import ma.youcode.affiliatelink.affiliate.enums.CommissionStatus;
import ma.youcode.affiliatelink.affiliate.repository.DashboardRepository;
import ma.youcode.affiliatelink.affiliate.repository.ParticipationRepository;
import ma.youcode.affiliatelink.affiliate.service.DashboardService;
import ma.youcode.affiliatelink.offer.api.AdvertiserCampaignInfo;
import ma.youcode.affiliatelink.offer.api.OfferApi;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final DashboardRepository dashboardRepository;
    private final ParticipationRepository participationRepository;
    private final OfferApi offerApi;

    // PUBLISHER DASHBOARD

    @Override
    public PublisherDashboardResponse getPublisherDashboard(Long publisherId, Pageable pageable) {

        // 1. Statistiques generales du Publisher

        long billableClicks = dashboardRepository.countBillableClicksByPublisherId(publisherId);

        long nonBillableClicks = dashboardRepository.countNonBillableClicksByPublisherId(publisherId);

        long conversions = dashboardRepository.countConversionsByPublisherId(publisherId);

        BigDecimal pending = getPublisherCommissionAmount(publisherId, CommissionStatus.EN_ATTENTE);

        BigDecimal validated = getPublisherCommissionAmount(publisherId, CommissionStatus.VALIDEE);

        BigDecimal rejected = getPublisherCommissionAmount(publisherId, CommissionStatus.REFUSEE);

        // 2. Recuperer les participations avec pagination

        Page<Participation> participationPage = participationRepository.findAllByPublisherId(publisherId, pageable);

        // 3. Transformer chaque participation en statistiques

        Page<PublisherPerformanceResponse> performances = participationPage.map(this::mapPublisherPerformance);
        // Page<PublisherPerformanceResponse> performances =
        // participationPage.map(participation ->
        // mapPublisherPerformance(publisherId, participation)
        // );

        // 4. Retourner le dashboard

        return new PublisherDashboardResponse(billableClicks, nonBillableClicks, conversions, pending, validated,
                rejected, performances);
    }

    private PublisherPerformanceResponse mapPublisherPerformance(Participation participation) {

        Long participationId = participation.getId();

        long billableClicks = dashboardRepository.countBillableClicksByParticipationId(participationId);

        long nonBillableClicks = dashboardRepository.countNonBillableClicksByParticipationId(participationId);

        long conversions = dashboardRepository.countConversionsByParticipationId(participationId);

        BigDecimal pending = dashboardRepository.sumCommissionsByParticipationAndStatus(participationId,
                CommissionStatus.EN_ATTENTE);

        BigDecimal validated = dashboardRepository.sumCommissionsByParticipationAndStatus(participationId,
                CommissionStatus.VALIDEE);

        BigDecimal rejected = dashboardRepository.sumCommissionsByParticipationAndStatus(participationId,
                CommissionStatus.REFUSEE);

        return new PublisherPerformanceResponse(participation.getId(), participation.getCampaignId(),
                participation.getLinkCode(), participation.isActive(), billableClicks, nonBillableClicks, conversions,
                pending, validated, rejected);
    }

    private BigDecimal getPublisherCommissionAmount(Long publisherId, CommissionStatus status) {
        return dashboardRepository.sumCommissionsByPublisherAndStatus(publisherId, status);
    }

    // ADVERTISER DASHBOARD

    @Override
    public AdvertiserDashboardResponse getAdvertiserDashboard(Long advertiserId, Pageable pageable) {

        // 1. Recuperer les campagnes appartenant à cet Advertiser

        List<AdvertiserCampaignInfo> allCampaigns = offerApi.getCampaignsByAdvertiserId(advertiserId);

        // 2. Extraire les IDs des campagnes

        List<Long> campaignIds = allCampaigns.stream().map(AdvertiserCampaignInfo::campaignId).toList();

        // 3. Calculer les statistiques generales

        long billableClicks = 0;
        long nonBillableClicks = 0;
        long conversions = 0;

        BigDecimal pending = BigDecimal.ZERO;
        BigDecimal validated = BigDecimal.ZERO;
        BigDecimal rejected = BigDecimal.ZERO;

        if (!campaignIds.isEmpty()) {
            billableClicks = dashboardRepository.countBillableClicksByCampaignIds(campaignIds);
            nonBillableClicks = dashboardRepository.countNonBillableClicksByCampaignIds(campaignIds);
            conversions = dashboardRepository.countConversionsByCampaignIds(campaignIds);
            pending = getAdvertiserCommissionAmount(campaignIds, CommissionStatus.EN_ATTENTE);
            validated = getAdvertiserCommissionAmount(campaignIds, CommissionStatus.VALIDEE);
            rejected = getAdvertiserCommissionAmount(campaignIds, CommissionStatus.REFUSEE);
        }

        // 4. Pagination des campagnes

        int page = pageable.getPageNumber();
        int size = pageable.getPageSize();

        int start = Math.min(page * size, allCampaigns.size());
        int end = Math.min(start + size, allCampaigns.size());

        List<AdvertiserCampaignInfo> selectedCampaigns = allCampaigns.subList(start, end);

        // 5. Transformer les campagnes en performances

        List<CampaignPerformanceResponse> performances = selectedCampaigns.stream().map(this::mapCampaignPerformance)
                .toList();

        Page<CampaignPerformanceResponse> campaignPage = new PageImpl<>(performances, pageable, allCampaigns.size());

        // 6. Retourner le dashboard

        return new AdvertiserDashboardResponse(billableClicks, nonBillableClicks, conversions, pending, validated,
                rejected, campaignPage);
    }

    private CampaignPerformanceResponse mapCampaignPerformance(AdvertiserCampaignInfo campaign) {

        Long campaignId = campaign.campaignId();

        long billableClicks = dashboardRepository.countBillableClicksByCampaignId(campaignId);

        long nonBillableClicks = dashboardRepository.countNonBillableClicksByCampaignId(campaignId);

        long conversions = dashboardRepository.countConversionsByCampaignId(campaignId);

        BigDecimal pending = dashboardRepository.sumCommissionsByCampaignAndStatus(campaignId,
                CommissionStatus.EN_ATTENTE);

        BigDecimal validated = dashboardRepository.sumCommissionsByCampaignAndStatus(campaignId,
                CommissionStatus.VALIDEE);

        BigDecimal rejected = dashboardRepository.sumCommissionsByCampaignAndStatus(campaignId,
                CommissionStatus.REFUSEE);

        return new CampaignPerformanceResponse(campaignId, campaign.active(), billableClicks, nonBillableClicks,
                conversions, pending, validated, rejected);
    }

    private BigDecimal getAdvertiserCommissionAmount(List<Long> campaignIds, CommissionStatus status) {
        return dashboardRepository.sumCommissionsByCampaignIdsAndStatus(campaignIds, status);
    }

    @Override
    public PublisherDailyClicksResponse getPublisherDailyClicks(Long publisherId, Long campaignId, Pageable pageable) {
        Participation participation = participationRepository.findByPublisherIdAndCampaignId(publisherId, campaignId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campaign not found for this publisher"));

        String campaignName = offerApi.getCampaignDashboardInfo(campaignId).map(info -> info.campaignName())
                .orElse("Campagne inconnue");

        Page<DailyClickStatResponse> dailyClicks = dashboardRepository
                .findDailyClicksByPublisherAndCampaign(publisherId, campaignId, pageable)
                .map(stat -> new DailyClickStatResponse(stat.getDate(), stat.getTotalClicks(), stat.getBillableClicks(),
                        stat.getNonBillableClicks()));

        return new PublisherDailyClicksResponse(participation.getCampaignId(), campaignName, dailyClicks);
    }

    @Override
    public PublisherDailyCommissionsResponse getPublisherDailyCommissions(Long publisherId, Long campaignId,
            Pageable pageable) {
        Participation participation = participationRepository.findByPublisherIdAndCampaignId(publisherId, campaignId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campaign not found for this publisher"));

        String campaignName = offerApi.getCampaignDashboardInfo(campaignId).map(info -> info.campaignName())
                .orElse("Campagne inconnue");

        Page<DailyCommissionStatResponse> dailyCommissions = dashboardRepository
                .findDailyCommissionsByPublisherAndCampaign(publisherId, campaignId, pageable)
                .map(stat -> new DailyCommissionStatResponse(stat.getDate(), stat.getCommissionsCount(),
                        stat.getTotalAmount()));

        return new PublisherDailyCommissionsResponse(participation.getCampaignId(), campaignName, dailyCommissions);
    }
}
