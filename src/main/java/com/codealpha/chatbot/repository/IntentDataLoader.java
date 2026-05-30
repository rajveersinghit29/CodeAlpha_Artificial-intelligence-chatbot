package com.codealpha.chatbot.repository;

import com.codealpha.chatbot.model.IntentData;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Repository;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class IntentDataLoader {

    private List<IntentData> intents = new ArrayList<>();

    @PostConstruct
    public void init() {
        loadIntents();
    }

    private void loadIntents() {
        ObjectMapper mapper = new ObjectMapper();
        try {
            InputStream inputStream = new ClassPathResource("intents.json").getInputStream();
            intents = mapper.readValue(inputStream, new TypeReference<List<IntentData>>(){});
            System.out.println("Loaded " + intents.size() + " intents from intents.json");
        } catch (IOException e) {
            System.err.println("Failed to load intents.json: " + e.getMessage());
        }
    }

    public List<IntentData> getAllIntents() {
        return intents;
    }

    public Optional<IntentData> getIntentByName(String name) {
        return intents.stream()
            .filter(i -> i.getIntent().equalsIgnoreCase(name))
            .findFirst();
    }
}
