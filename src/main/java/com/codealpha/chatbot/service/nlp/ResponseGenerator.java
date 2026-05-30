package com.codealpha.chatbot.service.nlp;

import com.codealpha.chatbot.model.ConversationContext;
import com.codealpha.chatbot.model.IntentData;
import com.codealpha.chatbot.repository.IntentDataLoader;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
public class ResponseGenerator {

    private final IntentDataLoader intentDataLoader;
    private final Random random = new Random();

    public ResponseGenerator(IntentDataLoader intentDataLoader) {
        this.intentDataLoader = intentDataLoader;
    }

    public String generateResponse(String intentName, ConversationContext context) {
        Optional<IntentData> intentOpt = intentDataLoader.getIntentByName(intentName);
        
        if (intentOpt.isEmpty() || intentOpt.get().getResponses().isEmpty()) {
            return "I'm having trouble finding the right response for that.";
        }

        List<String> responses = intentOpt.get().getResponses();
        String selectedResponse = responses.get(random.nextInt(responses.size()));

        return applyPlaceholders(selectedResponse, context);
    }

    private String applyPlaceholders(String response, ConversationContext context) {
        String processedResponse = response;

        // Replace built-in placeholders
        if (processedResponse.contains("{time}")) {
            String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("h:mm a"));
            processedResponse = processedResponse.replace("{time}", currentTime);
        }

        // Replace session variable placeholders
        for (var entry : context.getSessionVariables().entrySet()) {
            String placeholder = "{" + entry.getKey() + "}";
            if (processedResponse.contains(placeholder)) {
                processedResponse = processedResponse.replace(placeholder, String.valueOf(entry.getValue()));
            }
        }

        // Fallback for {userName} if not set
        if (processedResponse.contains("{userName}")) {
            processedResponse = processedResponse.replace("{userName}", "friend");
        }

        // Apply Sentiment Adaptation
        if (Boolean.TRUE.equals(context.getSessionVariables().get("negativeSentiment"))) {
            processedResponse = "I'm sorry to hear that you are having a frustrating experience. " + processedResponse;
        }

        return processedResponse;
    }
}
