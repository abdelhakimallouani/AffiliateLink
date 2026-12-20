package ma.youcode.affiliatelink.affiliate.repository;

import ma.youcode.affiliatelink.affiliate.entity.Commission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface CommissionRepository extends JpaRepository<Commission, Long> {

    boolean existsByConversion_Id(Long conversionId);

    boolean existsByClick_Id(java.util.UUID clickId);

    Optional<Commission> findByConversion_Id(Long conversionId);

    Optional<Commission> findByClick_Id(java.util.UUID clickId);

    List<Commission> findByCampaignId(Long campaignId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c
        FROM Commission c
        WHERE c.id = :id
    """)
    Optional<Commission> findByIdForUpdate(@Param("id") Long id);
}