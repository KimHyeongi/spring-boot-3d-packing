package com.tistory.eclipse4j.pack.vector.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.service.SkuCbmService;
import com.tistory.eclipse4j.pack.core.vector.persist.entity.OrderBoxRecommendationDocument;
import com.tistory.eclipse4j.pack.core.vector.persist.repository.OrderBoxRecommendationRepository;
import com.tistory.eclipse4j.pack.process.service.BoxRecommendationRagService;
import com.tistory.eclipse4j.pack.process.service.BoxRecommendationRagService.RagSearchResult;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * BoxRecommendationRagService 통합 테스트
 * <p>
 * 실제 PgVector DB와 LM Studio Embedding 모델을 사용한 테스트
 * <p>
 * 사전 조건:
 * - Docker로 vector-db (PgVector) 실행 중
 * - LM Studio에서 text-embedding-bge-m3 모델 로드 및 서버 실행 중
 * - recommend-db 연결 가능
 */
@Slf4j
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class BoxRecommendationRagServiceBootTest {

    @Autowired
    private BoxRecommendationRagService ragService;

    @Autowired
    private OrderBoxRecommendationRepository repository;

    @Autowired
    private SkuCbmService skuCbmService;

    /**
     * 주문 시뮬레이션을 위한 헬퍼 클래스
     */
    static class OrderBuilder {
        private final List<OrderItem> items = new ArrayList<>();

        static OrderBuilder create() {
            return new OrderBuilder();
        }

        OrderBuilder addItem(Long skuCbmId, int quantity) {
            items.add(new OrderItem(skuCbmId, quantity));
            return this;
        }

        List<SkuCbmEntity> build(SkuCbmService skuCbmService) {
            List<SkuCbmEntity> order = new ArrayList<>();

            for (OrderItem item : items) {
                Optional<SkuCbmEntity> product = skuCbmService.findById(item.skuCbmId);
                if (product.isPresent()) {
                    for (int i = 0; i < item.quantity; i++) {
                        order.add(product.get());
                    }
                } else {
                    log.warn("상품을 찾을 수 없습니다. ID: {}", item.skuCbmId);
                }
            }

            return order;
        }

        record OrderItem(Long skuCbmId, int quantity) {}
    }

    @Nested
    @DisplayName("벡터 저장 테스트")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class StoreTest {

        @Test
        @Order(1)
        @DisplayName("주문A: 상품(ID:347917) 1개 - 벡터 저장")
        void store_orderA_singleProduct() {
            // given
            List<SkuCbmEntity> order = OrderBuilder.create()
                    .addItem(347917L, 1)
                    .build(skuCbmService);

            assumeTrue(!order.isEmpty(), "상품 ID 347917이 DB에 존재해야 합니다");

            logOrderInfo("주문A", order);

            BoxRecommendationResult result = BoxRecommendationResult.builder()
                    .success(true)
                    .recommendedBoxName("(사용)냉장16호 (BXBXBXCH0016)")
                    .recommendedBoxSize("334x239x198mm")
                    .build();

            // when
            String documentId = ragService.store(order, result);

            // then
            assertThat(documentId).isNotNull();
            log.info("저장된 문서 ID: {}", documentId);

            Optional<OrderBoxRecommendationDocument> saved = repository.findById(documentId);
            assertThat(saved).isPresent();
            assertThat(saved.get().getTotalItemCount()).isEqualTo(1);
        }

        @Test
        @Order(2)
        @DisplayName("주문B: 복수 상품 - 벡터 저장")
        void store_orderB_multipleProducts() {
            // given
            List<SkuCbmEntity> order = OrderBuilder.create()
                    .addItem(347917L, 1)
                    .addItem(347916L, 2)
                    .build(skuCbmService);

            assumeTrue(order.size() == 3, "상품이 DB에 존재해야 합니다");

            logOrderInfo("주문B", order);

            BoxRecommendationResult result = BoxRecommendationResult.builder()
                    .success(true)
                    .recommendedBoxName("(사용)냉장25호 (BXBXBXCH0025)")
                    .recommendedBoxSize("384x284x234mm")
                    .build();

            // when
            String documentId = ragService.store(order, result);

            // then
            assertThat(documentId).isNotNull();

            Optional<OrderBoxRecommendationDocument> saved = repository.findById(documentId);
            assertThat(saved).isPresent();
            assertThat(saved.get().getTotalItemCount()).isEqualTo(3);
        }
    }

    @Nested
    @DisplayName("벡터 검색 테스트")
    @TestMethodOrder(MethodOrderer.OrderAnnotation.class)
    class SearchTest {

        @Test
        @Order(1)
        @DisplayName("정확히 동일한 주문 검색 - 해시 정확 매칭")
        void search_exactMatch() {
            // given: 먼저 저장
            List<SkuCbmEntity> order = OrderBuilder.create()
                    .addItem(347914L, 2)
                    .build(skuCbmService);

            assumeTrue(!order.isEmpty(), "상품 ID 347914가 DB에 존재해야 합니다");

            BoxRecommendationResult result = BoxRecommendationResult.builder()
                    .success(true)
                    .recommendedBoxName("(사용)냉장11호 (BXBXBXCH0011)")
                    .recommendedBoxSize("294x274x123mm")
                    .build();

            ragService.store(order, result);

            // when: 동일한 주문으로 검색
            List<SkuCbmEntity> searchOrder = OrderBuilder.create()
                    .addItem(347914L, 2)
                    .build(skuCbmService);

            Optional<RagSearchResult> searchResult = ragService.search(searchOrder);

            // then
            assertThat(searchResult).isPresent();
            assertThat(searchResult.get().isExactMatch()).isTrue();
            assertThat(searchResult.get().getSimilarityScore()).isEqualTo(1.0);

            log.info("정확 매칭 검색 결과: {}", searchResult.get());
        }

        @Test
        @Order(2)
        @DisplayName("수량만 다른 유사 주문 검색")
        void search_similarOrder_differentQuantity() {
            // given: 저장 (상품 3개)
            List<SkuCbmEntity> originalOrder = OrderBuilder.create()
                    .addItem(347913L, 3)
                    .build(skuCbmService);

            assumeTrue(!originalOrder.isEmpty(), "상품 ID 347913이 DB에 존재해야 합니다");

            BoxRecommendationResult result = BoxRecommendationResult.builder()
                    .success(true)
                    .recommendedBoxName("(사용)냉장16호 (BXBXBXCH0016)")
                    .recommendedBoxSize("334x239x198mm")
                    .build();

            ragService.store(originalOrder, result);

            // when: 수량만 다른 주문으로 검색 (4개)
            List<SkuCbmEntity> searchOrder = OrderBuilder.create()
                    .addItem(347913L, 4)
                    .build(skuCbmService);

            Optional<RagSearchResult> searchResult = ragService.search(searchOrder);

            // then
            log.info("유사 매칭 검색 결과: {}", searchResult.orElse(null));

            if (searchResult.isPresent()) {
                assertThat(searchResult.get().isExactMatch()).isFalse();
                log.info("유사도: {}%", searchResult.get().getSimilarityScore() * 100);
            } else {
                log.info("유사도 임계값(85%) 미달로 검색 결과 없음");
            }
        }
    }

    @Nested
    @DisplayName("히트 카운트 테스트")
    class HitCountTest {

        @Test
        @DisplayName("검색 시 히트 카운트 증가")
        void recordHit_incrementsCount() {
            // given
            List<SkuCbmEntity> order = OrderBuilder.create()
                    .addItem(347912L, 1)
                    .build(skuCbmService);

            assumeTrue(!order.isEmpty(), "상품 ID 347912가 DB에 존재해야 합니다");

            BoxRecommendationResult result = BoxRecommendationResult.builder()
                    .success(true)
                    .recommendedBoxName("(사용)냉장7호 (BXBXBXCH0007)")
                    .recommendedBoxSize("258x168x156mm")
                    .build();

            String documentId = ragService.store(order, result);

            // 초기 히트 카운트 확인
            OrderBoxRecommendationDocument before = repository.findById(documentId).orElseThrow();
            assertThat(before.getHitCount()).isEqualTo(0);

            // when: 히트 기록 3회
            ragService.recordHit(documentId);
            ragService.recordHit(documentId);
            ragService.recordHit(documentId);

            // then
            OrderBoxRecommendationDocument after = repository.findById(documentId).orElseThrow();
            assertThat(after.getHitCount()).isEqualTo(3);
            assertThat(after.getLastHitAt()).isNotNull();

            log.info("히트 카운트: {} -> {}", before.getHitCount(), after.getHitCount());
        }
    }

    // ========== Helper Methods ==========

    private void logOrderInfo(String orderName, List<SkuCbmEntity> order) {
        log.info("========== {} ==========", orderName);
        log.info("총 상품 수: {}", order.size());

        order.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        SkuCbmEntity::getSkuCode,
                        java.util.stream.Collectors.counting()))
                .forEach((skuCode, count) -> {
                    SkuCbmEntity sample = order.stream()
                            .filter(p -> p.getSkuCode().equals(skuCode))
                            .findFirst()
                            .orElseThrow();
                    log.info("  - {} ({}) x {}", sample.getSkuName(), skuCode, count);
                });
        log.info("==============================");
    }
}
