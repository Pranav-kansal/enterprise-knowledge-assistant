# Enterprise Knowledge Assistant

An AI-powered enterprise knowledge assistant built with **Java, Spring Boot, Spring AI, Google Gemini, PostgreSQL, and pgvector**.

The application combines **Retrieval-Augmented Generation (RAG)** with **persistent conversation memory**, allowing users to ask questions about uploaded documents and continue conversations across requests.

## Features

- PDF document upload through REST API
- PDF text extraction using Apache PDFBox
- Document chunking using `TokenTextSplitter`
- Vector embeddings stored in PostgreSQL with pgvector
- Semantic similarity search
- Google Gemini integration through Spring AI
- Persistent conversation memory
- Automatic conversation ID generation
- Conversation continuation using an existing conversation ID
- REST APIs for chat, document upload, and retrieval
- Global exception handling
- JUnit, Mockito, and Spring Boot tests

## Architecture

```text
                         Client
                           |
              +------------+------------+
              |                         |
              v                         v
     POST /api/documents/upload    POST /api/chat
              |                         |
              v                         v
     DocumentController           ChatController
              |                         |
              v                         v
       DocumentService              ChatService
              |                         |
       +------+-------+          +------+-------+
       |              |          |              |
       v              v          v              v
     PDFBox     TokenTextSplitter Retrieval   ChatMemory
       |              |          Service         |
       |              v             |             v
       |           Chunks           |         PostgreSQL
       |              |             |
       +--------------+-------------+
                      |
                      v
                  pgvector
                      |
               Similarity Search
                      |
                      v
               Relevant Chunks
                      |
                      v
                 Gemini LLM
                      |
                      v
                    Answer
```

## RAG Pipeline

### Document ingestion

```text
PDF
 ↓
PDFBox
 ↓
Extracted text
 ↓
TokenTextSplitter
 ↓
Document chunks
 ↓
Embeddings
 ↓
PostgreSQL + pgvector
```

### Question answering

```text
User question
 ↓
Semantic similarity search
 ↓
Top relevant document chunks
 ↓
Prompt + retrieved context + conversation history
 ↓
Gemini
 ↓
Answer
```

## Conversation Memory

Each conversation is identified by a `conversationId`.

If the client does not provide one, the server generates a UUID:

```text
Client sends question
        ↓
Server generates UUID
        ↓
conversationId returned
        ↓
Client sends same ID for future messages
        ↓
Previous conversation is retrieved
```

Example:

```json
{
  "prompt": "What technologies are mentioned in the document?"
}
```

Response:

```json
{
  "conversationId": "9f4e2c1a-...",
  "answer": "The document mentions Java, Spring Boot and PostgreSQL."
}
```

Continue the conversation:

```json
{
  "prompt": "Which one is used for backend development?",
  "conversationId": "9f4e2c1a-..."
}
```

Different conversation IDs keep conversations isolated.

## API Endpoints

### Upload document

```http
POST /api/documents/upload
Content-Type: multipart/form-data
```

Example:

```bash
curl -X POST http://localhost:8080/api/documents/upload   -F "file=@resume.pdf"
```

Response:

```text
Document uploaded successfully.
```

### Chat

```http
POST /api/chat
Content-Type: application/json
```

Example:

```json
{
  "prompt": "What technologies are mentioned in the document?"
}
```

### Retrieve relevant chunks

```http
GET /api/chat/retrieve?question=What technologies are used?
```

This endpoint is useful for testing semantic retrieval independently from Gemini.

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application language |
| Spring Boot | Backend framework |
| Spring AI | AI/LLM integration |
| Google Gemini | Large language model |
| PostgreSQL | Database |
| pgvector | Vector similarity search |
| Apache PDFBox | PDF text extraction |
| TokenTextSplitter | Document chunking |
| Maven | Build and dependency management |
| JUnit 5 | Testing |
| Mockito | Mocking |
| REST API | Client communication |

## Project Structure

```text
src/
├── main/
│   ├── java/com/example/knowledgeassistant/
│   │   ├── config/
│   │   │   └── AIConfig.java
│   │   ├── controller/
│   │   │   ├── ChatController.java
│   │   │   └── DocumentController.java
│   │   ├── dto/
│   │   │   ├── ChatRequest.java
│   │   │   └── ChatResponse.java
│   │   ├── exception/
│   │   │   └── GlobalExceptionHandler.java
│   │   └── service/
│   │       ├── ChatService.java
│   │       ├── DocumentService.java
│   │       └── RetrievalService.java
│   └── resources/
│       └── application.properties
└── test/
    └── java/com/example/knowledgeassistant/
        ├── controller/
        │   └── ChatControllerTest.java
        └── service/
            ├── DocumentServiceTest.java
            └── RetrievalServiceTest.java
```

## How Retrieval Works

When a user asks a question:

1. The question is converted into an embedding.
2. pgvector compares it with stored document embeddings.
3. The most relevant chunks are retrieved.
4. Retrieved chunks are added to the prompt.
5. Conversation history is available through ChatMemory.
6. Gemini generates the final response.

```text
Question
   ↓
Embedding
   ↓
pgvector similarity search
   ↓
Top-K relevant chunks
   ↓
Prompt construction
   ↓
Gemini
   ↓
Final answer
```

## Error Handling

The application uses a global exception handler to provide consistent API error responses and avoid exposing internal stack traces.

## Testing

Run:

```bash
mvn clean test
```

The project includes tests for application startup, document ingestion, vector retrieval, and chat controller behavior.

Example successful result:

```text
Tests run: 4
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

## Running Locally

### Prerequisites

- Java 21
- Maven
- PostgreSQL
- PostgreSQL pgvector extension
- Google Gemini API configuration

Configure the required database and Gemini settings in your local application configuration.

Run:

```bash
mvn spring-boot:run
```

Application:

```text
http://localhost:8080
```

## Database

PostgreSQL is used for persistent storage.

pgvector stores document embeddings and performs vector similarity searches.

Conversation memory is stored separately from document vectors, allowing the application to distinguish between:

- Knowledge retrieved from uploaded documents
- Messages belonging to a particular conversation

## Design Decisions

### Why pgvector?

It allows semantic vector search directly inside PostgreSQL without introducing a separate vector database.

### Why RAG?

RAG allows the assistant to answer using application-specific documents rather than relying only on the LLM's pretrained knowledge.

### Why chunk documents?

Chunking allows retrieval to identify the most relevant portions of large documents instead of sending an entire document to the LLM.

### Why conversation IDs?

Conversation IDs associate multiple requests with the same conversation while keeping different conversations isolated.

## Future Improvements

- DOCX and additional document formats
- Authentication and authorization
- Per-user document isolation
- Document deletion and update APIs
- Metadata filtering
- Streaming LLM responses
- Rate limiting
- Observability and metrics
- Testcontainers integration tests
- Asynchronous document ingestion
- Docker/Kubernetes deployment
- Expanded test coverage

## Project Goal

This project demonstrates how a Java/Spring Boot backend can integrate modern Generative AI capabilities while retaining backend engineering principles such as:

- REST API design
- Service-layer architecture
- Database persistence
- Vector search
- Exception handling
- Automated testing
- Persistent state
- Document processing
- AI/LLM integration
