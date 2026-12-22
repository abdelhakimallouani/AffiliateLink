package ma.youcode.affiliatelink.affiliate.service.impl;

import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.youcode.affiliatelink.affiliate.dto.request.PostbackRequest;
import ma.youcode.affiliatelink.affiliate.dto.response.PostbackResponse;
import ma.youcode.affiliatelink.affiliate.dto.response.PostbackResult;
import ma.youcode.affiliatelink.affiliate.entity.Click;
import ma.youcode.affiliatelink.affiliate.entity.Conversion;
import ma.youcode.affiliatelink.affiliate.enums.ConversionType;
import ma.youcode.affiliatelink.affiliate.repository.ClickRepository;
import ma.youcode.affiliatelink.affiliate.repository.ConversionRepository;
import ma.youcode.affiliatelink.affiliate.service.CommissionService;
import ma.youcode.affiliatelink.affiliate.service.ConversionService;
import ma.youcode.affiliatelink.common.enums.PostbackRejectionReason;
import ma.youcode.affiliatelink.common.exception.PostbackRejectedException;
import ma.youcode.affiliatelink.offer.api.CampaignPostbackInfo;
import ma.youcode.affiliatelink.offer.api.OfferApi;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConversionServiceImpl implements ConversionService {

    private static final int ATTRIBUTION_WINDOW_DAYS = 30;

    private final ClickRepository clickRepository;
    private final ConversionRepository conversionRepository;
    private final CommissionService commissionService;
    private final OfferApi offerApi;
    private final ObservationRegistry observationRegistry;

    @Override
    @Transactional
    public PostbackResult declareConversion(
            Long advertiserId,
            PostbackRequest request) {

        // 1. Vérification du doublon
        recordPostbackEvent("postback.duplicate_check");

        var existing = conversionRepository
                .findByAdvertiserIdAndOrderId(advertiserId, request.orderId());

        if (existing.isPresent()) {
            log.warn("event=POSTBACK_DUPLICATE");

            recordPostbackEvent("postback.duplicate");

            return new PostbackResult(
                    PostbackResponse.from(existing.get()),
                    true
            );
        }

        // 2. Recherche du clic
        recordPostbackEvent("postback.click_lookup");

        Click click = clickRepository.findById(request.clickId())
                .orElseThrow(() -> rejected(
                        HttpStatus.NOT_FOUND,
                        PostbackRejectionReason.CLIC_INCONNU,
                        "Click not found"
                ));

        recordPostbackEvent("postback.click_found");

        Long campaignId = click.getParticipation().getCampaignId();

        // 3. Récupération et vérification de l'annonceur
        CampaignPostbackInfo campaign = offerApi
                .getCampaignPostbackInfo(campaignId)
                .orElseThrow(() -> rejected(
                        HttpStatus.NOT_FOUND,
                        PostbackRejectionReason.AUCUNE,
                        "Campaign not found"
                ));

        if (!campaign.advertiserId().equals(advertiserId)) {
            throw rejected(
                    HttpStatus.FORBIDDEN,
                    PostbackRejectionReason.AUTRE_MARQUE,
                    "This click does not belong to your campaigns"
            );
        }

        recordPostbackEvent("postback.advertiser_verified");

        // 4. Vérification de la fenêtre d'attribution
        LocalDateTime attributionLimit =
                LocalDateTime.now().minusDays(ATTRIBUTION_WINDOW_DAYS);

        if (click.getCreatedAt().isBefore(attributionLimit)) {
            throw rejected(
                    HttpStatus.CONFLICT,
                    PostbackRejectionReason.FENETRE_DEPASSEE,
                    "The attribution window has expired"
            );
        }

        recordPostbackEvent("postback.attribution_window_verified");

        // 5. Vérification du type de conversion
        validateRemunerationModel(
                campaign.remunerationModel(),
                request.type()
        );

        recordPostbackEvent("postback.conversion_type_verified");

        // 6. Création de la conversion
        Conversion conversion = new Conversion(
                click,
                advertiserId,
                request.orderId(),
                request.type()
        );

        Conversion saved = conversionRepository.save(conversion);

        recordPostbackEvent("postback.conversion_created");

        // 7. Création de la commission
        boolean commissionCreated = commissionService.createForConversion(
                saved,
                campaignId,
                campaign.commissionAmount()
        );

        recordPostbackEvent(
                commissionCreated
                        ? "postback.commission_created"
                        : "postback.commission_skipped"
        );

        log.info("event=POSTBACK_ACCEPTED");

        return new PostbackResult(
                PostbackResponse.from(saved),
                false
        );
    }

    private void validateRemunerationModel(
            String remunerationModel,
            ConversionType conversionType) {

        boolean compatible = switch (remunerationModel) {
            case "CPL" -> conversionType == ConversionType.INSCRIPTION;
            case "CPA", "CPA_FIXED", "CPA_PERCENT" ->
                    conversionType == ConversionType.VENTE;
            default -> false;
        };

        if (!compatible) {
            throw rejected(
                    HttpStatus.CONFLICT,
                    PostbackRejectionReason.TYPE_INCOMPATIBLE,
                    "Conversion type is incompatible with remuneration model"
            );
        }
    }

    private PostbackRejectedException rejected(
            HttpStatus status,
            PostbackRejectionReason reason,
            String message) {

        log.warn("event=POSTBACK_REJECTED reason={}", reason);

        recordPostbackEvent("postback.rejected");

        return new PostbackRejectedException(status, reason, message);
    }

    private void recordPostbackEvent(String eventName) {

        Observation observation =
                observationRegistry.getCurrentObservation();

        if (observation != null) {
            observation.event(Observation.Event.of(eventName));
        }
    }
}
