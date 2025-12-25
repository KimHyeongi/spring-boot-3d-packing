package com.tistory.eclipse4j.pack.recommend.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 엣지 케이스 테스트
 * - 빈 주문
 * - null 주문
 */
@Slf4j
class RecommendationBootEdgeCaseTest extends RecommendationBootTestBase {

    @Test
    @DisplayName("빈 주문 - 실패 반환")
    void emptyOrder_shouldFail() {
        // given
        List<SkuCbmEntity> emptyOrder = new ArrayList<>();

        // when
        BoxRecommendationResult result = boxRecommendationFacade.recommend(emptyOrder);

        // then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailReason()).contains("상품이 없습니다");

        log.info("빈 주문 결과: {}", result.getFailReason());
    }

    @Test
    @DisplayName("null 주문 - 실패 반환")
    void nullOrder_shouldFail() {
        // when
        BoxRecommendationResult result = boxRecommendationFacade.recommend(null);

        // then
        assertThat(result.isSuccess()).isFalse();

        log.info("null 주문 결과: {}", result.getFailReason());
    }
}
