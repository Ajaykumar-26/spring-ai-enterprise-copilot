# Ragnor Corp — Enterprise GenAI Copilot

A full-stack enterprise Generative AI assistant built with **Java 21**, **Spring Boot 4.2**, **Spring AI 2.1**, **Ollama**, and **MySQL**.

This project demonstrates production-ready GenAI engineering patterns beyond basic LLM API calls: streaming responses, database-backed conversation memory, structured JSON outputs, grounded RAG with metadata filtering, tool calling, and Micrometer observability.

---

## Architecture Overview

```text
Browser UI (HTML/CSS/JS — 3-Tab Interface)
        │
        ▼
Spring Boot 4.2 Web MVC + SSE Streaming
        │
        ▼
Spring AI 2.1 ChatClient & Advisor Chain
   ├── Session API (JdbcSessionRepository) ──► MySQL (persistent chat history)
   ├── QuestionAnswerAdvisor ────────────────► SimpleVectorStore + Ollama Embeddings
   ├── ToolCallingAdvisor (@Tool) ───────────► Java Business Methods
   └── Micrometer / Actuator ────────────────► Health Probes & GenAI Token Metrics
        │
        ▼
Ollama Local LLM (llama3.2 / mxbai-embed-large)
```

---

## Screenshots

### Chat with MySQL Memory

![Chat interface showing a conversation backed by MySQL session memory](docs/screenshots/chat-mysql-memory.png)

### Policy Q&A with RAG

![Policy Q&A interface showing department-filtered answers and source citations](docs/screenshots/policy-qa-rag.png)

### Company Agent with Tools

![Company agent interface showing tool calls for employee leave balance and deployment checks](docs/screenshots/company-agent-tools.png)

---

## Key Features

- **Streaming Chat + Persistent Memory:** Server-Sent Events (SSE) streaming powered by `ChatClient.stream()`, with multi-turn conversations stored in **MySQL** using the **Spring AI 2.1 Session API** (`spring-ai-starter-model-session-jdbc`).
- **Structured Outputs:** Typed JSON responses mapped directly to Java `record` types using `useProviderStructuredOutput()` and `validateSchema()` self-correction retries.
- **Grounded RAG with Access Control:** Document retrieval using `QuestionAnswerAdvisor`, `SimpleVectorStore`, and `mxbai-embed-large` embeddings with per-request metadata filtering (`FILTER_EXPRESSION`) by department (`HR`, `Engineering`, `Finance`) and source citation tracking.
- **Tool Calling (`@Tool`):** Real Java methods exposed to the model for live date/day checks, employee leave balance lookups (`EMP101`, `EMP102`), and deployment-window validation—supporting multi-tool chaining.
- **Production Observability:** Spring Boot Actuator health probes (`liveness`, `readiness`) and Micrometer metrics including `gen_ai.client.operation` and `gen_ai.client.token.usage`.

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| Language | Java 21 |
| Framework | Spring Boot 4.2.1, Spring AI 2.1.1 |
| LLM & Embeddings | Ollama (`llama3.2`, `mxbai-embed-large`) |
| Persistence | MySQL (Session API JDBC) |
| Vector Store | `SimpleVectorStore` (in-memory; swappable to MariaDB / PGVector) |
| Observability | Spring Boot Actuator, Micrometer |
| Frontend | HTML5, CSS3, Vanilla JS (Server-Sent Events) |

---

## API Endpoints

| Method | Endpoint | Description |
| :--- | :--- | :--- |
| `GET` | `/api/ai/ask?question=...&sessionId=...` | Single-turn or session-backed chat response |
| `GET` | `/api/ai/chat/stream?message=...&sessionId=...` | Streaming SSE chat with MySQL session persistence |
| `GET` | `/api/ai/explain?topic=...` | Structured JSON output (`ConceptExplanation` record) |
| `GET` | `/api/rag/ask?question=...` | Unfiltered RAG query returning answer + source citations |
| `GET` | `/api/rag/ask-filtered?question=...&department=...` | Department-scoped RAG query (`FILTER_EXPRESSION`) |
| `GET` | `/api/agent/ask?question=...` | Tool-calling agent endpoint |
| `GET` | `/actuator/health` | Liveness and readiness health probes |
| `GET` | `/actuator/metrics/gen_ai.client.token.usage` | Token usage observability metrics |

---

## Getting Started (Local Setup)

### Prerequisites
- **Java 21+**
- **Maven** (or use included `./mvnw`)
- **MySQL 8+** running locally
- **Ollama** installed and running (`http://localhost:11434`)

### 1. Pull Ollama Models
```bash
ollama pull llama3.2
ollama pull mxbai-embed-large
```

### 2. Create the MySQL Database
```sql
CREATE DATABASE genai_assistant;
```

### 3. Run the Application
Pass your MySQL password via environment variable:
```bash
DB_PASSWORD=your_mysql_password ./mvnw spring-boot:run
```

Open **`http://localhost:8080/`** in your browser.

---

## Roadmap & Planned Upgrades

- [ ] Persist RAG vectors in **MariaDB Vector** or **PostgreSQL (PGVector)** with idempotent `upsert()`
- [ ] Add a stateless **MCP Server & Client** (`@McpTool`)
- [ ] Add automated `RelevancyEvaluator` integration tests
- [ ] Containerize with **Docker Compose** (App + MySQL + Prometheus/Grafana)

---

## Author

Built by **Ajay Kumar** — Java & Spring AI Engineer.
