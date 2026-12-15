package ma.youcode.affiliatelink.affiliate.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.youcode.affiliatelink.affiliate.enums.CommissionStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_commissions")
@Getter
@Setter 
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Commission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "campaign_id", nullable = false)
    private Long campaignId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conversion_id")
    private Conversion conversion;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "click_id")
    private Click click;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CommissionStatus status;

    @Column(name = "rejection_reason", length = 500)
    private String rejectionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Commission(Long campaignId, Conversion conversion, Click click, BigDecimal amount, CommissionStatus status) {
        this.campaignId = campaignId;
        this.conversion = conversion;
        this.click = click;
        this.amount = amount;
        this.status = status;
        this.createdAt = LocalDateTime.now();
    }
}
