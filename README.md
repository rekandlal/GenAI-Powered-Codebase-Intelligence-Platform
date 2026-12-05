# GenAI Codebase Intelligence

**Understand any codebase. Ask questions. Explore with AI.**

GenAI Codebase Intelligence connects GitHub repositories to a code-aware assistant. It synchronizes repositories through GitHub OAuth, filters and chunks source files, stores embeddings in PostgreSQL with pgvector, and retrieves repository-specific context for natural-language questions. A Spring Boot API coordinates the workflow; a Next.js interface provides repository management, indexing status, and streamed chat with file references.

[![Live demo](https://img.shields.io/badge/Live%20Demo-Open%20Application-C9005B?logo=vercel&logoColor=white)](https://gen-ai-powered-codebase-intelligenc.vercel.app/)
[![Next.js](https://img.shields.io/badge/Next.js-16-black?logo=next.js)](https://nextjs.org/)
[![React](https://img.shields.io/badge/React-19-149ECA?logo=react)](https://react.dev/)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-pgvector-4169E1?logo=postgresql&logoColor=white)](https://github.com/pgvector/pgvector)

**Live demo:** [gen-ai-powered-codebase-intelligenc.vercel.app](https://gen-ai-powered-codebase-intelligenc.vercel.app/) · **Source:** [rekandlal/GenAI-Powered-Codebase-Intelligence-Platform](https://github.com/rekandlal/GenAI-Powered-Codebase-Intelligence-Platform)

## Live Demo

**Live Application:** [https://gen-ai-powered-codebase-intelligenc.vercel.app/](https://gen-ai-powered-codebase-intelligenc.vercel.app/)

The deployed site provides the application interface. GitHub sign-in is required to connect repositories. Repository synchronization, indexing, and chat also depend on the backend, PostgreSQL/pgvector, GitHub OAuth configuration, and OpenRouter credentials being available in the deployed environment. Those live service configurations are not verifiable from this repository, so availability of every backend feature is not guaranteed by the frontend deployment alone.

## Screenshots / Application Preview

The supplied images show the landing/sign-in screen, repository dashboard, workspace overview, indexing progress, and repository chat. The images are attached to the original conversation, but are not present in the repository; GitHub README images need repository paths or externally hosted URLs. No image paths are fabricated here.

> **Screenshot placeholders:** Save the supplied images in `docs/screenshots/` and add their tracked relative paths here. Suggested captions: Landing and GitHub sign-in · Repositories · Workspace overview · Indexing progress · Repository chat.

## Overview

Exploring an unfamiliar codebase often means following behavior across directories, framework conventions, API layers, and data models. File names and text search help locate exact terms, but they do not reliably surface code that is conceptually related to a question.

This project combines code embeddings and Retrieval-Augmented Generation (RAG) to make repository exploration conversational. It indexes eligible files, retrieves semantically similar chunks for a question, and passes those chunks to a configured language model at request time. The model is not trained on a user's repository: repository context is retrieved for each question and supplied in the prompt.

## Problem Statement

- Large repositories can contain hundreds or thousands of files and many interacting components.
- A new contributor must often trace a behavior across routes, services, configuration, and persistence before making a change.
- Keyword search depends on knowing the words used in the code and can miss conceptually relevant implementations.
- Finding the relevant source manually for each architecture or behavior question is slow and interrupts development.

GenAI Codebase Intelligence offers a repository-specific workflow: connect GitHub, synchronize accessible repositories, index supported source and project files, then ask questions against retrieved code context. Answers include links to the retrieved source files where available.

## Key Features

Status describes the implementation visible in this repository; it does not assert that external deployment services are currently available.

| Feature | Status | Implementation notes |
|---|---|---|
| GitHub OAuth sign-in | Implemented | Spring Security OAuth2 client; user profile and granted scopes are persisted. |
| GitHub repository synchronization | Implemented | Lists accessible repositories through the GitHub REST API and stores repository metadata. |
| Repository dashboard | Implemented | Overview, repository list, filtering, index status, and settings screens exist in the Next.js client. |
| Repository indexing | Implemented | An asynchronous backend task fetches eligible file contents and updates progress/status. |
| Source-file filtering and chunking | Implemented | Extension/directory/size filters and Spring AI token-based splitting are used. |
| Embedding generation and vector storage | Implemented | Spring AI's pgvector store writes documents using the configured OpenAI-compatible embedding model. |
| Repository-scoped semantic retrieval | Implemented | Similarity search is filtered by repository ID and requests up to eight chunks. |
| RAG chat | Implemented | Retrieved context and the question are passed to the configured chat model. |
| Streaming responses | Implemented | Chat output is streamed to the browser with Server-Sent Events (SSE). |
| Chat sessions and messages | Implemented | Session/message records are persisted; the current request prompt uses retrieved context and the submitted question. |
| Source references | Implemented | Responses include links to retrieved file paths. Line numbers are optional metadata and are not populated by the current chunker. |

## System Architecture

```mermaid
flowchart LR
    Dev[Developer] --> UI[Next.js client]
    UI -->|same-origin API and OAuth routes| API[Spring Boot monolith]
    API --> Security[Spring Security session and GitHub OAuth]
    Security <-->|OAuth authorization| GH[GitHub]
    API -->|GitHub REST API calls| GH
    API --> DB[(PostgreSQL)]
    API --> Sync[Repository synchronization]
    Sync --> DB
    API --> Index[Async indexing service]
    Index -->|tree and file contents| GH
    Index --> Filter[File filter and token chunker]
    Filter --> Embed[Spring AI embedding model]
    Embed -->|documents and metadata| Vec[(pgvector store)]
    Vec --> DB
    UI -->|question| Chat[Chat and RAG services]
    Chat -->|repo-filtered top-8 similarity search| Vec
    Chat --> Prompt[Prompt with retrieved code]
    Prompt -->|chat completion| LLM[Configured model via OpenRouter]
    LLM -->|tokens and completion| Chat
    Chat -->|SSE stream and file references| UI
```

### Component responsibilities

- **Next.js client:** App Router pages for sign-in, dashboard, repository management, and chat. API calls use same-origin paths; Next.js rewrites `/api`, `/oauth2`, and OAuth callback paths to the configured backend.
- **Spring Boot backend:** A single application containing REST controllers, OAuth/session security, repository synchronization, indexing, chat orchestration, and persistence.
- **GitHub integration:** Spring Security handles OAuth sign-in. A backend REST client uses the user's authorized token to list repositories, retrieve repository trees, and fetch file contents.
- **Indexing pipeline:** A bounded asynchronous executor runs indexing. Eligible files are filtered and split into Spring AI documents with repository, path, language, and chunk-index metadata.
- **PostgreSQL and pgvector:** JPA stores users, repositories, chat sessions, and messages. Spring AI's pgvector vector store stores embeddings and document metadata.
- **RAG and model calls:** The backend filters vector similarity search by repository, builds a prompt from retrieved code and the question, and streams the model response to the client.

## How It Works

1. **Authentication:** The user starts GitHub OAuth through Spring Security. After authorization, the backend stores the GitHub profile and an encrypted access token in PostgreSQL and creates a session.
2. **Repository synchronization:** The client requests the repository list. The backend uses the stored token to retrieve accessible repositories and upserts their metadata.
3. **Repository selection:** The user chooses a repository in the dashboard.
4. **Codebase ingestion:** Starting indexing queues an asynchronous task. The backend retrieves the selected repository's recursive Git tree and then fetches eligible file contents from GitHub.
5. **File processing:** The filter excludes generated/dependency directories, lockfiles, hidden files, unsupported extensions, and files over the configured size limit.
6. **Code chunking:** Spring AI's `TokenTextSplitter` splits each file into documents. The configured chunk-size value is converted approximately from characters to tokens; the configured overlap property is currently not wired into the chunker.
7. **Embedding generation:** Spring AI's pgvector store uses the configured OpenAI-compatible embedding model to vectorize document batches.
8. **Vector storage:** Vectors and document metadata are persisted in the pgvector store. The repository record tracks status, file progress, and chunk count.
9. **Question processing:** A user creates or opens a chat session for a repository and submits a question.
10. **Semantic retrieval:** The backend searches for up to eight similar chunks, constrained by repository ID.
11. **Answer generation:** Retrieved text and the question form the model prompt. The response is streamed over SSE, saved as a chat message, and accompanied by file references from the retrieved chunks.

## RAG Pipeline

RAG adds repository context to a model request at query time. It does not fine-tune or train the model on the connected repository.

```mermaid
flowchart TD
    A[GitHub repository tree] --> B[Fetch eligible file contents]
    B --> C[Filter by path, extension, and size]
    C --> D[Token-based chunking]
    D --> E[Attach repo, file, language, and chunk metadata]
    E --> F[Embedding model]
    F --> G[(PostgreSQL with pgvector)]
    Q[User question] --> H[Embed query and similarity search]
    G --> H
    H --> I[Filter by repository and select up to 8 chunks]
    I --> J[Build prompt with code context and question]
    J --> K[Chat model via OpenRouter]
    K --> L[Stream answer and source file references]
    L --> M[Persist assistant message and citations]
```

The ingestion path is: GitHub tree and file retrieval → allow/deny filtering → token splitting → document metadata → embedding and vector persistence. During chat, the question is embedded for similarity search, results are scoped to the selected repository, and retrieved text is supplied to the model. The current prompt is built from the current question and retrieved context; previously stored chat messages are displayed and persisted but are not added as conversation history to that model prompt.

The `app.indexing.chunk-overlap` property is declared in backend configuration but is not consumed by `CodeChunker`; no configured overlap is applied by project code. File references include a path, but the chunker does not currently add start/end line metadata, so line-specific citations are not available.

| Approach | What it does | Trade-off |
|---|---|---|
| Keyword search | Matches literal terms in text or source. | Fast and precise for known identifiers, but may miss synonyms or concepts expressed differently. |
| Vector semantic search | Retrieves chunks whose embeddings are similar to the query. | Finds related concepts without exact terms; retrieval quality depends on chunking, embeddings, and query relevance. |
| Retrieval-Augmented Generation | Supplies retrieved chunks to a language model to generate a grounded response. | Produces a natural-language synthesis with code context, but answers remain limited by retrieved evidence and model behavior. |

## Technology Stack

| Area | Technologies verified in the repository |
|---|---|
| Frontend | Next.js 16 App Router, React 19, TypeScript, Tailwind CSS 4, TanStack Query, shadcn-style component setup, Base UI primitives, Lucide icons |
| Backend | Java 21, Spring Boot 4.2, Spring Security, Spring Data JPA, Spring MVC, Hibernate via JPA, Spring AI 2.1 |
| GenAI | Spring AI OpenAI model integration pointed at OpenRouter; configured chat model `openai/gpt-4o-mini`; configured embedding model `openai/text-embedding-3-small`; RAG and vector similarity search |
| Database | PostgreSQL 16 container image with pgvector; JPA entities and Spring AI pgvector vector store |
| Authentication | GitHub OAuth2, server-side HTTP session cookie, encrypted GitHub access token |
| Infrastructure | Docker Compose for PostgreSQL, Dockerfile for backend image, Vercel URL for the live frontend supplied by the project owner |

The OpenRouter base URL and model identifiers are configured in `backend/src/main/resources/application.properties`. The model names are OpenAI-compatible identifiers routed through OpenRouter; the project does not call OpenAI's hosted API endpoint directly.

## Project Structure

```text
.
├── backend/
│   ├── pom.xml
│   ├── mvnw
│   ├── mvnw.cmd
│   └── src/
│       ├── main/
│       │   ├── java/com/codeintelligence/backend/
│       │   │   ├── config/
│       │   │   ├── controllers/
│       │   │   ├── dto/
│       │   │   ├── entity/
│       │   │   ├── exceptions/
│       │   │   ├── repository/
│       │   │   ├── security/
│       │   │   └── services/
│       │   │       ├── ai/
│       │   │       ├── github/
│       │   │       └── indexing/
│       │   └── resources/application.properties
│       └── test/java/com/codeintelligence/backend/
├── client/
│   ├── app/
│   │   ├── auth/callback/
│   │   ├── chat/[repoid]/
│   │   ├── dashboard/
│   │   │   ├── overview/
│   │   │   └── settings/
│   │   └── login/
│   ├── components/
│   │   ├── chat/
│   │   ├── dashboard/
│   │   ├── icons/
│   │   ├── layout/
│   │   ├── providers/
│   │   └── ui/
│   ├── hooks/
│   ├── lib/
│   ├── public/
│   ├── package.json
│   └── next.config.ts
├── docker/
│   └── postgres/init-extensions.sql
├── docker-compose.yml
└── README.md
```

`backend/src/main/java/.../controllers` exposes the REST API; `services/indexing` handles GitHub file ingestion and chunking; `services/ai` contains retrieval, prompt, citation, and streaming code; `entity` and `repository` implement relational persistence. In the client, `app` contains routes, `components` contains dashboard/chat UI, `hooks` manages client state, and `lib` contains API and streaming helpers. The root Compose file starts PostgreSQL with the required extensions initialized by the SQL file under `docker/postgres`.

## Database Architecture

The relational model contains four JPA entity tables: `users`, `repositories`, `chat_sessions`, and `chat_messages`. Their UUID relationship fields are managed as scalar columns in the entity classes; the code does not define JPA `@ManyToOne`/`@OneToMany` relationships. Application services enforce ownership when reading repositories and sessions.

```mermaid
erDiagram
    USERS {
        UUID id PK
        BIGINT github_id UK
        VARCHAR github_username UK
        TEXT encrypted_access_token
        VARCHAR token_scopes
    }
    REPOSITORIES {
        UUID id PK
        UUID user_id
        BIGINT github_repo_id
        VARCHAR full_name
        VARCHAR index_status
        INT files_total
        INT files_processed
        INT chunk_count
    }
    CHAT_SESSIONS {
        UUID id PK
        UUID user_id
        UUID repository_id
        VARCHAR title
    }
    CHAT_MESSAGES {
        UUID id PK
        UUID session_id
        VARCHAR role
        TEXT content
        TEXT citations_json
    }
    VECTOR_STORE {
        UUID id PK
        VECTOR embedding
        TEXT content
        JSON metadata
    }
    USERS ||..o{ REPOSITORIES : "user_id (logical)"
    USERS ||..o{ CHAT_SESSIONS : "user_id (logical)"
    REPOSITORIES ||..o{ CHAT_SESSIONS : "repository_id (logical)"
    CHAT_SESSIONS ||..o{ CHAT_MESSAGES : "session_id (logical)"
    REPOSITORIES ||..o{ VECTOR_STORE : "metadata repoId (logical)"
```

`users.github_id` and `users.github_username` are unique. `repositories` has a composite unique constraint on `(user_id, github_repo_id)` to prevent duplicate synced repositories per user. No explicit JPA indexes beyond these unique constraints are declared in the entity classes. The vector store is managed separately by Spring AI with schema initialization enabled; its documents include repository and file metadata used for filtering and references. The configured vector dimension is 1536, with HNSW indexing and cosine distance.

## API Documentation

All `/api/**` routes require an authenticated session except `GET /api/auth/login-url`. OAuth authorization and callback routes are handled by Spring Security. UUID placeholders in paths and query parameters are identifiers for records owned by the current user.

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| `GET` | `/api/auth/login-url` | Returns the GitHub OAuth authorization path. | Not required |
| `GET` | `/api/auth/me` | Returns the current authenticated user's profile. | Required |
| `POST` | `/api/auth/logout` | Invalidates the current session and clears the session cookie. | Required |
| `GET` | `/api/repos?refresh=true` | Synchronizes accessible GitHub repositories and returns stored repository records. Set `refresh=false` to list stored records without syncing. | Required |
| `GET` | `/api/repos/{id}` | Returns a repository owned by the current user. | Required |
| `POST` | `/api/repos/{id}/index` | Starts repository indexing and returns the repository response with HTTP `202 Accepted`. | Required |
| `GET` | `/api/repos/{id}/status` | Returns index state, file progress, chunk count, and any reported error. | Required |
| `POST` | `/api/chat/sessions` | Creates a chat session for an owned, indexed repository. Request requires `repositoryId`; `title` is optional. | Required |
| `GET` | `/api/chat/sessions?repositoryId={uuid}` | Lists chat sessions for an owned repository. | Required |
| `GET` | `/api/chat/sessions/{id}` | Returns messages for an owned chat session. | Required |
| `POST` | `/api/chat/sessions/{id}/messages` | Sends `{ "content": "..." }` and streams user/assistant events and tokens as `text/event-stream`. | Required |

The API is implemented in `AuthController`, `ReopController` (repository routes), and `ChatController`. OAuth initiation at `/oauth2/authorization/github` and callback handling are Spring Security routes, not controller endpoints.

## Getting Started

### Prerequisites

- Java 21 (the Maven build targets Java 21).
- Maven Wrapper included in `backend/` (no global Maven installation required).
- Node.js and npm. The repository does not pin a Node.js version; use a current version supported by Next.js 16.
- Docker with the Compose plugin for the local PostgreSQL/pgvector service.
- GitHub OAuth application credentials and an OpenRouter API key for end-to-end authentication and AI features.

### Clone the repository

```bash
git clone https://github.com/rekandlal/GenAI-Powered-Codebase-Intelligence-Platform.git
cd GenAI-Powered-Codebase-Intelligence-Platform
```

### Start PostgreSQL and pgvector

From the repository root:

```bash
docker compose up -d postgres
```

Compose exposes PostgreSQL on `localhost:5433` and persists data in a named Docker volume. The container initializes `vector`, `hstore`, and `uuid-ossp` extensions. The Compose credentials are for local development only; change them before using this setup beyond a local machine.

### Configure and run the backend

Set the required environment variables in the shell that will run the backend (see [Environment Configuration](#environment-configuration)). For example, in PowerShell:

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5433/genai_codebase_intelligence"
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "postgres"
$env:OPENROUTER_API_KEY = "your-openrouter-api-key"
$env:GITHUB_CLIENT_ID = "your-github-oauth-client-id"
$env:GITHUB_CLIENT_SECRET = "your-github-oauth-client-secret"
$env:TOKEN_ENCRYPTOR_PASSWORD = "replace-with-a-long-random-secret"
$env:TOKEN_ENCRYPTOR_SALT = "0123456789abcdef"
$env:FRONTEND_URL = "http://localhost:3000"
$env:CORS_ALLOWED_ORIGINS = "http://localhost:3000"

Set-Location backend
.\mvnw.cmd spring-boot:run
```

The backend listens on port `8080` by default. Register `http://localhost:3000/login/oauth2/code/github` as the GitHub OAuth callback for local development; the Next.js rewrite forwards this path to the backend.

### Configure and run the frontend

In another terminal, from the repository root:

```powershell
$env:BACKEND_URL = "http://localhost:8080"
Set-Location client
npm ci
npm run dev
```

Open [http://localhost:3000](http://localhost:3000). `BACKEND_URL` is read by `client/next.config.ts` to configure rewrites. If omitted, the client uses the deployed Render backend URL currently declared in that file, which is not the local backend.

### Optional: build the backend container

The backend Dockerfile builds and packages the application:

```bash
docker build -t genai-codebase-intelligence-backend ./backend
```

Supply the required environment variables and a reachable PostgreSQL instance when running the resulting image.

## Environment Configuration

No `.env.example` file is present. The backend reads the following variables through Spring configuration; the frontend reads `BACKEND_URL` in `next.config.ts`.

### Backend

| Variable | Purpose | Required | Safe example |
|---|---|---:|---|
| `DB_URL` | JDBC URL for PostgreSQL. | Yes | `jdbc:postgresql://localhost:5433/genai_codebase_intelligence` |
| `DB_USERNAME` | Database login name. | Yes | `postgres` |
| `DB_PASSWORD` | Database password. | Yes | `replace-with-local-db-password` |
| `OPENROUTER_API_KEY` | API key for Spring AI's OpenRouter-compatible model calls. | Yes | `your-openrouter-api-key` |
| `GITHUB_CLIENT_ID` | GitHub OAuth application client ID. | Yes | `your-github-client-id` |
| `GITHUB_CLIENT_SECRET` | GitHub OAuth application secret. | Yes | `your-github-client-secret` |
| `TOKEN_ENCRYPTOR_PASSWORD` | Password used by Spring's text encryptor for stored GitHub access tokens. | Yes | `replace-with-a-long-random-secret` |
| `TOKEN_ENCRYPTOR_SALT` | Hex salt supplied to Spring's text encryptor. | Yes | `0123456789abcdef` |
| `FRONTEND_URL` | Frontend origin and OAuth redirect base. Defaults to `http://localhost:3000`. | No | `http://localhost:3000` |
| `CORS_ALLOWED_ORIGINS` | Comma-separated allowed browser origins. Defaults to `http://localhost:3000`. | No | `http://localhost:3000` |
| `PORT` | Backend server port. Defaults to `8080`. | No | `8080` |

Use your own randomly generated encryption password and salt. Keep them stable and protected: changing them can prevent decryption of previously stored GitHub tokens. Do not commit any credential or production secret.

### Frontend

| Variable | Purpose | Required | Safe example |
|---|---|---:|---|
| `BACKEND_URL` | Destination for Next.js rewrites to `/api/*`, `/oauth2/*`, and `/login/oauth2/*`. Defaults to the Render URL declared in `client/next.config.ts`. | No for the deployed default; set for local backend development | `http://localhost:8080` |

The configured models are source-code settings rather than environment variables: `openai/gpt-4o-mini` for chat and `openai/text-embedding-3-small` for embeddings, routed through `https://openrouter.ai/api/v1`.

## Security Architecture

- Spring Security implements GitHub OAuth2 login and session-based authentication; protected API routes require an authenticated session.
- The session cookie is configured as `HttpOnly`, `Secure`, `SameSite=Lax`, and expires with the one-day session timeout. Local HTTP development may require browser/proxy settings consistent with this secure-cookie configuration.
- GitHub access tokens are encrypted before being saved and decrypted by the backend when calling GitHub.
- CORS allows configured origins and credentials. In the local setup, browser calls are proxied through Next.js to the backend.
- Repository and chat services check that requested records belong to the authenticated user.
- OAuth scopes requested include `read:user`, `user:email`, and `repo`; access is bounded by the scopes and GitHub permissions granted by the account.
- Secrets are read from environment variables and are not part of the tracked configuration.

**Important current limitation:** CSRF protection is explicitly disabled in `SecurityConfig`, while the application uses cookie-based sessions. Before deploying to a security-sensitive environment, assess and implement an appropriate CSRF defense for state-changing endpoints. Additional production hardening should include managed secret storage, encryption-key rotation planning, restrictive CORS origins, database access controls/backups, and security-focused integration tests. This project does not claim enterprise-grade security or production readiness.

## Error Handling and Reliability

- `GlobalExceptionHandler` maps not-found, bad-request, unauthorized, validation, and generic exceptions to JSON error responses with status, message, and timestamp.
- Repository indexing runs asynchronously and records `PENDING`, `INDEXING`, `READY`, or `FAILED` state, processed/total file counts, chunk count, and an error message.
- A file-fetch or chunk-processing exception is logged and that file is skipped; an outer indexing exception marks the repository as failed.
- A configurable fixed delay (50 ms by default) is inserted between file fetches to moderate GitHub API request frequency.
- The implementation does not show automatic retry/backoff for GitHub API rate-limit responses or transient model/database failures. The fixed delay is not a quota-aware rate-limit handler.
- The frontend displays index state and provides retry affordances for failed UI requests, but retrying does not itself guarantee that the backend operation succeeded.

## Development Status

Feature status is based on the code present in this repository. An implemented code path still depends on valid credentials, service availability, and deployment configuration.

| Component | Status |
|---|---|
| GitHub OAuth | Implemented |
| Repository synchronization | Implemented |
| Repository dashboard | Implemented |
| Code indexing | Implemented |
| Embedding generation | Implemented |
| Vector search | Implemented |
| RAG chat | Implemented |
| Source citations | Implemented as file references; line ranges are not currently populated |

## Roadmap

These are potential improvements, not claims about current functionality:

- Make chunking syntax-aware and apply configurable overlap; retain reliable source line ranges.
- Add hybrid keyword and vector retrieval, with relevance evaluation against representative code questions.
- Pass relevant prior chat turns into the model prompt while controlling context size.
- Add quota-aware GitHub rate-limit handling and carefully bounded retries for transient service errors.
- Improve observability for indexing, embedding, retrieval, and model failures.
- Expand automated tests to cover OAuth/session flows, repository ownership, indexing, vector retrieval, and streaming chat.
- Review CSRF protections and document a hardened deployment configuration.

## Testing

The backend currently contains a Spring Boot context-load test (`BackendApplicationTests.contextLoads`). Maven's test command runs the backend test suite:

```bash
cd backend
./mvnw test
```

On Windows PowerShell, use:

```powershell
Set-Location backend
.\mvnw.cmd test
```

The client provides an ESLint script and a Next.js production build:

```bash
cd client
npm ci
npm run lint
npm run build
```

The repository does not include dedicated frontend unit or end-to-end test scripts, and no test coverage percentage is claimed.

## Contributing

Contributions and focused bug reports are welcome.

1. Fork the repository and create a branch from `main` for your change.
2. Keep changes scoped, follow the existing Java/TypeScript conventions, and avoid committing credentials or generated build artifacts.
3. Run the relevant backend tests and frontend lint/build commands.
4. Open a pull request with a concise summary, motivation, verification performed, and screenshots for user-visible changes when available.

For substantial changes, open an issue first to discuss the intended behavior and approach.

## License

No `LICENSE` file is present in this repository. The project license has not yet been specified.

## Author

**Abhishek Vishwakarma**

- GitHub: [@rekandlal](https://github.com/rekandlal)
- LinkedIn: [Abhishek Vishwakarma](https://linkedin.com/in/abhishekh-vishwakarma-13aa1b297/)

Built to help developers spend less time locating code and more time understanding how it works.
