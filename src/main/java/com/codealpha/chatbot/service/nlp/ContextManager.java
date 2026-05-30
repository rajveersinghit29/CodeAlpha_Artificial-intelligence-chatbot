package com.codealpha.chatbot.service.nlp;

import com.codealpha.chatbot.model.ConversationContext;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ContextManager {

    // A simple thread-safe map for session management
    // In production, consider Redis or Caffeine Cache with expiration
    private final Map<String, ConversationContext> activeSessions = new ConcurrentHashMap<>();
    
    // Session expiration in minutes
    private static final int SESSION_TIMEOUT_MINUTES = 30;

    public ConversationContext getOrCreateContext(String sessionId) {
        cleanExpiredSessions();
        
        return activeSessions.compute(sessionId, (key, existingContext) -> {
            if (existingContext == null) {
                return new ConversationContext(key);
            } else {
                existingContext.updateActivity();
                return existingContext;
            }
        });
    }

    public void updateContextIntent(String sessionId, String intentName) {
        ConversationContext context = getOrCreateContext(sessionId);
        context.setLastIntent(intentName);
    }

    private void cleanExpiredSessions() {
        Instant now = Instant.now();
        activeSessions.entrySet().removeIf(entry -> 
            entry.getValue().getLastActiveTime()
                 .plus(SESSION_TIMEOUT_MINUTES, ChronoUnit.MINUTES)
                 .isBefore(now)
        );
    }
}
