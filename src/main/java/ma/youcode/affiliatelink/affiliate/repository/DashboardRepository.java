package ma.youcode.affiliatelink.affiliate.repository;

import ma.youcode.affiliatelink.affiliate.entity.Commission;
import ma.youcode.affiliatelink.affiliate.entity.Conversion;
import ma.youcode.affiliatelink.affiliate.entity.Click;
import ma.youcode.affiliatelink.affiliate.enums.CommissionStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.UUID;

@Repository
public interface DashboardRepository extends JpaRepository<Commission, Long> {

    // CLICS - PUBLISHER

    @Query("""
                SELECT COUNT(c)
                FROM Click c
                WHERE c.participation.publisherId = :publisherId
                  AND c.billable = true
            """)
    long countBillableClicksByPublisherId(
            @Param("publisherId") Long publisherId);

    @Query("""
                SELECT COUNT(c)
                FROM Click c
                WHERE c.participation.publisherId = :publisherId
                  AND c.billable = false
            """)
    long countNonBillableClicksByPublisherId(
            @Param("publisherId") Long publisherId);

    // CLICS - PARTICIPATION

    @Query("""
                SELECT COUNT(c)
                FROM Click c
                WHERE c.participation.id = :participationId
                  AND c.billable = true
            """)
    long countBillableClicksByParticipationId(
            @Param("participationId") Long participationId);

    @Query("""
                SELECT COUNT(c)
                FROM Click c
                WHERE c.participation.id = :participationId
                  AND c.billable = false
            """)
    long countNonBillableClicksByParticipationId(
            @Param("participationId") Long participationId);

    // CLICS - CAMPAIGN

    @Query("""
                SELECT COUNT(c)
                FROM Click c
                WHERE c.participation.campaignId = :campaignId
                  AND c.billable = true
            """)
    long countBillableClicksByCampaignId(
            @Param("campaignId") Long campaignId);

    @Query("""
                SELECT COUNT(c)
                FROM Click c
                WHERE c.participation.campaignId = :campaignId
                  AND c.billable = false
            """)
    long countNonBillableClicksByCampaignId(
            @Param("campaignId") Long campaignId);

    // CLICS - ADVERTISER (LIST OF CAMPAIGNS)

    @Query("""
                SELECT COUNT(c)
                FROM Click c
                WHERE c.participation.campaignId IN :campaignIds
                  AND c.billable = true
            """)
    long countBillableClicksByCampaignIds(
            @Param("campaignIds") Collection<Long> campaignIds);

    @Query("""
                SELECT COUNT(c)
                FROM Click c
                WHERE c.participation.campaignId IN :campaignIds
                  AND c.billable = false
            """)
    long countNonBillableClicksByCampaignIds(
            @Param("campaignIds") Collection<Long> campaignIds);

    // CONVERSIONS - PUBLISHER

    @Query("""
                SELECT COUNT(c)
                FROM Conversion c
                WHERE c.click.participation.publisherId = :publisherId
            """)
    long countConversionsByPublisherId(
            @Param("publisherId") Long publisherId);

    // CONVERSIONS - PARTICIPATION

    @Query("""
                SELECT COUNT(c)
                FROM Conversion c
                WHERE c.click.participation.id = :participationId
            """)
    long countConversionsByParticipationId(
            @Param("participationId") Long participationId);

    // CONVERSIONS - CAMPAIGN

    @Query("""
                SELECT COUNT(c)
                FROM Conversion c
                WHERE c.click.participation.campaignId = :campaignId
            """)
    long countConversionsByCampaignId(
            @Param("campaignId") Long campaignId);

    // CONVERSIONS - ADVERTISER

    @Query("""
                SELECT COUNT(c)
                FROM Conversion c
                WHERE c.click.participation.campaignId IN :campaignIds
            """)
    long countConversionsByCampaignIds(
            @Param("campaignIds") Collection<Long> campaignIds);

    // COMMISSIONS - PUBLISHER

    @Query("""
                SELECT COUNT(c)
                FROM Commission c
                LEFT JOIN c.click cl
                LEFT JOIN c.conversion conv
                WHERE (
                    cl.participation.publisherId = :publisherId
                    OR conv.click.participation.publisherId = :publisherId
                )
                AND c.status = :status
            """)
    long countCommissionsByPublisherAndStatus(
            @Param("publisherId") Long publisherId,
            @Param("status") CommissionStatus status);

    @Query("""
                SELECT COALESCE(SUM(c.amount), 0)
                FROM Commission c
                LEFT JOIN c.click cl
                LEFT JOIN c.conversion conv
                WHERE (
                    cl.participation.publisherId = :publisherId
                    OR conv.click.participation.publisherId = :publisherId
                )
                AND c.status = :status
            """)
    BigDecimal sumCommissionsByPublisherAndStatus(
            @Param("publisherId") Long publisherId,
            @Param("status") CommissionStatus status);

    // COMMISSIONS - PARTICIPATION

    @Query("""
                SELECT COALESCE(SUM(c.amount), 0)
                FROM Commission c
                LEFT JOIN c.click cl
                LEFT JOIN c.conversion conv
                WHERE (
                    cl.participation.id = :participationId
                    OR conv.click.participation.id = :participationId
                )
                AND c.status = :status
            """)
    BigDecimal sumCommissionsByParticipationAndStatus(
            @Param("participationId") Long participationId,
            @Param("status") CommissionStatus status);

    // COMMISSIONS - CAMPAIGN

    @Query("""
                SELECT COALESCE(SUM(c.amount), 0)
                FROM Commission c
                WHERE c.campaignId = :campaignId
                  AND c.status = :status
            """)
    BigDecimal sumCommissionsByCampaignAndStatus(
            @Param("campaignId") Long campaignId,
            @Param("status") CommissionStatus status);

    // COMMISSIONS - ADVERTISER

    @Query("""
                SELECT COALESCE(SUM(c.amount), 0)
                FROM Commission c
                WHERE c.campaignId IN :campaignIds
                  AND c.status = :status
            """)
    BigDecimal sumCommissionsByCampaignIdsAndStatus(
            @Param("campaignIds") Collection<Long> campaignIds,
            @Param("status") CommissionStatus status);
}
