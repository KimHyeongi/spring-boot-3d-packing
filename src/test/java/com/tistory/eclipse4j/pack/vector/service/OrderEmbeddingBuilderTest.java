package com.tistory.eclipse4j.pack.vector.service;

import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.process.service.OrderItemToContentEmbeddingBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * OrderEmbeddingBuilder 임베딩 컨텐츠 생성 및 해시 생성 테스트
 */
class OrderEmbeddingBuilderTest {

    private OrderItemToContentEmbeddingBuilder embeddingBuilder;

    @BeforeEach
    void setUp() {
        embeddingBuilder = new OrderItemToContentEmbeddingBuilder();
    }

    @Nested
    @DisplayName("임베딩 컨텐츠 생성 테스트")
    class BuildEmbeddingContentTest {

        @Test
        @DisplayName("단일 상품 1개")
        void singleProduct_quantity1() {
            // given
            List<SkuCbmEntity> order = List.of(createProduct("A001", "상품A", 100, 80, 50, 400000L));

            // when
            String content = embeddingBuilder.buildEmbeddingContent(order);

            // then
            assertThat(content).contains("[SKU:A001 QTY:1");
            assertThat(content).contains("TOTAL_ITEMS:1");
        }

        @Test
        @DisplayName("단일 상품 여러 개 - A상품 3개")
        void singleProduct_quantity3() {
            // given
            SkuCbmEntity productA = createProduct("A001", "상품A", 100, 80, 50, 400000L);
            List<SkuCbmEntity> order = List.of(productA, productA, productA);

            // when
            String content = embeddingBuilder.buildEmbeddingContent(order);

            // then
            assertThat(content).contains("[SKU:A001 QTY:3");
            assertThat(content).contains("TOTAL_ITEMS:3");
            assertThat(content).contains("TOTAL_CBM:1200000");
        }

        @Test
        @DisplayName("복수 상품 각 1개 - A상품 1개, B상품 1개")
        void multipleProducts_quantity1Each() {
            // given
            List<SkuCbmEntity> order = List.of(
                    createProduct("A001", "상품A", 100, 80, 50, 400000L),
                    createProduct("B001", "상품B", 150, 100, 80, 1200000L)
            );

            // when
            String content = embeddingBuilder.buildEmbeddingContent(order);

            // then
            assertThat(content).contains("[SKU:A001 QTY:1");
            assertThat(content).contains("[SKU:B001 QTY:1");
            assertThat(content).contains("TOTAL_ITEMS:2");
            assertThat(content).contains("TOTAL_CBM:1600000");
        }

        @Test
        @DisplayName("복수 상품 다른 수량 - A상품 2개, C상품 5개")
        void multipleProducts_differentQuantities() {
            // given
            SkuCbmEntity productA = createProduct("A001", "상품A", 100, 80, 50, 400000L);
            SkuCbmEntity productC = createProduct("C001", "상품C", 200, 150, 100, 3000000L);

            List<SkuCbmEntity> order = new ArrayList<>();
            order.add(productA);
            order.add(productA);  // A x 2
            order.add(productC);
            order.add(productC);
            order.add(productC);
            order.add(productC);
            order.add(productC);  // C x 5

            // when
            String content = embeddingBuilder.buildEmbeddingContent(order);

            // then
            assertThat(content).contains("[SKU:A001 QTY:2");
            assertThat(content).contains("[SKU:C001 QTY:5");
            assertThat(content).contains("TOTAL_ITEMS:7");
            // A: 400000 x 2 = 800000, C: 3000000 x 5 = 15000000, Total = 15800000
            assertThat(content).contains("TOTAL_CBM:15800000");
        }

        @Test
        @DisplayName("상품 순서가 달라도 동일한 컨텐츠 생성 (정렬)")
        void orderIndependent_sortedBySku() {
            // given
            SkuCbmEntity productA = createProduct("A001", "상품A", 100, 80, 50, 400000L);
            SkuCbmEntity productB = createProduct("B001", "상품B", 150, 100, 80, 1200000L);

            List<SkuCbmEntity> order1 = List.of(productA, productB);
            List<SkuCbmEntity> order2 = List.of(productB, productA);  // 순서 다름

            // when
            String content1 = embeddingBuilder.buildEmbeddingContent(order1);
            String content2 = embeddingBuilder.buildEmbeddingContent(order2);

            // then
            assertThat(content1).isEqualTo(content2);
        }
    }

    @Nested
    @DisplayName("해시 생성 테스트 (정확 매칭용)")
    class GenerateHashTest {

        @Test
        @DisplayName("동일 상품 동일 수량이면 해시 동일")
        void sameProductsSameQuantity_sameHash() {
            // given
            SkuCbmEntity productA = createProduct("A001", "상품A", 100, 80, 50, 400000L);

            List<SkuCbmEntity> order1 = List.of(productA, productA);
            List<SkuCbmEntity> order2 = List.of(productA, productA);

            // when
            String hash1 = embeddingBuilder.generateSkuCodesHash(order1);
            String hash2 = embeddingBuilder.generateSkuCodesHash(order2);

            // then
            assertThat(hash1).isEqualTo(hash2);
        }

