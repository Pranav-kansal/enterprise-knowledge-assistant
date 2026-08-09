package com.example.knowledgeassistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatService {

    private final ChatClient chatClient;
    private final RetrievalService retrievalService;

    public ChatService(
            ChatClient chatClient,
            RetrievalService retrievalService) {

        this.chatClient = chatClient;
        this.retrievalService = retrievalService;
    }

    public String chat(String question) {

        List<Document> documents =
                retrievalService.retrieveDocuments(question);

        String context = documents.stream()
                .map(Document::getText)
                .reduce("", (a, b) -> a + "\n\n" + b);

        return chatClient
                .prompt()
                .system("""
                        You are an enterprise knowledge assistant.

                        Answer the user's question using the provided context.

                        If the answer cannot be found in the context,
                        say that you do not have enough information.

                        Context:
                        %s
                        """.formatted(context))
                .user(question)
                .call()
                .content();
    }
}