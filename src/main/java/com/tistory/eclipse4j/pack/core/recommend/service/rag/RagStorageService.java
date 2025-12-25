package com.tistory.eclipse4j.pack.core.recommend.service.rag;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;

import java.util.List;

/**
 * RAG 저장 서비스 인터페이스
 * <p>
 * 책임: 박스 추천 결과를 벡터 스토어에 저장
 */
public interface RagStorageService {

    /**
     * 박스 추천 결과를 RAG 벡터 스토어에 저장
     *
     * @param skuCbmEntities 상품 목록
     * @param result         박스 추천 결과
     * @return 저장된 문서 ID
     */
    String store(List<SkuCbmEntity> skuCbmEntities, BoxRecommendationResult result);
}
