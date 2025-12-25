package com.tistory.eclipse4j.pack.core.vector.persist.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

/**
 * 주문-박스 추천 벡터 문서 엔티티
 * <p>
 * Spring AI의 PgVectorStore와 별도로 메타데이터 관리용 엔티티
 */
@Entity
@Table(name = "order_box_recommendation", indexes = {
        @Index(name = "idx_order_box_rec_01", columnList = "sku_codes_hash"),
        @Index(name = "idx_order_box_rec_02", columnList = "recommended_box_code"),
        @Index(name = "idx_order_box_rec_03", columnList = "created_at")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class OrderBoxRecommendationDocument {

    @Id
    @Column(name = "document_id", length = 36)
    private String documentId;

    /**
     * SKU 코드 목록 해시 (빠른 조회용)
     */
    @Column(name = "sku_codes_hash", nullable = false, length = 64)
    private String skuCodesHash;

    /**
     * SKU 코드 목록 (정렬된 상태, 콤마 구분)
     */
    @Column(name = "sku_codes", nullable = false, length = 2000)
    private String skuCodes;

    /**
     * SKU별 수량 (JSON 형태)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "sku_quantities", columnDefinition = "jsonb")
    private Map<String, Integer> skuQuantities;

    /**
     * 총 상품 수
     */
    @Column(name = "total_item_count", nullable = false)
    private Integer totalItemCount;

    /**
     * 총 CBM
     */
    @Column(name = "total_cbm", nullable = false)
    private Long totalCbm;

    /**
     * 추천된 박스 코드
     */
    @Column(name = "recommended_box_code", nullable = false, length = 45)
    private String recommendedBoxCode;

    /**
     * 추천된 박스 이름
     */
    @Column(name = "recommended_box_name", nullable = false, length = 100)
    private String recommendedBoxName;

    /**
     * 추천된 박스 크기
     */
    @Column(name = "recommended_box_size", length = 50)
    private String recommendedBoxSize;

    /**
     * 임베딩용 원본 컨텐츠
     */
    @Column(name = "embedding_content", nullable = false, columnDefinition = "TEXT")
    private String embeddingContent;

    /**
     * 생성일시
     */
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    /**
     * 마지막 히트 일시
     */
    @Column(name = "last_hit_at")
    private LocalDateTime lastHitAt;

    /**
     * 히트 카운트
     */
    @Column(name = "hit_count", nullable = false)
    @Builder.Default
    private Integer hitCount = 0;

    /**
     * 박스 내부 크기 (JSON)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "box_dimension", columnDefinition = "jsonb")
    private BoxDimension boxDimension;

    /**
     * 아이템 배치 정보 (JSON Array)
     */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "placements", columnDefinition = "jsonb")
    private List<PlacementInfo> placements;

    /**
     * 캐시 히트 기록
     */
    public void recordHit() {
        this.lastHitAt = LocalDateTime.now();
        this.hitCount++;
    }

    /**
     * 박스 내부 크기 DTO
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class BoxDimension {
        private int width;
        private int length;
        private int height;
    }

    /**
     * 아이템 배치 정보 DTO
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class PlacementInfo {
        private String skuCode;
        private String skuName;
        private int x;
        private int y;
        private int z;
        private int width;
        private int length;
        private int height;
    }
}