        @Test
        @DisplayName("동일 상품 다른 수량이면 해시 다름")
        void sameProductDifferentQuantity_differentHash() {
            // given
            SkuCbmEntity productA = createProduct("A001", "상품A", 100, 80, 50, 400000L);

            List<SkuCbmEntity> order1 = List.of(productA, productA);       // A x 2
            List<SkuCbmEntity> order2 = List.of(productA, productA, productA);  // A x 3

            // when
            String hash1 = embeddingBuilder.generateSkuCodesHash(order1);
            String hash2 = embeddingBuilder.generateSkuCodesHash(order2);

            // then
            assertThat(hash1).isNotEqualTo(hash2);
        }

        @Test
        @DisplayName("상품 순서가 달라도 해시 동일 (정렬 후 비교)")
        void differentOrder_sameHash() {
            // given
            SkuCbmEntity productA = createProduct("A001", "상품A", 100, 80, 50, 400000L);
            SkuCbmEntity productB = createProduct("B001", "상품B", 150, 100, 80, 1200000L);

            List<SkuCbmEntity> order1 = List.of(productA, productB, productA);  // A, B, A
            List<SkuCbmEntity> order2 = List.of(productB, productA, productA);  // B, A, A

            // when
            String hash1 = embeddingBuilder.generateSkuCodesHash(order1);
            String hash2 = embeddingBuilder.generateSkuCodesHash(order2);

            // then
            assertThat(hash1).isEqualTo(hash2);
        }

        @Test
        @DisplayName("복수 상품 다른 수량 조합은 해시 다름")
        void differentCombinations_differentHash() {
            // given
            SkuCbmEntity productA = createProduct("A001", "상품A", 100, 80, 50, 400000L);
            SkuCbmEntity productB = createProduct("B001", "상품B", 150, 100, 80, 1200000L);

            List<SkuCbmEntity> order1 = List.of(productA, productA, productB);       // A:2, B:1
            List<SkuCbmEntity> order2 = List.of(productA, productB, productB);       // A:1, B:2

            // when
            String hash1 = embeddingBuilder.generateSkuCodesHash(order1);
            String hash2 = embeddingBuilder.generateSkuCodesHash(order2);

            // then
            assertThat(hash1).isNotEqualTo(hash2);
        }
    }

    @Nested
    @DisplayName("유틸리티 메서드 테스트")
    class UtilityMethodsTest {

        @Test
        @DisplayName("SKU 코드 정렬 추출")
        void extractSortedSkuCodes() {
            // given
            List<SkuCbmEntity> order = List.of(
                    createProduct("C001", "상품C", 100, 80, 50, 400000L),
                    createProduct("A001", "상품A", 100, 80, 50, 400000L),
                    createProduct("B001", "상품B", 100, 80, 50, 400000L)
            );

            // when
            String result = embeddingBuilder.extractSortedSkuCodes(order);

            // then
            assertThat(result).isEqualTo("A001,B001,C001");
        }

        @Test
        @DisplayName("SKU별 수량 추출")
        void extractSkuQuantities() {
            // given
            SkuCbmEntity productA = createProduct("A001", "상품A", 100, 80, 50, 400000L);
            SkuCbmEntity productB = createProduct("B001", "상품B", 100, 80, 50, 400000L);
            List<SkuCbmEntity> order = List.of(productA, productA, productB);

            // when
            var result = embeddingBuilder.extractSkuQuantities(order);

            // then
            assertThat(result).containsEntry("A001", 2);
            assertThat(result).containsEntry("B001", 1);
        }

        @Test
        @DisplayName("총 CBM 계산")
        void calculateTotalCbm() {
            // given
            List<SkuCbmEntity> order = List.of(
                    createProduct("A001", "상품A", 100, 80, 50, 400000L),
                    createProduct("B001", "상품B", 100, 80, 50, 600000L)
            );

            // when
            long result = embeddingBuilder.calculateTotalCbm(order);

            // then
            assertThat(result).isEqualTo(1000000L);
        }

        @Test
        @DisplayName("박스 코드 추출")
        void extractBoxCode() {
            // given
            String boxName = "(사용)냉장16호 (BXBXBXCH0016)";

            // when
            String result = embeddingBuilder.extractBoxCode(boxName);

            // then
            assertThat(result).isEqualTo("BXBXBXCH0016");
        }

        @Test
        @DisplayName("박스 코드 추출 - 괄호 없는 경우")
        void extractBoxCode_noBrackets() {
            // given
            String boxName = "일반박스";

            // when
            String result = embeddingBuilder.extractBoxCode(boxName);

            // then
            assertThat(result).isEqualTo("일반박스");
        }
    }

    // ========== Helper Methods ==========

    private SkuCbmEntity createProduct(String skuCode, String skuName, int width, int length, int height, long cbm) {
        return SkuCbmEntity.builder()
                .skuCode(skuCode)
                .skuName(skuName)
                .width(BigDecimal.valueOf(width))
                .length(BigDecimal.valueOf(length))
                .height(BigDecimal.valueOf(height))
                .cbm(cbm)
                .netWeight(100L)
                .grossWeight(120L)
                .build();
    }
}
