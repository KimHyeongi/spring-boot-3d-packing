package com.tistory.eclipse4j.pack.core.recommend.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Getter
@Builder
@ToString
public class BoxRecommendationResult {

    private final boolean success;
    private final String recommendedBoxName;
    private final String recommendedBoxSize;
    private final List<ProductInfo> products;
    private final String failReason;

    /**
     * RAG 캐시 히트 여부
     */
    @Builder.Default
    private final boolean ragCacheHit = false;

    /**
     * RAG 유사도 점수 (0.0 ~ 1.0)
     */
    @Builder.Default
    private final double similarityScore = 0.0;

    /**
     * 박스 내부 크기 (3D 시각화용)
     */
    private final BoxDimension boxDimension;

    /**
     * 아이템 배치 정보 (3D 시각화용)
     */
    private final List<PlacementInfo> placements;

    @Getter
    @Builder
    @ToString
    public static class ProductInfo {
        private final String skuCode;
        private final String skuName;
        private final String size;
        private final int weight;
    }

    /**
     * 박스 내부 크기
     */
    @Getter
    @Builder
    @ToString
    public static class BoxDimension {
        private final int width;
        private final int length;
        private final int height;
    }

    /**
     * 아이템 배치 정보
     */
    @Getter
    @Builder
    @ToString
    public static class PlacementInfo {
        private final String skuCode;
        private final String skuName;
        /** 배치 좌표 X */
        private final int x;
        /** 배치 좌표 Y */
        private final int y;
        /** 배치 좌표 Z */
        private final int z;
        /** 배치된 너비 (회전 적용됨) */
        private final int width;
        /** 배치된 길이 (회전 적용됨) */
        private final int length;
        /** 배치된 높이 (회전 적용됨) */
        private final int height;
    }

    public String toSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n========== 박스 추천 결과 ==========\n");

        sb.append("\n[입력 상품 목록]\n");

        // 동일 상품 그룹핑 (skuCode 기준)
        Map<String, ProductCount> groupedProducts = new LinkedHashMap<>();
        for (ProductInfo p : products) {
            groupedProducts.compute(p.getSkuCode(), (key, existing) -> {
                if (existing == null) {
                    return new ProductCount(p, 1);
                } else {
                    existing.increment();
                    return existing;
                }
            });
        }

        int index = 1;
        for (ProductCount pc : groupedProducts.values()) {
            ProductInfo p = pc.getProductInfo();
            if (pc.getCount() > 1) {
                sb.append(String.format("  %d. %s (%s) x %dea - 크기: %s, 무게: %dg\n",
                        index++, p.getSkuName(), p.getSkuCode(), pc.getCount(), p.getSize(), p.getWeight()));
            } else {
                sb.append(String.format("  %d. %s (%s) - 크기: %s, 무게: %dg\n",
                        index++, p.getSkuName(), p.getSkuCode(), p.getSize(), p.getWeight()));
            }
        }

        sb.append("\n[추천 결과]\n");
        if (success) {
            sb.append(String.format("  ✅ 추천 박스: %s\n", recommendedBoxName));
            sb.append(String.format("  📦 박스 크기: %s\n", recommendedBoxSize));
            if (ragCacheHit) {
                sb.append(String.format("  🎯 RAG 캐시 히트 (유사도: %.2f%%)\n", similarityScore * 100));
            } else {
                sb.append("  🔧 3D Bin Packing 계산\n");
            }
        } else {
            sb.append(String.format("  ❌ 추천 실패: %s\n", failReason));
        }

        sb.append("\n====================================\n");
        return sb.toString();
    }

    private static class ProductCount {
        private final ProductInfo productInfo;
        private int count;

        ProductCount(ProductInfo productInfo, int count) {
            this.productInfo = productInfo;
            this.count = count;
        }

        void increment() {
            this.count++;
        }

        ProductInfo getProductInfo() {
            return productInfo;
        }

        int getCount() {
            return count;
        }
    }
}
