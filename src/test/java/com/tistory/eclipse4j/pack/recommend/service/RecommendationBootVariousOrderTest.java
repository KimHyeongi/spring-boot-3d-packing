package com.tistory.eclipse4j.pack.recommend.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * 다양한 주문 시나리오 테스트
 * - 단일 상품 / 복수 상품
 * - 다양한 수량
 */
@Slf4j
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RecommendationBootVariousOrderTest extends RecommendationBootTestBase {

    @Test
    @Order(1)
    @DisplayName("단일 상품 1개 주문")
    void singleProduct_quantity1() {
        // given
        List<SkuCbmEntity> order = OrderBuilder.create()
                .addItem(347915L, 1)  // 프라이팬 24cm x 1
                .build(skuCbmService);

        assumeTrue(!order.isEmpty(), "상품이 DB에 존재해야 합니다");

        logOrderInfo("단일 상품 1개", order);

        // when
        BoxRecommendationResult result = boxRecommendationFacade.recommend(order);

        // then
        log.info(result.toSummary());
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    @Order(2)
    @DisplayName("단일 상품 5개 주문")
    void singleProduct_quantity5() {
        // given
        List<SkuCbmEntity> order = OrderBuilder.create()
                .addItem(347915L, 5)  // 프라이팬 24cm x 5
                .build(skuCbmService);

        assumeTrue(order.size() == 5, "상품이 DB에 존재해야 합니다");

        logOrderInfo("단일 상품 5개", order);

        // when
        BoxRecommendationResult result = boxRecommendationFacade.recommend(order);

        // then
        log.info(result.toSummary());
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getProducts()).hasSize(5);
    }

    @Test
    @Order(3)
    @DisplayName("복수 상품 다양한 수량 주문")
    void multipleProducts_variousQuantities() {
        // given: 3종류 상품, 각각 다른 수량
        List<SkuCbmEntity> order = OrderBuilder.create()
                .addItem(347917L, 2)  // 프라이팬 30cm x 2
                .addItem(347916L, 1)  // 프라이팬 28cm x 1
                .addItem(347915L, 3)  // 프라이팬 24cm x 3
                .build(skuCbmService);

        assumeTrue(order.size() == 6, "상품이 DB에 존재해야 합니다");

        logOrderInfo("복수 상품 다양한 수량", order);

        // when
        BoxRecommendationResult result = boxRecommendationFacade.recommend(order);

        // then
        log.info(result.toSummary());
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getProducts()).hasSize(6);
    }

    @Test
    @Order(4)
    @DisplayName("대량 주문 - 동일 상품 10개")
    void bulkOrder_sameProduct_10() {
        // given
        List<SkuCbmEntity> order = OrderBuilder.create()
                .addItem(347913L, 10)  // 테스트상품 x 10
                .build(skuCbmService);

        assumeTrue(order.size() == 10, "상품 ID 347913이 DB에 존재해야 합니다");

        logOrderInfo("대량 주문 (10개)", order);

        // when
        BoxRecommendationResult result = boxRecommendationFacade.recommend(order);

        // then
        log.info(result.toSummary());
        assertThat(result.isSuccess()).isTrue();
    }
}
