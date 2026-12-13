package ma.youcode.affiliatelink.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.dto.request.PostbackRequest;
import ma.youcode.affiliatelink.affiliate.dto.response.PostbackResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PostbackResult;
import ma.youcode.affiliatelink.affiliate.entity.Click;
import ma.youcode.affiliatelink.affiliate.entity.Conversion;
import ma.youcode.affiliatelink.affiliate.enums.ConversionType;
import ma.youcode.affiliatelink.affiliate.exception.IncompatibleConversionException;
import ma.youcode.affiliatelink.affiliate.repository.ClickRepository;
import ma.youcode.affiliatelink.affiliate.repository.ConversionRepository;
import ma.youcode.affiliatelink.affiliate.service.CommissionService;
import ma.youcode.affiliatelink.affiliate.service.ConversionService;
import ma.youcode.affiliatelink.offer.api.CampaignPostbackInfo;
import ma.youcode.affiliatelink.offer.api.OfferApi;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class ConversionServiceImpl implements ConversionService {

    private static final int ATTRIBUTION_WINDOW_DAYS = 30;

    private final ClickRepository clickRepository;
    private final ConversionRepository conversionRepository;
    private final CommissionService commissionService;
    private final OfferApi offerApi;

    @Override
    @Transactional
    public PostbackResult declareConversion(
            Long advertiserId,
            PostbackRequest request) {

        var existing = conversionRepository
                .findByAdvertiserIdAndOrderId(advertiserId, request.orderId());

        if (existing.isPresent()) {
            return new PostbackResult(PostbackResponse.from(existing.get()), true);
        }

        Click click = clickRepository.findById(request.clickId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Click not found"));

        Long campaignId = click.getParticipation().getCampaignId();

        CampaignPostbackInfo campaign = offerApi
                .getCampaignPostbackInfo(campaignId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Campaign not found"));

        if (!campaign.advertiserId().equals(advertiserId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This click does not belong to your campaigns");
        }

        LocalDateTime attributionLimit = LocalDateTime.now().minusDays(ATTRIBUTION_WINDOW_DAYS);

        if (click.getCreatedAt().isBefore(attributionLimit)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The attribution window of 30 days has expired");
        }

        validateRemunerationModel(campaign.remunerationModel(), request.type());

        Conversion conversion = new Conversion(click, advertiserId, request.orderId(), request.type());

        Conversion saved = conversionRepository.save(conversion);

        commissionService.createForConversion(saved, campaignId, campaign.commissionAmount());

        return new PostbackResult(PostbackResponse.from(saved), false);
    }

    private void validateRemunerationModel(String remunerationModel, ConversionType conversionType) {

        boolean compatible = switch (remunerationModel) {
            case "CPL" -> conversionType == ConversionType.INSCRIPTION;
            case "CPA" -> conversionType == ConversionType.VENTE;
            default -> false;
        };

        if (!compatible) {
            throw new IncompatibleConversionException("Conversion type " + conversionType
                    + " is incompatible with remuneration model " + remunerationModel);
        }
    }
}
