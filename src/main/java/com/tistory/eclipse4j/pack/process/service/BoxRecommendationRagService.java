package com.tistory.eclipse4j.pack.process.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.core.vector.persist.entity.OrderBoxRecommendationDocument;
import com.tistory.eclipse4j.pack.core.vector.persist.service.OrderBoxRecommendationService;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 박스 추천 RAG 서비스
 * <p>
 * 책임: RAG 기반 박스 추천 검색 및 저장
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(transactionManager = "vectorTransactionManager")
public class BoxRecommendationRagService {

    private final VectorStore vectorStore;
    private final OrderBoxRecommendationService orderBoxRecommendationService;
    private final OrderItemToContentEmbeddingBuilder embeddingBuilder;

    @Value("${app.rag.similarity-threshold:0.85}")
    private double similarityThreshold;

    @Value("${app.rag.top-k:1}")
    private int topK;

    /**
     * 유사한 주문 검색
     * <p>
     * 정확히 일치하는 SKU+수량 조합만 캐시로 사용합니다.
     * (유사도 검색은 배치 정보가 맞지 않아 사용하지 않음)
     *
     * @param skuCbmEntities 검색할 상품 목록
     * @return 검색 결과 (Optional)
     */
    @Transactional(readOnly = true, transactionManager = "vectorTransactionManager")
    public Optional<RagSearchResult> search(List<SkuCbmEntity> skuCbmEntities) {
        // 정확히 일치하는 해시 검색만 사용 (SKU 코드 + 수량 조합이 완전히 동일해야 함)
        String skuCodesHash = embeddingBuilder.generateSkuCodesHash(skuCbmEntities);
        log.debug("SKU 해시 검색: {}", skuCodesHash);
        
        Optional<OrderBoxRecommendationDocument> exactMatch = orderBoxRecommendationService.findBySkuCodesHash(skuCodesHash);

        if (exactMatch.isPresent()) {
            OrderBoxRecommendationDocument doc = exactMatch.get();
            log.info("정확히 일치하는 캐시 발견 - ID: {}, SKU: {}", doc.getDocumentId(), doc.getSkuCodes());

            return Optional.of(RagSearchResult.builder()
                    .documentId(doc.getDocumentId())
                    .similarityScore(1.0)
                    .exactMatch(true)
                    .recommendedBoxCode(doc.getRecommendedBoxCode())
                    .recommendedBoxName(doc.getRecommendedBoxName())
                    .recommendedBoxSize(doc.getRecommendedBoxSize())
                    .boxDimension(doc.getBoxDimension())
                    .placements(doc.getPlacements())
                    .build());
        }

        log.debug("정확히 일치하는 캐시 없음 - 3D Bin Packing 실행 필요");
        return Optional.empty();
    }

    /**
     * 박스 추천 결과 저장
     *
     * @param skuCbmEntities 상품 목록
     * @param result         추천 결과
     * @return 저장된 문서 ID
     */
    public String store(List<SkuCbmEntity> skuCbmEntities, BoxRecommendationResult result) {
        String documentId = UUID.randomUUID().toString();
        String embeddingContent = embeddingBuilder.buildEmbeddingContent(skuCbmEntities);
        String skuCodesHash = embeddingBuilder.generateSkuCodesHash(skuCbmEntities);

        try {
            // BoxDimension 변환
            OrderBoxRecommendationDocument.BoxDimension boxDimension = null;
            if (result.getBoxDimension() != null) {
                boxDimension = OrderBoxRecommendationDocument.BoxDimension.builder()
                        .width(result.getBoxDimension().getWidth())
                        .length(result.getBoxDimension().getLength())
                        .height(result.getBoxDimension().getHeight())
                        .build();
            }

            // Placements 변환
            List<OrderBoxRecommendationDocument.PlacementInfo> placements = null;
            if (result.getPlacements() != null && !result.getPlacements().isEmpty()) {
                placements = result.getPlacements().stream()
                        .map(p -> OrderBoxRecommendationDocument.PlacementInfo.builder()
                                .skuCode(p.getSkuCode())
                                .skuName(p.getSkuName())
                                .x(p.getX())
                                .y(p.getY())
                                .z(p.getZ())
                                .width(p.getWidth())
                                .length(p.getLength())
                                .height(p.getHeight())
                                .build())
                        .toList();
            }

            // 1. 메타데이터 엔티티 저장
            OrderBoxRecommendationDocument entity = OrderBoxRecommendationDocument.builder()
                    .documentId(documentId)
                    .skuCodesHash(skuCodesHash)
                    .skuCodes(embeddingBuilder.extractSortedSkuCodes(skuCbmEntities))
                    .skuQuantities(embeddingBuilder.extractSkuQuantities(skuCbmEntities))
                    .totalItemCount(skuCbmEntities.size())
                    .totalCbm(embeddingBuilder.calculateTotalCbm(skuCbmEntities))
                    .recommendedBoxCode(embeddingBuilder.extractBoxCode(result.getRecommendedBoxName()))
                    .recommendedBoxName(result.getRecommendedBoxName())
                    .recommendedBoxSize(result.getRecommendedBoxSize())
                    .embeddingContent(embeddingContent)
                    .boxDimension(boxDimension)
                    .placements(placements)
                    .createdAt(LocalDateTime.now())
                    .hitCount(0)
                    .build();

            orderBoxRecommendationService.save(entity);

            // 2. 벡터 스토어에 저장
            Map<String, Object> metadata = new HashMap<>();
            metadata.put("documentId", documentId);
            metadata.put("recommendedBoxCode", entity.getRecommendedBoxCode());
            metadata.put("recommendedBoxName", entity.getRecommendedBoxName());
            metadata.put("recommendedBoxSize", entity.getRecommendedBoxSize());

            Document vectorDocument = new Document(documentId, embeddingContent, metadata);
            vectorStore.add(List.of(vectorDocument));

            log.info("벡터 문서 저장 완료 - ID: {}, 상품수: {}, 박스: {}",
                    documentId, skuCbmEntities.size(), result.getRecommendedBoxName());

            return documentId;

        } catch (Exception e) {
            log.error("벡터 저장 중 오류 발생 - ID: {}", documentId, e);
            throw new RuntimeException("벡터 저장 실패", e);
        }
    }

    /**
     * 히트 카운트 증가
     */
    public void recordHit(String documentId) {
        orderBoxRecommendationService.incrementHitCount(documentId, LocalDateTime.now());
    }

    private double extractScore(Document document) {
        Object score = document.getMetadata().get("score");
        if (score instanceof Number) {
            return ((Number) score).doubleValue();
        }
        return similarityThreshold;
    }

    /**
     * RAG 검색 결과 DTO
     */
    @Builder
    @Getter
    public static class RagSearchResult {
        private final String documentId;
        private final double similarityScore;
        private final boolean exactMatch;
        private final String recommendedBoxCode;
        private final String recommendedBoxName;
        private final String recommendedBoxSize;
        private final OrderBoxRecommendationDocument.BoxDimension boxDimension;
        private final List<OrderBoxRecommendationDocument.PlacementInfo> placements;
    }
}
