package com.tistory.eclipse4j.pack.recommend.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * 신규 주문 플로우 테스트
 * - RAG 미스 → 3D Bin Packing 실행 → RAG 저장
 * - 동일 주문 재요청 → RAG 히트 → 캐시된 결과 반환
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RecommendationBootNewOrderFlowTest extends RecommendationBootTestBase {

    @BeforeAll
    void setUp() {
        cleanData();
    }

    @AfterAll
    void tearDown() {
        cleanData();
    }

    @Test
    @Order(1)
    @DisplayName("신규 주문: RAG 미스 → 3D Bin Packing 실행 → RAG 저장")
    void newOrder_ragMiss_binPackingExecuted() {
        // given: 신규 주문 (RAG에 없는 조합)
        List<SkuCbmEntity> order = OrderBuilder.create()
                .addItem(347917L, 1)  // 프라이팬 30cm x 1
                .addItem(347916L, 1)  // 프라이팬 28cm x 1
                .build(skuCbmService);

        assumeTrue(!order.isEmpty(), "상품이 DB에 존재해야 합니다");

        logOrderInfo("신규 주문", order);

        // when: 박스 추천 요청
        BoxRecommendationResult result = boxRecommendationFacade.recommend(order);

        // then
        log.info(result.toSummary());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.isRagCacheHit()).isFalse();  // RAG 미스
        assertThat(result.getRecommendedBoxName()).isNotEmpty();
        assertThat(result.getRecommendedBoxSize()).isNotEmpty();

        log.info("=== 결과 ===");
        log.info("RAG 캐시 히트: {}", result.isRagCacheHit());
        log.info("추천 박스: {}", result.getRecommendedBoxName());
        log.info("박스 크기: {}", result.getRecommendedBoxSize());
        log.info("(3D Bin Packing 실행됨)");
    }

    @Test
    @Order(2)
    @DisplayName("동일 주문 재요청: RAG 히트 → 캐시된 결과 반환")
    void repeatOrder_ragHit_cacheReturned() {
        // given: 위 테스트와 동일한 주문
        List<SkuCbmEntity> order = OrderBuilder.create()
                .addItem(347917L, 1)  // 프라이팬 30cm x 1
                .addItem(347916L, 1)  // 프라이팬 28cm x 1
                .build(skuCbmService);

        assumeTrue(!order.isEmpty(), "상품이 DB에 존재해야 합니다");

        logOrderInfo("동일 주문 재요청", order);

        // when: 동일 주문으로 다시 요청
        BoxRecommendationResult result = boxRecommendationFacade.recommend(order);

        // then
        log.info(result.toSummary());

        assertThat(result.isSuccess()).isTrue();
        assertThat(result.isRagCacheHit()).isTrue();  // RAG 히트!
        assertThat(result.getSimilarityScore()).isGreaterThanOrEqualTo(0.85);  // 임계값 이상

        log.info("=== 결과 ===");
        log.info("RAG 캐시 히트: {} ✅", result.isRagCacheHit());
        log.info("유사도: {}%", result.getSimilarityScore() * 100);
        log.info("추천 박스: {}", result.getRecommendedBoxName());
        log.info("(3D Bin Packing 생략됨!)");
    }
}
