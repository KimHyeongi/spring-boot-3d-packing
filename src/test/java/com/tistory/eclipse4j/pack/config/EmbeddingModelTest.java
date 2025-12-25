package com.tistory.eclipse4j.pack.config;

import org.junit.jupiter.api.Test;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class EmbeddingModelTest {

    @Autowired
    private EmbeddingModel embeddingModel;

    @Test
    void testEmbedding() {
        String testText = "SKU:TEST001 x 2";
        
        System.out.println("=== Embedding Model Test ===");
        System.out.println("Input: " + testText);
        
        try {
            EmbeddingResponse response = embeddingModel.call(
                new org.springframework.ai.embedding.EmbeddingRequest(
                    List.of(testText),
                    null
                )
            );
            
            System.out.println("Success! Embedding dimension: " + 
                response.getResult().getOutput().length);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
