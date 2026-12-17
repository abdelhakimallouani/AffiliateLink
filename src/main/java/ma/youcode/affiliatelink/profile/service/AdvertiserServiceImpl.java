package ma.youcode.affiliatelink.profile.service;

import java.util.List;

import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import ma.youcode.affiliatelink.common.exception.EmailAlreadyUsedException;
import ma.youcode.affiliatelink.common.exception.ResourceNotFoundException;
import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.dto.CreateAdvertiserRequest;
import ma.youcode.affiliatelink.profile.entity.Advertiser;
import ma.youcode.affiliatelink.profile.entity.Profile;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.event.AdvertiserSuspended;
import ma.youcode.affiliatelink.profile.repository.AdvertiserRepository;
import ma.youcode.affiliatelink.profile.repository.ProfileRepository;

@Service
@RequiredArgsConstructor
public class AdvertiserServiceImpl implements AdvertiserService {
    private final ProfileRepository profileRepository;
    private final AdvertiserRepository advertiserRepository;
    private final ApplicationEventPublisher eventPublisher;

    // public AdvertiserServiceImpl(ProfileRepository profileRepository, AdvertiserRepository advertiserRepository) {
    //     this.profileRepository = profileRepository;
    //     this.advertiserRepository = advertiserRepository;
    // }

    @Override
    @Transactional
    public AdvertiserResponse createAdvertiser(CreateAdvertiserRequest req) {
        String email = req.email().trim().toLowerCase();

        if (profileRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyUsedException(email);
        }

        Advertiser advertiser = new Advertiser(email, req.companyName(), req.sector().trim(), req.website().trim());

        try {
            Advertiser adv = advertiserRepository.save(advertiser);

            AdvertiserResponse advRespense = new AdvertiserResponse(adv.getId(), adv.getEmail(), adv.getStatus(),
                    adv.getCompanyName(), adv.getSector(), adv.getWebsite());
            return advRespense;
        } catch (Exception e) {
            throw new EmailAlreadyUsedException(email);
        }
    }

    @Override
    public List<AdvertiserResponse> showAdvertiser() {
        List<AdvertiserResponse> advertisers = advertiserRepository.findAll().stream()
                .map(a -> new AdvertiserResponse(a.getId(), a.getEmail(), a.getStatus(), a.getCompanyName(),
                        a.getSector(), a.getWebsite()))
                .toList();

        return advertisers;
    }

    @Override
    public AdvertiserResponse findAdvertiser(Long advId) {
        if (advId == null) {
            throw new ResourceNotFoundException("Advertiser introuvable avec l'id : " + advId);
        }

        Advertiser advResponse = advertiserRepository.findById(advId).orElseThrow();
        return new AdvertiserResponse(advResponse.getId(), advResponse.getEmail(), advResponse.getStatus(),
                advResponse.getCompanyName(), advResponse.getSector(), advResponse.getWebsite());
    }

    @Override
    @Transactional
    public AdvertiserResponse registerAdvertiser(CreateAdvertiserRequest req, String passwordHash) {

        String email = req.email().trim().toLowerCase();

        if (profileRepository.existsByEmailIgnoreCase(email)) {
            throw new EmailAlreadyUsedException(email);
        }

        Advertiser advertiser = new Advertiser(email, passwordHash, req.companyName().trim(), req.sector().trim(),
                req.website().trim());

        Advertiser saved = advertiserRepository.save(advertiser);

        return new AdvertiserResponse(saved.getId(), saved.getEmail(), saved.getStatus(), saved.getCompanyName(),
                saved.getSector(), saved.getWebsite());
    }

    @Transactional
    public void suspendAdvertiser(Long advertiserId) {

        Profile profile = profileRepository.findById(advertiserId)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

        // eviter de suspendre deux fois le même profil
        if (profile.getStatus() == ProfileStatus.SUSPENDED) {
            return;
        }

        // La methode suspend() est heritee de Profile
        profile.suspend();

        // Publier l'evenement uniquement si le profil est un Advertiser
        if (profile instanceof Advertiser advertiser) {
            eventPublisher.publishEvent(new AdvertiserSuspended(advertiser.getId()));
        }
    }

}
