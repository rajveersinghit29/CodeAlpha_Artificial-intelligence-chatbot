package com.codealpha.chatbot.service.nlp;

import com.codealpha.chatbot.model.ChatResponse;
import com.codealpha.chatbot.model.IntentData;
import com.codealpha.chatbot.repository.IntentDataLoader;
import opennlp.tools.tokenize.SimpleTokenizer;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.regex.Pattern;

@Service
public class HybridIntentClassifier implements IntentClassifier {

    private final IntentDataLoader intentDataLoader;
    private final SimpleTokenizer tokenizer;

    public HybridIntentClassifier(IntentDataLoader intentDataLoader) {
        this.intentDataLoader = intentDataLoader;
        // Using SimpleTokenizer from OpenNLP as a basic fallback
        this.tokenizer = SimpleTokenizer.INSTANCE;
    }

    @Override
    public ChatResponse predictIntent(String message) {
        // Step 1: Rule-Based / Exact Regex Matching (High Confidence)
        for (IntentData intent : intentDataLoader.getAllIntents()) {
            if (intent.getPatterns() != null) {
                for (String regex : intent.getPatterns()) {
                    if (Pattern.compile(regex).matcher(message.trim()).matches()) {
                        return ChatResponse.builder()
                                .intentMatched(intent.getIntent())
                                .confidenceScore(1.0)
                                .build();
                    }
                }
            }
        }

        // Step 2: NLP / ML Fallback (Keyword Tokenization Matching)
        // In a fully trained ML system, we'd use DocumentCategorizer from OpenNLP here.
        // For demonstration of the hybrid approach without an external .bin model file, 
        // we use token-based keyword overlap (TF-IDF style heuristic).
        String[] tokens = tokenizer.tokenize(message.toLowerCase());
        List<String> userTokens = Arrays.asList(tokens);
        
        String bestIntent = "Fallback";
        double highestScore = 0.0;

        for (IntentData intent : intentDataLoader.getAllIntents()) {
            if (intent.getKeywords() != null && !intent.getKeywords().isEmpty()) {
                long matchCount = intent.getKeywords().stream()
                        .map(String::toLowerCase)
                        .filter(userTokens::contains)
                        .count();

                double score = (double) matchCount / intent.getKeywords().size();
                if (score > highestScore) {
                    highestScore = score;
                    bestIntent = intent.getIntent();
                }
            }
        }

        // Threshold for NLP match
        if (highestScore > 0.2) {
            return ChatResponse.builder()
                    .intentMatched(bestIntent)
                    .confidenceScore(highestScore)
                    .build();
        }

        // Step 3: Ultimate Fallback
        return ChatResponse.builder()
                .intentMatched("Fallback")
                .confidenceScore(0.0)
                .build();
    }
}
