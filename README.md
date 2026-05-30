# CodeAlpha — Artificial Intelligence Chatbot

A simple Spring Boot-based conversational chatbot demonstrating intent classification and response generation. Designed as a portfolio project for showcasing NLP and backend skills.

![Build](https://github.com/rajveersinghit29/CodeAlpha_Artificial-intelligence-chatbot/actions/workflows/maven.yml/badge.svg)
![License](https://img.shields.io/badge/license-MIT-green)

## Features
- Intent classification (hybrid rule + model)
- Conversation context management
- REST API for chat and authentication
- Simple static frontend demo

## Tech Stack
- Java 17
- Spring Boot
- Maven
- Simple in-memory repositories

## Quick Start
Prerequisites: Java 11+ or use the bundled `mvnw` wrapper.

Run locally:

```bash
./mvnw spring-boot:run
```

Build and run jar:

```bash
./mvnw package
java -jar target/*.jar
```

Open the demo at http://localhost:8080

## Demo
![Demo screenshot](docs/demo-placeholder.png)

## API
Full API reference is available in the `docs` folder: [API Reference](docs/API.md)

## Project Structure
- `src/main/java` — application source
- `src/main/resources` — config, intents.json, static frontend

## Contributing
Contributions are welcome — see `CONTRIBUTING.md` for guidelines.

## License
This project is licensed under the MIT License — see `LICENSE`.
