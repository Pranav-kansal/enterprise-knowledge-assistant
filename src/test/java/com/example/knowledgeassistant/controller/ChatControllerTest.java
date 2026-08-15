package com.example.knowledgeassistant.controller;

import com.example.knowledgeassistant.service.ChatService;
import com.example.knowledgeassistant.service.RetrievalService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChatController.class)
class ChatControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ChatService chatService;

    @MockitoBean
    private RetrievalService retrievalService;

    @Test
    void shouldRejectEmptyPrompt() throws Exception {

        mockMvc.perform(
                post("/api/chat")
                        .contentType("application/json")
                        .content("""
                                {
                                    "prompt": ""
                                }
                                """)
        ).andExpect(status().isBadRequest());
    }
}