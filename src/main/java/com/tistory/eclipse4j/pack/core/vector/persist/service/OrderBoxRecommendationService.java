package com.tistory.eclipse4j.pack.core.vector.persist.service;

import com.tistory.eclipse4j.pack.core.vector.persist.entity.OrderBoxRecommendationDocument;
import com.tistory.eclipse4j.pack.core.vector.persist.repository.OrderBoxRecommendationRepository;
import com.tistory.eclipse4j.pack.core.vector.persist.repository.VectorStoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.channels.FileChannel;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(transactionManager = "vectorTransactionManager")
public class OrderBoxRecommendationService {

    private final OrderBoxRecommendationRepository repository;

    @Transactional(readOnly = false, transactionManager = "vectorTransactionManager")
    public void cleanOrderBoxRecommendations() {
        repository.deleteAll();
    }

    public Optional<OrderBoxRecommendationDocument> findBySkuCodesHash(String skuCodesHash) {
        return repository.findBySkuCodesHash(skuCodesHash);
    }

    public Optional<OrderBoxRecommendationDocument> findById(String documentId) {
        return repository.findById(documentId);
    }

    public void save(OrderBoxRecommendationDocument entity) {
        repository.save(entity);
    }

    public void incrementHitCount(String documentId, LocalDateTime now) {
        repository.incrementHitCount(documentId, now);
    }
}
