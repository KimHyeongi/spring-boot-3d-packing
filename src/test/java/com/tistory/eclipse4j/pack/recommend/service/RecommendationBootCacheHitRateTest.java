package com.tistory.eclipse4j.pack.recommend.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * 캐시 히트율 시뮬레이션 테스트
 * - 동일 주문 반복 요청 시 캐시 히트율 측정
 */
@Slf4j
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class RecommendationBootCacheHitRateTest extends RecommendationBootTestBase {

    @BeforeAll
    void setUp() {
        cleanData();
    }

    @AfterAll
    void tearDown() {
        cleanData();
    }

    @Test
    @DisplayName("10회 반복 주문 시 캐시 히트율 측정")
    void measureCacheHitRate() {
        // given: 동일 주문 10회 반복
        int totalRequests = 10;
        int cacheHits = 0;

        List<SkuCbmEntity> order = OrderBuilder.create()
                .addItem(347917L, 1)
                .addItem(347916L, 2)
                .build(skuCbmService);

        assumeTrue(order.size() == 3, "상품이 DB에 존재해야 합니다");

        logOrderInfo("반복 주문", order);

        // when: 10회 반복 요청
        for (int i = 1; i <= totalRequests; i++) {
            BoxRecommendationResult result = boxRecommendationFacade.recommend(order);

            if (result.isRagCacheHit()) {
                cacheHits++;
                log.info("요청 #{}: 캐시 히트 ✅", i);
            } else {
                log.info("요청 #{}: 캐시 미스 (3D Bin Packing 실행)", i);
            }
        }

        // then
        double hitRate = (double) cacheHits / totalRequests * 100;

        log.info("=== 캐시 히트율 측정 결과 ===");
        log.info("총 요청: {}", totalRequests);
        log.info("캐시 히트: {}", cacheHits);
        log.info("캐시 미스: {}", totalRequests - cacheHits);
        log.info("캐시 히트율: {}%", hitRate);

        // 첫 번째 요청만 미스, 나머지 9회는 히트여야 함
        assertThat(cacheHits).isGreaterThanOrEqualTo(totalRequests - 1);
    }
}
