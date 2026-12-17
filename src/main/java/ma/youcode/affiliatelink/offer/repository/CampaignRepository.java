package ma.youcode.affiliatelink.offer.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import ma.youcode.affiliatelink.offer.entity.Campaign;
import ma.youcode.affiliatelink.offer.enums.CampaignStatus;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
    List<Campaign> findByStatus(CampaignStatus status);

    Optional<Campaign> findById(Long id);

    @Query("""
                SELECT c
                FROM Campaign c
                WHERE c.offer.advertiserId = :advertiserId
            """)
    List<Campaign> findAllByAdvertiserId(
            @Param("advertiserId") Long advertiserId);

    List<Campaign> findAllByOfferAdvertiserIdAndStatus(
            Long advertiserId,
            CampaignStatus status);
}
