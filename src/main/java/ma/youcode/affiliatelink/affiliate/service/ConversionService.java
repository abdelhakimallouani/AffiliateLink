package ma.youcode.affiliatelink.affiliate.service;

import ma.youcode.affiliatelink.affiliate.dto.request.PostbackRequest;
import ma.youcode.affiliatelink.affiliate.dto.response.PostbackResult;

public interface ConversionService {

    PostbackResult declareConversion(Long advertiserId, PostbackRequest request);
}
