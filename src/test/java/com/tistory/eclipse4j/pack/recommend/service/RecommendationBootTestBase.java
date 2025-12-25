package com.tistory.eclipse4j.pack.recommend.service;

import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.service.SkuCbmService;
import com.tistory.eclipse4j.pack.core.recommend.service.BoxRecommendationFacade;
import com.tistory.eclipse4j.pack.process.service.BoxRecommendationRagService;
import com.tistory.eclipse4j.pack.core.vector.persist.service.OrderBoxRecommendationService;
import com.tistory.eclipse4j.pack.core.vector.persist.service.VectorStoreService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * 박스 추천 통합 테스트 베이스 클래스
 * <p>
 * 사전 조건:
 * - Docker: vector-db (PgVector) 실행 중
 * - Docker 또는 원격: recommend-db 접속 가능
 * - LM Studio: text-embedding-bge-m3 모델 로드 및 서버 실행 중 (localhost:1234)
 */
@Slf4j
@SpringBootTest
public abstract class RecommendationBootTestBase {

    @Autowired
    protected BoxRecommendationFacade boxRecommendationFacade;

    @Autowired
    protected BoxRecommendationRagService boxRecommendationRagService;

    @Autowired
    protected SkuCbmService skuCbmService;

    @Autowired
    protected VectorStoreService vectorStoreService;

    @Autowired
    protected OrderBoxRecommendationService orderBoxRecommendationService;

    /**
     * 테스트 데이터 초기화
     */
    protected void cleanData() {
        orderBoxRecommendationService.cleanOrderBoxRecommendations();
        vectorStoreService.cleanVectorStore();
        log.info("=== 테스트 데이터 초기화 완료 ===");
    }

    /**
     * 주문 정보 로깅
     */
    protected void logOrderInfo(String orderName, List<SkuCbmEntity> order) {
        log.info("");
        log.info("╔══════════════════════════════════════════════════════════════╗");
        log.info("║ {} ", orderName);
        log.info("╠══════════════════════════════════════════════════════════════╣");
        log.info("║ 총 상품 수: {}", order.size());

        order.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        SkuCbmEntity::getSkuCode,
                        java.util.stream.Collectors.counting()))
                .forEach((skuCode, count) -> {
                    SkuCbmEntity sample = order.stream()
                            .filter(p -> p.getSkuCode().equals(skuCode))
                            .findFirst()
                            .orElseThrow();
                    log.info("║   - {} ({}) x {}", sample.getSkuName(), skuCode, count);
                    log.info("║     크기: {}x{}x{}mm, CBM: {}",
                            sample.getWidth().intValue(),
                            sample.getLength().intValue(),
                            sample.getHeight().intValue(),
                            sample.getCbm());
                });

        log.info("╚══════════════════════════════════════════════════════════════╝");
        log.info("");
    }

    /**
     * 주문 시뮬레이션을 위한 헬퍼 클래스
     */
    protected static class OrderBuilder {
        private final List<OrderItem> items = new ArrayList<>();

        public static OrderBuilder create() {
            return new OrderBuilder();
        }

        public OrderBuilder addItem(Long skuCbmId, int quantity) {
            items.add(new OrderItem(skuCbmId, quantity));
            return this;
        }

        public List<SkuCbmEntity> build(SkuCbmService skuCbmService) {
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

        private record OrderItem(Long skuCbmId, int quantity) {}
    }
}
