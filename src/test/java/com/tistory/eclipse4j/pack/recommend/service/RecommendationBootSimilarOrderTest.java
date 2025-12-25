package com.tistory.eclipse4j.pack.recommend.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * 유사 주문 검색 테스트
 * - 원본 주문 저장 후 유사한 주문으로 검색
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RecommendationBootSimilarOrderTest extends RecommendationBootTestBase {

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
    @DisplayName("원본 주문 저장: A상품 3개")
    void saveOriginalOrder() {
        // given
        List<SkuCbmEntity> order = OrderBuilder.create()
                .addItem(347914L, 3)  // 프라이팬 20cm x 3
                .build(skuCbmService);

        assumeTrue(order.size() == 3, "상품이 DB에 존재해야 합니다");

        logOrderInfo("원본 주문 (A x 3)", order);

        // when
        BoxRecommendationResult result = boxRecommendationFacade.recommend(order);

        // then
        log.info(result.toSummary());
        assertThat(result.isSuccess()).isTrue();

        log.info("원본 주문 저장 완료 - 추천 박스: {}", result.getRecommendedBoxName());
    }

    @Test
    @Order(2)
    @DisplayName("유사 주문 검색: A상품 4개 (수량만 다름)")
    void searchSimilarOrder_differentQuantity() {
        // given: 수량만 다른 주문
        List<SkuCbmEntity> order = OrderBuilder.create()
                .addItem(347914L, 4)  // 프라이팬 20cm x 4 (원본은 3개)
                .build(skuCbmService);

        assumeTrue(order.size() == 4, "상품이 DB에 존재해야 합니다");

        logOrderInfo("유사 주문 (A x 4)", order);

        // when
        BoxRecommendationResult result = boxRecommendationFacade.recommend(order);

        // then
        log.info(result.toSummary());
        assertThat(result.isSuccess()).isTrue();

        log.info("=== 유사 주문 결과 ===");
        log.info("RAG 캐시 히트: {}", result.isRagCacheHit());
        if (result.isRagCacheHit()) {
            log.info("유사도: {}%", result.getSimilarityScore() * 100);
            log.info("(유사한 주문에서 추천 박스 가져옴)");
        } else {
            log.info("(유사도 임계값 미달 → 3D Bin Packing 실행)");
        }
    }
}
