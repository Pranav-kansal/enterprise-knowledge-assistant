package com.example.knowledgeassistant.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;
import com.example.knowledgeassistant.dto.*;

import java.util.List;
import java.util.UUID;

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

    public ChatResponse chat(String question, String conversationId) {

        String finalConversationId =
                (conversationId == null || conversationId.isBlank())
                        ? UUID.randomUUID().toString()
                        : conversationId;

        List<Document> documents =
                retrievalService.retrieveDocuments(question);

        String context = documents.stream()
                .map(Document::getText)
                .reduce("", (a, b) -> a + "\n\n" + b);

        String answer = chatClient
                .prompt()
                .system("""
                        You are an enterprise knowledge assistant.

                        You have access to two sources of information:

                        1. Conversation history:
                           This contains information previously discussed
                           with the user.

                        2. Document context:
                           This contains information retrieved from the
                           user's uploaded documents.

                        Use the conversation history when the user refers
                        to something discussed earlier.

                        Use the document context when the question is
                        related to information contained in the uploaded
                        documents.

                        If neither source contains the answer, say that
                        you do not have enough information.

                        Document context:
                        %s
                        """.formatted(context))
                .advisors(advisor -> advisor
                        .param(ChatMemory.CONVERSATION_ID, finalConversationId))
                .user(question)
                .call()
                .content();

        return new ChatResponse(finalConversationId, answer);
    }
}