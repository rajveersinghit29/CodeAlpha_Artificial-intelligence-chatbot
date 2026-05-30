package com.codealpha.chatbot.model;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Map;

@Schema(description = "Response payload from the chatbot")
public class ChatResponse {
    @Schema(description = "The generated text response from the bot", example = "Hello Rajveer! We offer AI development.")
    private String response;
    
    @Schema(description = "The name of the internal intent that matched", example = "FAQ_Services")
    private String intentMatched;
    
    @Schema(description = "Confidence score of the intent match", example = "1.0")
    private double confidenceScore;

    @Schema(description = "Current session variables stored in context")
    private Map<String, Object> sessionVariables;

    public ChatResponse() {}

    public ChatResponse(String response, String intentMatched, double confidenceScore, Map<String, Object> sessionVariables) {
        this.response = response;
        this.intentMatched = intentMatched;
        this.confidenceScore = confidenceScore;
        this.sessionVariables = sessionVariables;
    }

    public String getResponse() { return response; }
    public void setResponse(String response) { this.response = response; }
    public String getIntentMatched() { return intentMatched; }
    public void setIntentMatched(String intentMatched) { this.intentMatched = intentMatched; }
    public double getConfidenceScore() { return confidenceScore; }
    public void setConfidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; }
    public Map<String, Object> getSessionVariables() { return sessionVariables; }
    public void setSessionVariables(Map<String, Object> sessionVariables) { this.sessionVariables = sessionVariables; }

    public static ChatResponseBuilder builder() { return new ChatResponseBuilder(); }
    public static class ChatResponseBuilder {
        private String response;
        private String intentMatched;
        private double confidenceScore;
        private Map<String, Object> sessionVariables;
        public ChatResponseBuilder response(String response) { this.response = response; return this; }
        public ChatResponseBuilder intentMatched(String intentMatched) { this.intentMatched = intentMatched; return this; }
        public ChatResponseBuilder confidenceScore(double confidenceScore) { this.confidenceScore = confidenceScore; return this; }
        public ChatResponseBuilder sessionVariables(Map<String, Object> sessionVariables) { this.sessionVariables = sessionVariables; return this; }
        public ChatResponse build() { return new ChatResponse(response, intentMatched, confidenceScore, sessionVariables); }
    }
}
