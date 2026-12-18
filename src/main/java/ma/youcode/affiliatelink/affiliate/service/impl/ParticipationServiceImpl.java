package ma.youcode.affiliatelink.affiliate.service.impl;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.affiliate.dto.response.ParticipationResponse;
import ma.youcode.affiliatelink.affiliate.entity.Participation;
import ma.youcode.affiliatelink.affiliate.exception.*;
import ma.youcode.affiliatelink.affiliate.mapper.ParticipationMapper;
import ma.youcode.affiliatelink.affiliate.repository.ParticipationRepository;
import ma.youcode.affiliatelink.affiliate.service.ParticipationService;
import ma.youcode.affiliatelink.offer.api.OfferApi;
import ma.youcode.affiliatelink.profile.api.ProfileApi;
import ma.youcode.affiliatelink.profile.api.PublisherAccess;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ParticipationServiceImpl implements ParticipationService {

    private final ParticipationRepository participationRepository;
    private final ProfileApi profileApi;
    private final OfferApi offerApi;
    private final ParticipationMapper participationMapper;

    private static final SecureRandom RANDOM = new SecureRandom();

    @Override
    public ParticipationResponse joinCampaign(Long campaignId, String email) {

        // 1. Verifier le publisher connecte
        PublisherAccess publisher = profileApi.findPublisherByEmail(email)
                .orElseThrow(() -> new PublisherNotActiveException("Le publisher n'est pas actif."));

        if (!publisher.active()) {
            throw new PublisherNotActiveException("Le publisher n'est pas actif.");
        }

        // 2. Verifier la campagne
        var campaign = offerApi.getCampaignAvailability(campaignId);

        if (!campaign.exists() || !campaign.active()) {
            throw new CampaignNotAvailableException("La campagne n'existe pas ou n'est pas active.");
        }

        // 3. Verifier la participation existante
        if (participationRepository.existsByPublisherIdAndCampaignId(publisher.publisherId(), campaignId)) {
            throw new ParticipationAlreadyExistsException("Le publisher participe dejà à cette campagne.");
        }

        // 4. Generer le code d'affiliation
        String linkCode = generateLinkCode();

        // 5. Creer et sauvegarder
        Participation participation = new Participation(publisher.publisherId(), campaignId, linkCode);

        Participation saved = participationRepository.save(participation);

        return participationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ParticipationResponse> getMyParticipations(String email) {

        PublisherAccess publisher = getActivePublisher(email);

        return participationRepository
                .findAllByPublisherId(publisher.publisherId())
                .stream()
                .map(participationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ParticipationResponse getParticipation(Long id, String email) {

        PublisherAccess publisher = getActivePublisher(email);

        Participation participation = participationRepository
                .findByIdAndPublisherId(id, publisher.publisherId())
                .orElseThrow(() -> new ParticipationNotFoundException("Participation introuvable."));

        return participationMapper.toResponse(participation);
    }

    @Override
    public void deactivateParticipation(Long id, String email) {

        PublisherAccess publisher = getActivePublisher(email);

        Participation participation = participationRepository
                .findByIdAndPublisherId(id, publisher.publisherId())
                .orElseThrow(() -> new ParticipationNotFoundException("Participation introuvable."));

        participation.deactivate();

        participationRepository.save(participation);
    }

    private PublisherAccess getActivePublisher(String email) {

        PublisherAccess publisher = profileApi.findPublisherByEmail(email)
                .orElseThrow(() -> new PublisherNotActiveException("Le publisher n'est pas actif."));

        if (!publisher.active()) {
            throw new PublisherNotActiveException("Le publisher n'est pas actif.");
        }

        return publisher;
    }

    private String generateLinkCode() {

        byte[] bytes = new byte[12];

        String code;

        do {
            RANDOM.nextBytes(bytes);
            code = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        } while (participationRepository
                .existsByPublisherIdAndCampaignId(null, null) && code.isBlank());

        return code;
    }

    @Override
    @Transactional
    public void deactivateByCampaignId(Long campaignId) {

        List<Participation> participations = participationRepository.findAllByCampaignIdAndActiveTrue(campaignId);

        participations.forEach(Participation::deactivate);

        participationRepository.saveAll(participations);
    }
}
