package com.tistory.eclipse4j.pack.core.recommend.service.rag;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.core.vector.persist.entity.OrderBoxRecommendationDocument;
import com.tistory.eclipse4j.pack.process.service.BoxRecommendationRagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * PgVector 기반 RAG 검색 서비스 구현체
 * <p>
 * BoxRecommendationRagService에 위임하여 벡터 검색 수행
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PgVectorRagSearchService implements RagSearchService {

    private final BoxRecommendationRagService boxRecommendationRagService;

    @Value("${app.rag.similarity-threshold:0.85}")
    private double similarityThreshold;

    @Override
    public RagSearchResult searchSimilarOrder(List<SkuCbmEntity> skuCbmEntities) {
        log.debug("RAG 검색 시작 - 상품 수: {}", skuCbmEntities.size());

        Optional<BoxRecommendationRagService.RagSearchResult> searchResult = 
                boxRecommendationRagService.search(skuCbmEntities);

        if (searchResult.isEmpty()) {
            log.debug("RAG 검색 결과 없음");
            return RagSearchResult.notFound();
        }

        BoxRecommendationRagService.RagSearchResult result = searchResult.get();

        // 캐시 히트 기록
        boxRecommendationRagService.recordHit(result.getDocumentId());

        log.info("RAG 검색 성공 - 문서ID: {}, 유사도: {}, 정확매칭: {}",
                result.getDocumentId(),
                result.getSimilarityScore(),
                result.isExactMatch());

        // 배치 정보 변환
        BoxRecommendationResult.BoxDimension boxDimension = convertBoxDimension(result.getBoxDimension());
        List<BoxRecommendationResult.PlacementInfo> placements = convertPlacements(result.getPlacements());

        return RagSearchResult.found(
                result.getSimilarityScore(),
                result.getRecommendedBoxCode(),
                result.getRecommendedBoxName(),
                result.getRecommendedBoxSize(),
                result.getDocumentId(),
                boxDimension,
                placements
        );
    }

    @Override
    public double getSimilarityThreshold() {
        return similarityThreshold;
    }

    /**
     * Entity BoxDimension → DTO BoxDimension 변환
     */
    private BoxRecommendationResult.BoxDimension convertBoxDimension(
            OrderBoxRecommendationDocument.BoxDimension source) {
        if (source == null) {
            return null;
        }
        return BoxRecommendationResult.BoxDimension.builder()
                .width(source.getWidth())
                .length(source.getLength())
                .height(source.getHeight())
                .build();
    }

    /**
     * Entity PlacementInfo 리스트 → DTO PlacementInfo 리스트 변환
     */
    private List<BoxRecommendationResult.PlacementInfo> convertPlacements(
            List<OrderBoxRecommendationDocument.PlacementInfo> sources) {
        if (sources == null || sources.isEmpty()) {
            return Collections.emptyList();
        }
        return sources.stream()
                .map(p -> BoxRecommendationResult.PlacementInfo.builder()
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
}
