package com.codealpha.chatbot.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Response payload for login/authentication")
public class LoginResponse {
    @Schema(description = "Whether the authentication was successful")
    private boolean success;

    @Schema(description = "Error or success message")
    private String message;

    @Schema(description = "Mock access token for subsequent requests")
    private String token;

    @Schema(description = "The display name of the user")
    private String displayName;

    public LoginResponse() {}

    public LoginResponse(boolean success, String message, String token, String displayName) {
        this.success = success;
        this.message = message;
        this.token = token;
        this.displayName = displayName;
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getToken() { return token; }
    public void setToken(String token) { this.token = token; }
    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }
}
