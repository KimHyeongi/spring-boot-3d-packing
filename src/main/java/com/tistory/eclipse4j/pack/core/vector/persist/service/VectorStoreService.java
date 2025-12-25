package com.tistory.eclipse4j.pack.core.vector.persist.service;

import com.tistory.eclipse4j.pack.core.vector.persist.repository.VectorStoreRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(transactionManager = "vectorTransactionManager")
public class VectorStoreService {
    private final VectorStoreRepository repository;
    @Transactional(readOnly = false, transactionManager = "vectorTransactionManager")
    public void cleanVectorStore() {
        repository.deleteAll();
    }
}
