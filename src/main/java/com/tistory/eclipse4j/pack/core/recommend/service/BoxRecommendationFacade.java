package com.tistory.eclipse4j.pack.core.recommend.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.core.recommend.service.rag.RagSearchResult;
import com.tistory.eclipse4j.pack.core.recommend.service.rag.RagSearchService;
import com.tistory.eclipse4j.pack.core.recommend.service.rag.RagStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 박스 추천 퍼사드
 * <p>
 * 책임: RAG 기반 유사 주문 검색과 3D Bin Packing을 조합하여 최적의 박스를 추천
 * 포장재 추천 비즈니스 핵심 클래스.
 * <p>
 * 흐름:
 * 1. RAG에서 유사한 상품 조합의 기존 추천 결과 검색
 * 2. 유사 결과가 있으면 캐시된 추천 결과 반환
 * 3. 없으면 3D Bin Packing으로 새로 계산 후 RAG에 저장
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BoxRecommendationFacade {

    private final RagSearchService ragSearchService;
    private final RagStorageService ragStorageService;
    private final BoxRecommendationService boxRecommendationService;

    /**
     * 상품 목록을 받아 최적의 박스를 추천
     * 1. 벡터 검색 (RAG)
     * 2. 결과 있으면 → 캐시된 결과 반환
     * 3. 결과 없으면 → 3D Bin Packing 수행
     * 4. 3D Packing 성공 시 → RAG에 저장
     * 5. 결과 반환
     * @param skuCbmEntities 주문에 포함된 상품 목록
     * @return 박스 추천 결과
     */
    public BoxRecommendationResult recommend(List<SkuCbmEntity> skuCbmEntities) {
        if (skuCbmEntities == null || skuCbmEntities.isEmpty()) {
            log.warn("추천할 상품이 없습니다.");
            return BoxRecommendationResult.builder()
                    .success(false)
                    .failReason("추천할 상품이 없습니다.")
                    .build();
        }

        log.info("박스 추천 시작 - 상품 수: {}", skuCbmEntities.size());

        // 1. RAG에서 유사한 주문 검색
        RagSearchResult ragResult = ragSearchService.searchSimilarOrder(skuCbmEntities);

        if (ragResult.isFound()) {
            log.info("RAG 캐시 히트 - 유사도: {}, 추천 박스: {}",
                    ragResult.getSimilarityScore(),
                    ragResult.getRecommendedBoxCode());

            return buildResultFromRag(skuCbmEntities, ragResult);
        }

        // 2. RAG에서 찾지 못한 경우 3D Bin Packing 실행
        log.info("RAG 캐시 미스 - 3D Bin Packing 실행");
        BoxRecommendationResult packingResult = boxRecommendationService.recommend(skuCbmEntities);

        // 3. 성공한 경우 RAG에 저장
        if (packingResult.isSuccess()) {
            ragStorageService.store(skuCbmEntities, packingResult);
            log.info("RAG 저장 완료 - 추천 박스: {}", packingResult.getRecommendedBoxName());
        }

        return packingResult;
    }

    /**
     * RAG 검색 결과를 BoxRecommendationResult로 변환
     */
    private BoxRecommendationResult buildResultFromRag(List<SkuCbmEntity> skuCbmEntities,
                                                        RagSearchResult ragResult) {
        return BoxRecommendationResult.builder()
                .success(true)
                .recommendedBoxName(ragResult.getRecommendedBoxName())
                .recommendedBoxSize(ragResult.getRecommendedBoxSize())
                .products(convertToProductInfos(skuCbmEntities))
                .ragCacheHit(true)
                .similarityScore(ragResult.getSimilarityScore())
                .boxDimension(ragResult.getBoxDimension())
                .placements(ragResult.getPlacements())
                .build();
    }

    /**
     * SkuCbmEntity 리스트를 ProductInfo 리스트로 변환
     */
    private List<BoxRecommendationResult.ProductInfo> convertToProductInfos(List<SkuCbmEntity> skuCbmEntities) {
        return skuCbmEntities.stream()
                .map(entity -> BoxRecommendationResult.ProductInfo.builder()
                        .skuCode(entity.getSkuCode())
                        .skuName(entity.getSkuName())
                        .size(String.format("%dx%dx%dmm",
                                entity.getWidth().intValue(),
                                entity.getLength().intValue(),
                                entity.getHeight().intValue()))
                        .weight(entity.getGrossWeight().intValue())
                        .build())
                .toList();
    }
}
