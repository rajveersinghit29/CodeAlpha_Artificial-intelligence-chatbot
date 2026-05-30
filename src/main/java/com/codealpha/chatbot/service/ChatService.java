package com.codealpha.chatbot.service;

import com.codealpha.chatbot.model.ChatLog;
import com.codealpha.chatbot.model.ChatRequest;
import com.codealpha.chatbot.model.ChatResponse;
import com.codealpha.chatbot.model.ConversationContext;
import com.codealpha.chatbot.repository.ChatLogRepository;
import com.codealpha.chatbot.service.nlp.ContextManager;
import com.codealpha.chatbot.service.nlp.IntentClassifier;
import com.codealpha.chatbot.service.nlp.ResponseGenerator;
import org.springframework.stereotype.Service;

@Service
public class ChatService {

    private final ContextManager contextManager;
    private final IntentClassifier intentClassifier;
    private final ResponseGenerator responseGenerator;
    private final ChatLogRepository chatLogRepository;

    public ChatService(ContextManager contextManager, 
                       IntentClassifier intentClassifier, 
                       ResponseGenerator responseGenerator,
                       ChatLogRepository chatLogRepository) {
        this.contextManager = contextManager;
        this.intentClassifier = intentClassifier;
        this.responseGenerator = responseGenerator;
        this.chatLogRepository = chatLogRepository;
    }

    public ChatResponse processChat(ChatRequest request) {
        String sessionId = request.getSessionId();
        if (sessionId == null || sessionId.trim().isEmpty()) {
            sessionId = "anonymous-" + System.currentTimeMillis();
        }

        // 1. Get or create conversation context
        ConversationContext context = contextManager.getOrCreateContext(sessionId);

        // 2. Classify Intent
        ChatResponse predictedIntentResponse = intentClassifier.predictIntent(request.getMessage());
        String intentMatched = predictedIntentResponse.getIntentMatched();
        double confidence = predictedIntentResponse.getConfidenceScore();

        // 3. Update Context
        contextManager.updateContextIntent(sessionId, intentMatched);

        // Advanced NLP: Entity Extraction (User Name)
        java.util.regex.Matcher nameMatcher = java.util.regex.Pattern.compile("(?i)(my name is|i am) ([a-zA-Z]+)").matcher(request.getMessage());
        if (nameMatcher.find()) {
            context.getSessionVariables().put("userName", nameMatcher.group(2));
        }

        // Advanced NLP: Basic Sentiment Analysis
        java.util.List<String> negativeWords = java.util.Arrays.asList("bad", "terrible", "awful", "sucks", "hate", "angry", "frustrated", "terrible");
        boolean isNegative = negativeWords.stream().anyMatch(word -> request.getMessage().toLowerCase().contains(word));
        if (isNegative) {
            context.getSessionVariables().put("negativeSentiment", true);
        } else {
            context.getSessionVariables().remove("negativeSentiment");
        }

        // 4. Generate Response
        String responseText = responseGenerator.generateResponse(intentMatched, context);

        // 5. Log the conversation to H2 Database
        ChatLog chatLog = new ChatLog(sessionId, request.getMessage(), responseText, intentMatched, confidence);
        chatLogRepository.save(chatLog);

        // 6. Return final payload
        return ChatResponse.builder()
                .response(responseText)
                .intentMatched(intentMatched)
                .confidenceScore(confidence)
                .sessionVariables(context.getSessionVariables())
                .build();
    }

    public java.util.List<ChatLog> getChatHistory(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return chatLogRepository.findBySessionIdOrderByTimestampAsc(sessionId);
    }

    public java.util.Map<String, Object> getSessionVariables(String sessionId) {
        if (sessionId == null || sessionId.trim().isEmpty()) {
            return java.util.Collections.emptyMap();
        }
        return contextManager.getOrCreateContext(sessionId).getSessionVariables();
    }
}

