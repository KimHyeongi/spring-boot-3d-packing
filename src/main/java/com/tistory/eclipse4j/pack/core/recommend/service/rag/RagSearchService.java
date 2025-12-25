package com.tistory.eclipse4j.pack.core.recommend.service.rag;

import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;

import java.util.List;

/**
 * RAG 검색 서비스 인터페이스
 * <p>
 * 책임: 상품 조합을 기반으로 유사한 과거 주문의 박스 추천 결과를 검색
 */
public interface RagSearchService {

    /**
     * 유사한 주문 검색
     *
     * @param skuCbmEntities 검색할 상품 목록
     * @return RAG 검색 결과
     */
    RagSearchResult searchSimilarOrder(List<SkuCbmEntity> skuCbmEntities);

    /**
     * 유사도 임계값 (이 값 이상이면 캐시 히트로 판단)
     */
    double getSimilarityThreshold();
}
