package com.tistory.eclipse4j.pack.process.service;

import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 주문 임베딩 빌더
 * 책임: SKU 목록을 임베딩용 컨텐츠로 변환하고, 해시를 생성
 */
@Component
public class OrderItemToContentEmbeddingBuilder {

    /**
     * 임베딩용 컨텐츠 생성
     * <p>
     * 형식: ORDER_ITEMS: [SKU:코드 QTY:수량 W:너비 L:길이 H:높이 CBM:cbm] ... TOTAL_CBM:총cbm TOTAL_ITEMS:총개수
     */
    public String buildEmbeddingContent(List<SkuCbmEntity> skuCbmEntities) {
        Map<String, List<SkuCbmEntity>> grouped = skuCbmEntities.stream()
                .collect(Collectors.groupingBy(SkuCbmEntity::getSkuCode));

        StringBuilder sb = new StringBuilder();
        sb.append("ORDER_ITEMS: ");

        grouped.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> {
                    String skuCode = entry.getKey();
                    List<SkuCbmEntity> items = entry.getValue();
                    SkuCbmEntity sample = items.getFirst();
                    int quantity = items.size();

                    sb.append(String.format("[SKU:%s QTY:%d W:%d L:%d H:%d CBM:%d] ",
                            skuCode,
                            quantity,
                            sample.getWidth().intValue(),
                            sample.getLength().intValue(),
                            sample.getHeight().intValue(),
                            sample.getCbm()));
                });

        long totalCbm = calculateTotalCbm(skuCbmEntities);
        sb.append(String.format("TOTAL_CBM:%d TOTAL_ITEMS:%d", totalCbm, skuCbmEntities.size()));

        return sb.toString();
    }

    /**
     * SKU 코드 해시 생성 (정확 매칭용)
     * <p>
     * SKU코드:수량 형태로 정렬 후 SHA-256 해시
     */
    public String generateSkuCodesHash(List<SkuCbmEntity> skuCbmEntities) {
        String normalized = skuCbmEntities.stream()
                .collect(Collectors.groupingBy(SkuCbmEntity::getSkuCode, Collectors.counting()))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .map(e -> e.getKey() + ":" + e.getValue())
                .collect(Collectors.joining(","));

        return sha256(normalized);
    }

    /**
     * 정렬된 SKU 코드 목록 추출
     */
    public String extractSortedSkuCodes(List<SkuCbmEntity> skuCbmEntities) {
        return skuCbmEntities.stream()
                .map(SkuCbmEntity::getSkuCode)
                .distinct()
                .sorted()
                .collect(Collectors.joining(","));
    }

    /**
     * SKU별 수량 맵 추출
     */
    public Map<String, Integer> extractSkuQuantities(List<SkuCbmEntity> skuCbmEntities) {
        return skuCbmEntities.stream()
                .collect(Collectors.groupingBy(
                        SkuCbmEntity::getSkuCode,
                        Collectors.collectingAndThen(Collectors.counting(), Long::intValue)
                ));
    }

    /**
     * 총 CBM 계산
     */
    public long calculateTotalCbm(List<SkuCbmEntity> skuCbmEntities) {
        return skuCbmEntities.stream()
                .mapToLong(SkuCbmEntity::getCbm)
                .sum();
    }

    /**
     * 박스명에서 박스 코드 추출
     */
    public String extractBoxCode(String boxName) {
        if (boxName == null) return "";
        int start = boxName.lastIndexOf("(");
        int end = boxName.lastIndexOf(")");
        if (start > 0 && end > start) {
            return boxName.substring(start + 1, end);
        }
        return boxName;
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not available", e);
        }
    }
}
