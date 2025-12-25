package com.tistory.eclipse4j.pack.core.vector.persist.repository;

import com.tistory.eclipse4j.pack.core.vector.persist.entity.VectorStoreEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Vector Store Repository
 */
@Repository
public interface VectorStoreRepository extends JpaRepository<VectorStoreEntity, UUID> {

    /**
     * 전체 삭제
     */
    @Modifying
    @Transactional
    @Query("DELETE FROM VectorStoreEntity")
    int deleteAllVectors();
}
