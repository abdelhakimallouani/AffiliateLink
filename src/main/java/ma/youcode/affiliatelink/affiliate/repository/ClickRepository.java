package ma.youcode.affiliatelink.affiliate.repository;

import ma.youcode.affiliatelink.affiliate.entity.Click;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface ClickRepository extends JpaRepository<Click, UUID> {

    @Query("""
                SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END
                FROM Click c
                WHERE c.participation.id = :participationId
                  AND c.ipHash = :ipHash
                  AND c.billable = true
                  AND c.createdAt > :since
            """)
    boolean existsRecentBillableClick(
            @Param("participationId") Long participationId,
            @Param("ipHash") String ipHash,
            @Param("since") LocalDateTime since);
}
