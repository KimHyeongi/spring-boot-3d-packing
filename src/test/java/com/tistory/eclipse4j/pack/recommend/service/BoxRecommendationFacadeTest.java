package com.tistory.eclipse4j.pack.recommend.service;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.core.recommend.service.BoxRecommendationFacade;
import com.tistory.eclipse4j.pack.core.recommend.service.BoxRecommendationService;
import com.tistory.eclipse4j.pack.core.recommend.service.rag.RagSearchResult;
import com.tistory.eclipse4j.pack.core.recommend.service.rag.RagSearchService;
import com.tistory.eclipse4j.pack.core.recommend.service.rag.RagStorageService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BoxRecommendationFacadeTest {

    @Mock
    private RagSearchService ragSearchService;

    @Mock
    private RagStorageService ragStorageService;

    @Mock
    private BoxRecommendationService boxRecommendationService;

    @InjectMocks
    private BoxRecommendationFacade facade;

    @Test
    @DisplayName("빈 상품 목록이면 실패 결과 반환")
    void recommend_withEmptyList_shouldReturnFailure() {
        // given
        List<SkuCbmEntity> emptyList = new ArrayList<>();

        // when
        BoxRecommendationResult result = facade.recommend(emptyList);

        // then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getFailReason()).contains("상품이 없습니다");
        verifyNoInteractions(ragSearchService, boxRecommendationService, ragStorageService);
    }

    @Test
    @DisplayName("RAG 캐시 히트 시 3D Bin Packing 호출하지 않음")
    void recommend_withRagCacheHit_shouldNotCallBinPacking() {
        // given
        List<SkuCbmEntity> products = createSampleProducts();

        RagSearchResult ragResult = RagSearchResult.found(
                0.95,
                "BXBXBXCH0025",
                "(사용)냉장25호 (BXBXBXCH0025)",
                "384x284x234mm",
                "doc-123",
                BoxRecommendationResult.BoxDimension.builder()
                        .width(384).length(284).height(234).build(),
                List.of(
                        BoxRecommendationResult.PlacementInfo.builder()
                                .skuCode("SKU001").skuName("테스트 상품 1")
                                .x(0).y(0).z(0).width(100).length(80).height(50).build(),
                        BoxRecommendationResult.PlacementInfo.builder()
                                .skuCode("SKU002").skuName("테스트 상품 2")
                                .x(0).y(0).z(50).width(150).length(100).height(80).build()
                )
        );

        given(ragSearchService.searchSimilarOrder(any())).willReturn(ragResult);

        // when
        BoxRecommendationResult result = facade.recommend(products);

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.isRagCacheHit()).isTrue();
        assertThat(result.getSimilarityScore()).isEqualTo(0.95);
        assertThat(result.getRecommendedBoxName()).contains("냉장25호");

        verify(ragSearchService).searchSimilarOrder(any());
        verifyNoInteractions(boxRecommendationService);
        verifyNoInteractions(ragStorageService);
    }

    @Test
    @DisplayName("RAG 캐시 미스 시 3D Bin Packing 실행 후 저장")
    void recommend_withRagCacheMiss_shouldCallBinPackingAndStore() {
        // given
        List<SkuCbmEntity> products = createSampleProducts();

        given(ragSearchService.searchSimilarOrder(any())).willReturn(RagSearchResult.notFound());

        BoxRecommendationResult packingResult = BoxRecommendationResult.builder()
                .success(true)
                .recommendedBoxName("(사용)냉장16호 (BXBXBXCH0016)")
                .recommendedBoxSize("334x239x198mm")
                .products(List.of())
                .build();

        given(boxRecommendationService.recommend(any())).willReturn(packingResult);
        given(ragStorageService.store(any(), any())).willReturn("new-doc-id");

        // when
        BoxRecommendationResult result = facade.recommend(products);

        // then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.isRagCacheHit()).isFalse();
        assertThat(result.getRecommendedBoxName()).contains("냉장16호");

        verify(ragSearchService).searchSimilarOrder(any());
        verify(boxRecommendationService).recommend(any());
        verify(ragStorageService).store(any(), any());
    }

    @Test
    @DisplayName("3D Bin Packing 실패 시 RAG에 저장하지 않음")
    void recommend_withPackingFailure_shouldNotStore() {
        // given
        List<SkuCbmEntity> products = createSampleProducts();

        given(ragSearchService.searchSimilarOrder(any())).willReturn(RagSearchResult.notFound());

        BoxRecommendationResult failedResult = BoxRecommendationResult.builder()
                .success(false)
                .failReason("모든 상품을 담을 수 있는 박스가 없습니다.")
                .products(List.of())
                .build();

        given(boxRecommendationService.recommend(any())).willReturn(failedResult);

        // when
        BoxRecommendationResult result = facade.recommend(products);

        // then
        assertThat(result.isSuccess()).isFalse();

        verify(ragSearchService).searchSimilarOrder(any());
        verify(boxRecommendationService).recommend(any());
        verifyNoInteractions(ragStorageService);
    }

    /**
     * 테스트용 샘플 상품 생성
     */
    private List<SkuCbmEntity> createSampleProducts() {
        return List.of(
                SkuCbmEntity.builder()
                        .skuCbmId(1L)
                        .skuCode("SKU001")
                        .skuName("테스트 상품 1")
                        .width(BigDecimal.valueOf(100))
                        .length(BigDecimal.valueOf(80))
                        .height(BigDecimal.valueOf(50))
                        .cbm(400000L)
                        .netWeight(500L)
                        .grossWeight(550L)
                        .build(),
                SkuCbmEntity.builder()
                        .skuCbmId(2L)
                        .skuCode("SKU002")
                        .skuName("테스트 상품 2")
                        .width(BigDecimal.valueOf(150))
                        .length(BigDecimal.valueOf(100))
                        .height(BigDecimal.valueOf(80))
                        .cbm(1200000L)
                        .netWeight(800L)
                        .grossWeight(900L)
                        .build()
        );
    }
}
