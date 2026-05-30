package com.codealpha.chatbot.model;

import java.util.List;

public class IntentData {
    private String intent;
    private List<String> patterns;
    private List<String> keywords;
    private List<String> responses;

    public IntentData() {}

    public String getIntent() { return intent; }
    public void setIntent(String intent) { this.intent = intent; }
    public List<String> getPatterns() { return patterns; }
    public void setPatterns(List<String> patterns) { this.patterns = patterns; }
    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }
    public List<String> getResponses() { return responses; }
    public void setResponses(List<String> responses) { this.responses = responses; }
}
