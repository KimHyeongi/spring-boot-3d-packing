package com.tistory.eclipse4j.pack.recommend.skucbm.service;

import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.service.SkuCbmService;
import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.service.BoxRecommendationService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.PageRequest;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Slf4j
@SpringBootTest
@Transactional
class SkuCbmServiceBootTest {

    @Autowired
    private SkuCbmService skuCbmService;

    @Autowired
    private BoxRecommendationService boxRecommendationService;

    @Test
    @DisplayName("findByCondition - 실제 DB에서 데이터 조회 후 박스 추천")
    void findByCondition_withRealDatabase_shouldRecommendBox() {
        // given
        List<SkuCbmEntity> entities = skuCbmService.findByCondition(PageRequest.of(0, 10));

        // when
        BoxRecommendationResult result = boxRecommendationService.recommend(entities);

        // then
        log.info(result.toSummary());

        if (!entities.isEmpty()) {
            assertThat(result.isSuccess()).isTrue();
            assertThat(result.getRecommendedBoxName()).isNotEmpty();
        }
    }

    @Test
    @DisplayName("findByCondition - 페이징하여 조회 후 박스 추천")
    void findByCondition_withPaging_shouldRecommendBox() {
        // given
        List<SkuCbmEntity> firstPageEntities = skuCbmService.findByCondition(PageRequest.of(0, 5));
        List<SkuCbmEntity> secondPageEntities = skuCbmService.findByCondition(PageRequest.of(1, 5));

        // when
        BoxRecommendationResult result1 = boxRecommendationService.recommend(firstPageEntities);
        BoxRecommendationResult result2 = boxRecommendationService.recommend(secondPageEntities);

        // then
        log.info("> 첫 번째 페이지 추천 결과 : {}", result1.toSummary());
        log.info("> 두 번째 페이지 추천 결과 : {}", result2.toSummary());

        if (!firstPageEntities.isEmpty()) {
            assertThat(result1.isSuccess()).isTrue();
        }
        if (!secondPageEntities.isEmpty()) {
            assertThat(result2.isSuccess()).isTrue();
        }
    }

    @Test
    @DisplayName("동일 상품 여러 개 구매 - 상품 1종 x 3개")
    void recommend_sameProduct_multipleQuantity() {
        // given: 첫 번째 상품을 3개 구매
        List<SkuCbmEntity> allEntities = skuCbmService.findByCondition(PageRequest.of(0, 1));

        if (allEntities.isEmpty()) {
            log.warn("테스트할 상품이 없습니다.");
            return;
        }

        SkuCbmEntity product = allEntities.getFirst();
        List<SkuCbmEntity> cart = new ArrayList<>();
        cart.add(product);  // 1개
        cart.add(product);  // 2개
        cart.add(product);  // 3개

        // when
        BoxRecommendationResult result = boxRecommendationService.recommend(cart);

        // then
        log.info(result.toSummary());
        assertThat(result.isSuccess()).isTrue();
    }

    @Test
    @DisplayName("복수 상품 여러 개 구매 - 상품A x 2개, 상품B x 3개")
    void recommend_multipleProducts_multipleQuantity() {
        // given: 2종류 상품을 각각 여러 개 구매
        List<SkuCbmEntity> allEntities = skuCbmService.findByCondition(PageRequest.of(0, 2));

        if (allEntities.size() < 2) {
            log.warn("테스트할 상품이 부족합니다. (최소 2개 필요)");
            return;
        }

        SkuCbmEntity productA = allEntities.get(0);
        SkuCbmEntity productB = allEntities.get(1);

        List<SkuCbmEntity> cart = new ArrayList<>();
        // 상품A x 2개
        cart.add(productA);
        cart.add(productA);
        // 상품B x 3개
        cart.add(productB);
        cart.add(productB);
        cart.add(productB);

        // when
        BoxRecommendationResult result = boxRecommendationService.recommend(cart);

        // then
        log.info(result.toSummary());
        assertThat(result.isSuccess()).isTrue();
    }
}
