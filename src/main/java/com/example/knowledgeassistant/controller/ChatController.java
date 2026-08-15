package com.example.knowledgeassistant.controller;

import com.example.knowledgeassistant.dto.ChatRequest;
import com.example.knowledgeassistant.dto.ChatResponse;
import com.example.knowledgeassistant.service.ChatService;
import com.example.knowledgeassistant.service.RetrievalService;
import org.springframework.ai.document.Document;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatService chatService;
    private final RetrievalService retrievalService;

    public ChatController(
            ChatService chatService,
            RetrievalService retrievalService) {

        this.chatService = chatService;
        this.retrievalService = retrievalService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {

        if (request == null ||
                request.getPrompt() == null ||
                request.getPrompt().isBlank()) {

            throw new IllegalArgumentException("Prompt must not be empty.");
        }

        return chatService.chat(
                request.getPrompt(),
                request.getConversationId()
        );
    }

    @GetMapping("/retrieve")
    public List<String> retrieve(@RequestParam String question) {

        if (question == null || question.isBlank()) {
            throw new IllegalArgumentException("Question must not be empty.");
        }

        List<Document> documents =
                retrievalService.retrieveDocuments(question);

        return documents.stream()
                .map(Document::getText)
                .toList();
    }
}