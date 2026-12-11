package ma.youcode.affiliatelink.affiliate.service;

import ma.youcode.affiliatelink.affiliate.dto.response.ClickRedirect;

public interface TrackingService {

    ClickRedirect registerClick(String linkCode, String ipAddress);
}