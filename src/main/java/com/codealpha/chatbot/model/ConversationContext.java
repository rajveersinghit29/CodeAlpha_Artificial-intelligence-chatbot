package com.codealpha.chatbot.model;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class ConversationContext {
    private String sessionId;
    private String lastIntent;
    private Instant lastActiveTime;
    private Map<String, Object> sessionVariables;

    public ConversationContext(String sessionId) {
        this.sessionId = sessionId;
        this.lastActiveTime = Instant.now();
        this.sessionVariables = new HashMap<>();
    }

    public void updateActivity() {
        this.lastActiveTime = Instant.now();
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getLastIntent() { return lastIntent; }
    public void setLastIntent(String lastIntent) { this.lastIntent = lastIntent; }
    public Instant getLastActiveTime() { return lastActiveTime; }
    public void setLastActiveTime(Instant lastActiveTime) { this.lastActiveTime = lastActiveTime; }
    public Map<String, Object> getSessionVariables() { return sessionVariables; }
    public void setSessionVariables(Map<String, Object> sessionVariables) { this.sessionVariables = sessionVariables; }
}
