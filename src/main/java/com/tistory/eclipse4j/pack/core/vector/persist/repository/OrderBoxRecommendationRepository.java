package com.tistory.eclipse4j.pack.core.vector.persist.repository;

import com.tistory.eclipse4j.pack.core.vector.persist.entity.OrderBoxRecommendationDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 주문-박스 추천 문서 Repository
 */
@Repository
public interface OrderBoxRecommendationRepository extends JpaRepository<OrderBoxRecommendationDocument, String> {

    /**
     * SKU 코드 해시로 정확히 일치하는 문서 조회
     */
    Optional<OrderBoxRecommendationDocument> findBySkuCodesHash(String skuCodesHash);

    /**
     * SKU 코드 목록으로 정확히 일치하는 문서 조회
     */
    Optional<OrderBoxRecommendationDocument> findBySkuCodes(String skuCodes);

    /**
     * 추천 박스 코드로 문서 목록 조회
     */
    List<OrderBoxRecommendationDocument> findByRecommendedBoxCode(String recommendedBoxCode);

    /**
     * 특정 기간 내 생성된 문서 조회
     */
    List<OrderBoxRecommendationDocument> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);

    /**
     * 히트 카운트 증가
     */
    @Modifying
    @Query("UPDATE OrderBoxRecommendationDocument d SET d.hitCount = d.hitCount + 1, d.lastHitAt = :now WHERE d.documentId = :documentId")
    int incrementHitCount(@Param("documentId") String documentId, @Param("now") LocalDateTime now);

    /**
     * 오래된 문서 삭제 (TTL 관리용)
     */
    @Modifying
    @Query("DELETE FROM OrderBoxRecommendationDocument d WHERE d.createdAt < :threshold AND d.hitCount < :minHitCount")
    int deleteOldDocuments(@Param("threshold") LocalDateTime threshold, @Param("minHitCount") int minHitCount);

    /**
     * SKU 코드 해시로 문서 삭제
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM OrderBoxRecommendationDocument d WHERE d.skuCodesHash = :skuCodesHash")
    int deleteBySkuCodesHash(@Param("skuCodesHash") String skuCodesHash);
}
