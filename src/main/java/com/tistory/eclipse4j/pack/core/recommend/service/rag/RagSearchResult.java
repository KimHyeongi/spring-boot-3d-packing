package com.tistory.eclipse4j.pack.core.recommend.service.rag;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import lombok.Builder;
import lombok.Getter;
import lombok.ToString;

import java.util.List;

/**
 * RAG 검색 결과
 */
@Getter
@Builder
@ToString
public class RagSearchResult {

    /**
     * 유사한 주문을 찾았는지 여부
     */
    private final boolean found;

    /**
     * 유사도 점수 (0.0 ~ 1.0)
     */
    private final double similarityScore;

    /**
     * 추천된 박스 코드
     */
    private final String recommendedBoxCode;

    /**
     * 추천된 박스 이름
     */
    private final String recommendedBoxName;

    /**
     * 추천된 박스 크기 (예: "300x220x160mm")
     */
    private final String recommendedBoxSize;

    /**
     * 원본 문서 ID (벡터 스토어 참조용)
     */
    private final String documentId;

    /**
     * 검색에 사용된 상품 조합 해시
     */
    private final String queryHash;

    /**
     * 박스 내부 크기 (3D 시각화용)
     */
    private final BoxRecommendationResult.BoxDimension boxDimension;

    /**
     * 아이템 배치 정보 (3D 시각화용)
     */
    private final List<BoxRecommendationResult.PlacementInfo> placements;

    /**
     * 검색 결과 없음을 나타내는 정적 팩토리 메서드
     */
    public static RagSearchResult notFound() {
        return RagSearchResult.builder()
                .found(false)
                .similarityScore(0.0)
                .build();
    }

    /**
     * 검색 결과 있음을 나타내는 정적 팩토리 메서드
     */
    public static RagSearchResult found(double similarityScore,
                                         String recommendedBoxCode,
                                         String recommendedBoxName,
                                         String recommendedBoxSize,
                                         String documentId,
                                         BoxRecommendationResult.BoxDimension boxDimension,
                                         List<BoxRecommendationResult.PlacementInfo> placements) {
        return RagSearchResult.builder()
                .found(true)
                .similarityScore(similarityScore)
                .recommendedBoxCode(recommendedBoxCode)
                .recommendedBoxName(recommendedBoxName)
                .recommendedBoxSize(recommendedBoxSize)
                .documentId(documentId)
                .boxDimension(boxDimension)
                .placements(placements)
                .build();
    }
}
