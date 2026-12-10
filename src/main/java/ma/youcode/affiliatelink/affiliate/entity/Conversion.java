package ma.youcode.affiliatelink.affiliate.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import ma.youcode.affiliatelink.affiliate.enums.ConversionType;

import java.time.LocalDateTime;

@Entity
@Table(name = "affiliate_conversions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Conversion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "click_id", nullable = false, foreignKey = @ForeignKey(name = "fk_conversion_click"))
    private Click click;

    @Column(name = "advertiser_id", nullable = false)
    private Long advertiserId;

    @Column(name = "order_id", nullable = false, length = 150)
    private String orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ConversionType type;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public Conversion(Click click, Long advertiserId, String orderId, ConversionType type) {
        this.click = click;
        this.advertiserId = advertiserId;
        this.orderId = orderId;
        this.type = type;
        this.createdAt = LocalDateTime.now();
    }
}
