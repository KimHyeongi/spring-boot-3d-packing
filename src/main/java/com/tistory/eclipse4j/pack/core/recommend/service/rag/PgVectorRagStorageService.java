package com.tistory.eclipse4j.pack.core.recommend.service.rag;

import com.tistory.eclipse4j.pack.core.recommend.dto.BoxRecommendationResult;
import com.tistory.eclipse4j.pack.core.recommend.persist.skucbm.entity.SkuCbmEntity;
import com.tistory.eclipse4j.pack.process.service.BoxRecommendationRagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * PgVector 기반 RAG 저장 서비스 구현체
 * <p>
 * BoxRecommendationRagService에 위임하여 벡터 저장 수행
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PgVectorRagStorageService implements RagStorageService {

    private final BoxRecommendationRagService boxRecommendationRagService;

    @Override
    public String store(List<SkuCbmEntity> skuCbmEntities, BoxRecommendationResult result) {
        log.debug("RAG 저장 시작 - 상품 수: {}, 박스: {}",
                skuCbmEntities.size(),
                result.getRecommendedBoxName());

        String documentId = boxRecommendationRagService.store(skuCbmEntities, result);

        log.info("RAG 저장 완료 - 문서ID: {}", documentId);

        return documentId;
    }
}
