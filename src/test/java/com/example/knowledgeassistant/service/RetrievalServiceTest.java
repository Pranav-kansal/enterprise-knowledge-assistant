package com.example.knowledgeassistant.service;

import org.junit.jupiter.api.Test;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class RetrievalServiceTest {

    @Test
    void shouldReturnRelevantDocuments() {

        VectorStore vectorStore = mock(VectorStore.class);

        List<Document> expectedDocuments = List.of(
                new Document("Java Spring Boot"),
                new Document("Kafka microservices")
        );

        when(vectorStore.similaritySearch(any(SearchRequest.class)))
                .thenReturn(expectedDocuments);

        RetrievalService retrievalService =
                new RetrievalService(vectorStore);

        List<Document> result =
                retrievalService.retrieveDocuments(
                        "What backend technologies does Pranav use?"
                );

        assertEquals(2, result.size());
        assertEquals("Java Spring Boot",
                result.get(0).getText());
        assertEquals("Kafka microservices",
                result.get(1).getText());

        verify(vectorStore, times(1))
                .similaritySearch(any(SearchRequest.class));
    }
}