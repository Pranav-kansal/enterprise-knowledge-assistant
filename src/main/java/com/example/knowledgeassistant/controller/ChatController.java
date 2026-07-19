package com.example.knowledgeassistant.controller;

import com.example.knowledgeassistant.dto.ChatRequest;
import com.example.knowledgeassistant.dto.ChatResponse;
import com.example.knowledgeassistant.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;
    
    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public ChatResponse chat(@RequestBody ChatRequest request) {

        String answer = chatService.chat(request.getPrompt());

        return new ChatResponse(answer);
    }
}