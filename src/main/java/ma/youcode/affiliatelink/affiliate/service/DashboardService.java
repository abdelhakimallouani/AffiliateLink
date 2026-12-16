package ma.youcode.affiliatelink.affiliate.service;

import org.springframework.data.domain.Pageable;

import ma.youcode.affiliatelink.affiliate.dto.response.AdvertiserDashboardResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PublisherDailyClicksResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PublisherDailyCommissionsResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PublisherDashboardResponse;

public interface DashboardService {

    PublisherDashboardResponse getPublisherDashboard(Long publisherId, Pageable pageable);

    AdvertiserDashboardResponse getAdvertiserDashboard(Long advertiserId, Pageable pageable);

    PublisherDailyClicksResponse getPublisherDailyClicks(Long publisherId, Long campaignId, Pageable pageable);

    PublisherDailyCommissionsResponse getPublisherDailyCommissions(Long publisherId, Long campaignId,
            Pageable pageable);
}
