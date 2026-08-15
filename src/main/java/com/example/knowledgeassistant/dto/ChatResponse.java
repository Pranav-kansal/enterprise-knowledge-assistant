package com.example.knowledgeassistant.dto;

public class ChatResponse {

    private String conversationId;
    private String answer;

    public ChatResponse(String conversationId, String answer) {
        this.conversationId = conversationId;
        this.answer = answer;
    }

    public String getConversationId() {
        return conversationId;
    }

    public String getAnswer() {
        return answer;
    }
}