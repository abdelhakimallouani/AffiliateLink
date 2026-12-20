package ma.youcode.affiliatelink.integration;

import ma.youcode.affiliatelink.offer.dto.CreateOfferRequest;
import ma.youcode.affiliatelink.offer.dto.OfferResponse;
import ma.youcode.affiliatelink.offer.enums.Niche;
import ma.youcode.affiliatelink.offer.repository.OfferRepository;
import ma.youcode.affiliatelink.offer.service.OfferService;

import ma.youcode.affiliatelink.profile.dto.CreateAdvertiserRequest;
import ma.youcode.affiliatelink.profile.dto.UpdateProfileStatusRequest;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.service.AdminProfileService;
import ma.youcode.affiliatelink.profile.service.AdvertiserService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ProfileOfferIntegrationTest extends AbstractIntegrationTest {

        @Autowired
        private AdvertiserService advertiserService;

        @Autowired
        private PasswordEncoder passwordEncoder;
        @Autowired
        private AdminProfileService adminProfileService;

        @Autowired
        private OfferService offerService;

        @Autowired
        private OfferRepository offerRepository;

        @Test
        @Transactional
        void shouldCreateOfferForExistingAdvertiser() {

                // ARRANGE

                CreateAdvertiserRequest advertiserRequest = new CreateAdvertiserRequest(
                                "advertiser@test.com",
                                "Test Company",
                                "Technology",
                                "https://company.com");

                // ACT 1: Create Advertiser

                AdvertiserResponse advertiser = advertiserService.registerAdvertiser(
                                new CreateAdvertiserRequest(
                                                "advertiser@test.com",
                                                "Test Company",
                                                "Technology",
                                                "https://company.com"),
                                passwordEncoder.encode("TestPassword123!"));
                adminProfileService.updateProfileStatus(advertiser.id(),
                                new UpdateProfileStatusRequest(ProfileStatus.ACTIVE));

                // ACT 2: Create Offer

                CreateOfferRequest offerRequest = new CreateOfferRequest(
                                advertiser.id(),
                                "Java Spring Boot Course",
                                "Learn Spring Boot development",
                                "https://example.com/course",
                                Niche.TECH,
                                Set.of("Java", "Spring Boot"));

                OfferResponse offer = offerService.craeteOffer(offerRequest);

                // ASSERT

                assertThat(advertiser).isNotNull();
                assertThat(offer).isNotNull();

                assertThat(offer.id()).isNotNull();

                assertThat(offerRepository.findById(offer.id()))
                                .isPresent();

                assertThat(offer.advertiserId())
                                .isEqualTo(advertiser.id());
        }
}
