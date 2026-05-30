# API Reference

Base path: `/api`

## Authentication

POST /api/auth/login
- Request JSON:

```json
{
  "username": "demo",
  "password": "your_password"
}
```

- Response JSON (success):

```json
{
  "success": true,
  "message": "Login successful",
  "token": "jwt-mock-...",
  "displayName": "Demo"
}
```

Notes: this endpoint performs pseudo-auth and returns a mock token and display name; it also creates a session context used by the chat API.

## Chat

POST /api/chat
- Request JSON:

```json
{
  "sessionId": "session-demo",
  "message": "Hello, who are you?"
}
```

- Response JSON:

```json
{
  "response": "Hello Demo! I'm CodeAlpha Chatbot.",
  "intentMatched": "greeting",
  "confidenceScore": 0.85
}
```

GET /api/chat/history?sessionId=session-demo
- Returns the conversation history as an array of `ChatLog` objects.

GET /api/chat/context?sessionId=session-demo
- Returns a map of active session variables for the session.
