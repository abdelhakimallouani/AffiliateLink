package ma.youcode.affiliatelink.integration;

import ma.youcode.affiliatelink.offer.dto.CreateOfferRequest;
import ma.youcode.affiliatelink.offer.dto.CreateCampaignRequest;
import ma.youcode.affiliatelink.offer.dto.OfferResponse;
import ma.youcode.affiliatelink.offer.dto.CampaignResponse;

import ma.youcode.affiliatelink.offer.enums.Niche;
import ma.youcode.affiliatelink.offer.enums.PayoutModel;

import ma.youcode.affiliatelink.offer.repository.OfferRepository;
import ma.youcode.affiliatelink.offer.repository.CampaignRepository;

import ma.youcode.affiliatelink.offer.service.OfferService;
import ma.youcode.affiliatelink.profile.dto.AdvertiserResponse;
import ma.youcode.affiliatelink.profile.dto.CreateAdvertiserRequest;
import ma.youcode.affiliatelink.profile.dto.UpdateProfileStatusRequest;
import ma.youcode.affiliatelink.profile.enums.ProfileStatus;
import ma.youcode.affiliatelink.profile.service.AdminProfileService;
import ma.youcode.affiliatelink.profile.service.AdvertiserService;
import ma.youcode.affiliatelink.offer.service.CampaignService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class OfferCampaignIntegrationTest extends AbstractIntegrationTest {

        @Autowired
        private OfferService offerService;

        @Autowired
        private AdvertiserService advertiserService;

        @Autowired
        private PasswordEncoder passwordEncoder;

        @Autowired
        private AdminProfileService adminProfileService;

        @Autowired
        private CampaignService campaignService;

        @Autowired
        private OfferRepository offerRepository;

        @Autowired
        private CampaignRepository campaignRepository;

        @Test
        @Transactional
        void shouldCreateCampaignForExistingOffer() {

                // ARRANGE

                // 1. Create Advertiser

                String email = "campaign-" + UUID.randomUUID() + "@test.com";

                AdvertiserResponse advertiser = advertiserService.registerAdvertiser(
                                new CreateAdvertiserRequest(
                                                "advertiser@test.com",
                                                "Test Company",
                                                "Technology",
                                                "https://company.com"),
                                passwordEncoder.encode("TestPassword123!"));
                adminProfileService.updateProfileStatus(advertiser.id(),
                                new UpdateProfileStatusRequest(ProfileStatus.ACTIVE));

                // 2. Create Offer using the real advertiser ID

                CreateOfferRequest offerRequest = new CreateOfferRequest(
                                advertiser.id(),
                                "Spring Boot Offer",
                                "Programming course",
                                "https://example.com",
                                Niche.TECH,
                                Set.of("Java", "Spring"));

                // ACT 1: Create Offer

                OfferResponse offer = offerService.craeteOffer(offerRequest);

                // ACT 2: Create Campaign

                CreateCampaignRequest campaignRequest = new CreateCampaignRequest(
                                "Summer Campaign",
                                LocalDateTime.now().plusDays(1),
                                LocalDateTime.now().plusDays(30),
                                new BigDecimal("1000.00"),
                                PayoutModel.CPC,
                                new BigDecimal("5.00"));

                CampaignResponse campaign = campaignService.createCampaign(
                                offer.id(),
                                campaignRequest);

                // ASSERT

                assertThat(offer).isNotNull();
                assertThat(campaign).isNotNull();

                assertThat(campaign.id()).isNotNull();

                assertThat(campaignRepository.findById(campaign.id()))
                                .isPresent();

                assertThat(campaignRepository.findById(campaign.id()).get()
                                .getOffer().getId())
                                .isEqualTo(offer.id());

                assertThat(offerRepository.findById(offer.id()))
                                .isPresent();
        }
}
