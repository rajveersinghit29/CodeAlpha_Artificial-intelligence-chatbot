package com.codealpha.chatbot.controller;

import com.codealpha.chatbot.model.ChatLog;
import com.codealpha.chatbot.model.ChatRequest;
import com.codealpha.chatbot.model.ChatResponse;
import com.codealpha.chatbot.service.ChatService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*") // Allows web clients to easily access the API
@Tag(name = "Chat API", description = "Endpoints for AI Chatbot interaction")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping("/chat")
    @Operation(summary = "Send a message to the AI Chatbot", description = "Processes user input via rule-based and NLP classification, updates session context, logs the conversation, and returns an adaptive response.")
    public ResponseEntity<ChatResponse> handleChatRequest(@RequestBody ChatRequest request) {
        if (request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                ChatResponse.builder()
                    .response("Message cannot be empty.")
                    .intentMatched("Error")
                    .confidenceScore(0.0)
                    .build()
            );
        }

        ChatResponse response = chatService.processChat(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/chat/history")
    @Operation(summary = "Get chat history for a session", description = "Retrieves all logged messages for a given session ID.")
    public ResponseEntity<List<ChatLog>> getChatHistory(@RequestParam String sessionId) {
        List<ChatLog> history = chatService.getChatHistory(sessionId);
        return ResponseEntity.ok(history);
    }

    @GetMapping("/chat/context")
    @Operation(summary = "Get current session variables", description = "Retrieves the active NLP session variables for a session ID.")
    public ResponseEntity<java.util.Map<String, Object>> getSessionVariables(@RequestParam String sessionId) {
        return ResponseEntity.ok(chatService.getSessionVariables(sessionId));
    }
}
