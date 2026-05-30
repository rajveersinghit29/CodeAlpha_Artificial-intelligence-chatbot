package com.codealpha.chatbot.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_logs")
public class ChatLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String sessionId;

    @Column(nullable = false, length = 1000)
    private String userMessage;

    @Column(nullable = false, length = 1000)
    private String botResponse;

    private String intentMatched;

    private double confidenceScore;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    public ChatLog() {}

    public ChatLog(String sessionId, String userMessage, String botResponse, String intentMatched, double confidenceScore) {
        this.sessionId = sessionId;
        this.userMessage = userMessage;
        this.botResponse = botResponse;
        this.intentMatched = intentMatched;
        this.confidenceScore = confidenceScore;
        this.timestamp = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getSessionId() { return sessionId; }
    public String getUserMessage() { return userMessage; }
    public String getBotResponse() { return botResponse; }
    public String getIntentMatched() { return intentMatched; }
    public double getConfidenceScore() { return confidenceScore; }
    public LocalDateTime getTimestamp() { return timestamp; }
}
