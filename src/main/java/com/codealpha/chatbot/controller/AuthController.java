package com.codealpha.chatbot.controller;

import com.codealpha.chatbot.model.LoginRequest;
import com.codealpha.chatbot.model.LoginResponse;
import com.codealpha.chatbot.service.nlp.ContextManager;
import com.codealpha.chatbot.model.ConversationContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
@Tag(name = "Authentication API", description = "Endpoints for user authentication")
public class AuthController {

    private final ContextManager contextManager;

    public AuthController(ContextManager contextManager) {
        this.contextManager = contextManager;
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user", description = "Validates username and password, returning user profile details and a mock session token.")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request.getUsername() == null || request.getUsername().trim().isEmpty() ||
            request.getPassword() == null || request.getPassword().trim().isEmpty()) {
            return ResponseEntity.badRequest().body(
                new LoginResponse(false, "Username and password are required.", null, null)
            );
        }

        String username = request.getUsername().trim();
        String password = request.getPassword();

        // Dynamic Display Name generation based on input username (Pseudo Auth)
        String displayName = username;
        if ("admin".equalsIgnoreCase(username)) {
            displayName = "Administrator";
        } else if ("intern".equalsIgnoreCase(username)) {
            displayName = "CodeAlpha Intern";
        } else if ("user".equalsIgnoreCase(username)) {
            displayName = "Demo User";
        } else {
            // Capitalize first letter of each word for a professional look
            String[] words = username.split("\\s+");
            StringBuilder sb = new StringBuilder();
            for (String word : words) {
                if (!word.isEmpty()) {
                    sb.append(Character.toUpperCase(word.charAt(0)))
                      .append(word.substring(1).toLowerCase())
                      .append(" ");
                }
            }
            displayName = sb.toString().trim();
        }

        String token = "jwt-mock-" + UUID.randomUUID().toString();
        // Create a clean session ID from username
        String sessionId = "session-" + username.toLowerCase().replaceAll("[^a-zA-Z0-9-]", "_");
        ConversationContext context = contextManager.getOrCreateContext(sessionId);
        context.getSessionVariables().put("userName", displayName);

        return ResponseEntity.ok(new LoginResponse(true, "Login successful", token, displayName));
    }
}
