package ma.youcode.affiliatelink.affiliate.repository;

import ma.youcode.affiliatelink.affiliate.entity.Commission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CommissionRepository extends JpaRepository<Commission, Long> {

    boolean existsByConversion_Id(Long conversionId);

    boolean existsByClick_Id(java.util.UUID clickId);

    Optional<Commission> findByConversion_Id(Long conversionId);

    Optional<Commission> findByClick_Id(java.util.UUID clickId);

    List<Commission> findByCampaignId(Long campaignId);
}
