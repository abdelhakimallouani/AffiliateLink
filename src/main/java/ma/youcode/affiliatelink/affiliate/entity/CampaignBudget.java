package ma.youcode.affiliatelink.affiliate.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "affiliate_campaign_budgets")
@Getter
@Setter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CampaignBudget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campaign_id", nullable = false, unique = true)
    private Long campaignId;

    @Column(name = "total_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "committed_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal committedAmount;

    public CampaignBudget(Long campaignId, BigDecimal totalAmount, BigDecimal committedAmount) {
        this.campaignId = campaignId;
        this.totalAmount = totalAmount;
        this.committedAmount = committedAmount;
    }
}
