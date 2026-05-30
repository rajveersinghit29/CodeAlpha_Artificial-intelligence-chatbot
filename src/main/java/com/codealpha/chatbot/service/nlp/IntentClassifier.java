package com.codealpha.chatbot.service.nlp;

import com.codealpha.chatbot.model.ChatResponse;

public interface IntentClassifier {
    /**
     * Predicts the intent of the given user message.
     *
     * @param message The raw user input string.
     * @return ChatResponse containing the predicted intent and confidence score.
     */
    ChatResponse predictIntent(String message);
}
