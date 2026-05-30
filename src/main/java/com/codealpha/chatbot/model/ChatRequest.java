package com.codealpha.chatbot.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Request payload for the chatbot")
public class ChatRequest {
    @Schema(description = "Unique identifier for the user's session", example = "session-123")
    private String sessionId;
    
    @Schema(description = "The message text from the user", example = "My name is Rajveer, what services do you offer?")
    private String message;

    public ChatRequest() {}

    public ChatRequest(String sessionId, String message) {
        this.sessionId = sessionId;
        this.message = message;
    }

    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}
