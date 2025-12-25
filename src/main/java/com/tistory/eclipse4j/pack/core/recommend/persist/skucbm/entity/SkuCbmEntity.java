package com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "sku_cbm",
        comment = "상품 정보",
        indexes = {}
)
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class SkuCbmEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sku_cbm_id", comment = "상품 ID")
    private Long skuCbmId;

    @Column(name = "sku_code", nullable = false, unique = true, length = 45, comment = "상품코드")
    private String skuCode;

    @Column(name = "sku_name", nullable = false, length = 200, comment = "상품 명")
    private String skuName;

    @Column(name = "width", nullable = false, precision = 20, scale = 3, comment = "가로")
    private BigDecimal width;

    @Column(name = "length", nullable = false, precision = 20, scale = 3, comment = "세로")
    private BigDecimal length;

    @Column(name = "height", nullable = false, precision = 20, scale = 3, comment = "높이")
    private BigDecimal height;

    @Column(name = "cbm", nullable = false, comment = "CBM (가로 * 세로 * 높이)")
    private Long cbm;

    @Column(name = "net_weight", nullable = false, comment = "순중량")
    private Long netWeight;

    @Column(name = "gross_weight", nullable = false, comment = "총중량")
    private Long grossWeight;

    @Column(name = "is_fragile", nullable = false, comment = "부서지기 쉬운 상품 여부")
    private Boolean isFragile;

    @Column(name = "is_wettable", nullable = false, comment = "눌리기 쉬운 상품 여부")
    private Boolean isWettable;

    @Column(name = "is_need_refrigerant", nullable = false, comment = "냉매 필요 여부")
    private Boolean isNeedRefrigerant;

    @Column(name = "is_need_cosmetic_packing", nullable = false, comment = "뷰티 포장 필요 여부")
    private Boolean isNeedCosmeticPacking;

    @Column(name = "packing_direction", nullable = false, length = 50, comment = "포장 방향")
    private String packingDirection;

    @Column(name = "image_url", length = 255, comment = "이미지 URL")
    private String imageUrl;

    @Column(name = "created_by", nullable = false, length = 100, comment = "생성자")
    private String createdBy;

    @Column(name = "created_at", nullable = false, comment = "생성일시")
    private LocalDateTime createdAt;

    @Column(name = "updated_by", nullable = false, length = 100, comment = "수정자")
    private String updatedBy;

    @Column(name = "updated_at", nullable = false, comment = "수정일시")
    private LocalDateTime updatedAt;
}