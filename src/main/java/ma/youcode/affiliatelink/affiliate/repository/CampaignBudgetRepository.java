package ma.youcode.affiliatelink.affiliate.repository;

import jakarta.persistence.LockModeType;
import ma.youcode.affiliatelink.affiliate.entity.CampaignBudget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CampaignBudgetRepository
        extends JpaRepository<CampaignBudget, Long> {

    Optional<CampaignBudget> findByCampaignId(Long campaignId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT b
                FROM CampaignBudget b
                WHERE b.campaignId = :campaignId
            """)
    Optional<CampaignBudget> findByCampaignIdForUpdate(@Param("campaignId") Long campaignId);
}
