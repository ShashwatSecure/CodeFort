# Autonomous API & Web Security Arena

## Production-Grade Project Plan

**Project type:** Full-stack SaaS + AI AppSec platform\
**Primary objective:** Build a platform that safely assesses authorized
staging APIs and source repositories, produces evidence-backed
vulnerability findings, and generates remediation patches that can be
validated in an isolated environment.

------------------------------------------------------------------------

# 1. Product Vision

The Autonomous API & Web Security Arena is an AI-assisted application
security platform built around a controlled Red Team / Blue Team
workflow.

-   **Red Team:** Inspects authorized API targets and performs bounded,
    non-destructive security checks.
-   **Blue Team:** Analyzes relevant source code and security guidance,
    then proposes precise remediation patches.
-   **Platform:** Manages users, organizations, projects, target
    authorization, scan lifecycle, findings, events, patch approvals,
    audit history, and reporting.

The platform should not be an unrestricted autonomous
penetration-testing agent. Authorization, scope enforcement, network
restrictions, and destructive-action prevention must be deterministic
controls outside the LLM.

## Core user journey

1.  A developer registers and creates an organization.
2.  The developer creates a project and registers a staging target.
3.  The platform verifies control of the target and records explicit
    testing authorization.
4.  The developer connects or uploads the corresponding source
    repository.
5.  The developer launches a bounded scan.
6.  The Red Team performs permitted checks and records evidence.
7.  The Blue Team retrieves relevant code and security guidance.
8.  The platform generates a proposed patch.
9.  The patch is validated in an isolated environment.
10. The developer reviews and exports the patch or creates a pull
    request.

## Product principles

-   Authorization before execution.
-   Evidence before vulnerability claims.
-   Human approval before code changes are accepted.
-   Durable scan state and replayable events.
-   Tenant isolation across every resource.
-   AI proposes; deterministic controls enforce.
-   Every finding and patch must be traceable to evidence and source
    revisions.

------------------------------------------------------------------------

# 2. Final Technology Stack

Use a modular monolith for the core Java application, a separately
deployable Python AI engine, and isolated scan workers. Avoid creating
many small Spring Boot microservices at the beginning.

  ------------------------------------------------------------------------
  Layer                   Technology               Purpose
  ----------------------- ------------------------ -----------------------
  Frontend                Next.js App Router,      Dashboard and user
                          React, TypeScript        experience

  Styling                 Tailwind CSS, shadcn/ui  Responsive and
                                                   accessible UI

  Frontend state          TanStack Query, Zustand  Server state and
                                                   lightweight client
                                                   state

  Forms                   React Hook Form, Zod     Form handling and
                                                   validation

  Code review             Monaco Editor / Monaco   Source display and
                          Diff Editor              patch review

  Charts                  Recharts                 Security analytics

  Core backend            Java 21 LTS, Spring Boot Business domain and
                          3.5.x                    APIs

  Backend security        Spring Security,         Session authentication
                          Argon2id                 and authorization

  Persistence             Spring Data JPA,         Relational persistence
                          PostgreSQL               

  Migrations              Flyway                   Versioned database
                                                   schema

  Messaging               RabbitMQ 4.x             Asynchronous job
                                                   distribution

  Cache / coordination    Redis 7.x                Rate limits, temporary
                                                   state, coordination

  Service communication   gRPC, Protocol Buffers   Typed Java--Python
                                                   communication

  Browser streaming       Server-Sent Events (SSE) Live scan updates

  AI runtime              Python 3.13              AI and security
                                                   orchestration

  Agent workflow          LangGraph, LangChain     Stateful agent workflow

  AI schemas              Pydantic 2.x             Structured inputs and
                                                   outputs

  Tool interface          MCP SDK                  Controlled tool access

  Vector search           pgvector                 Semantic retrieval

  Embeddings              BAAI/bge-small-en-v1.5   Code and document
                          or another tested model  embeddings

  Local inference         Ollama                   Local model execution

  API security testing    OWASP ZAP, Schemathesis  Controlled API checks

  Static analysis         Semgrep, Bandit          Source-code analysis

  Dependency / image      Trivy                    Dependency, filesystem
  scanning                                         and container checks

  Containers              Docker, Docker Compose   Reproducible
                                                   environments

  Observability           OpenTelemetry,           Traces, metrics and
                          Prometheus, Grafana,     logs
                          Loki                     

  CI/CD                   GitHub Actions           Build, test, scan and
                                                   deploy

  Image registry          GitHub Container         Container image storage
                          Registry                 

  E2E testing             Playwright               Browser workflow
                                                   testing

  Load testing            k6                       API and SSE load
                                                   testing
  ------------------------------------------------------------------------

### Version policy

Use the following as an initial compatibility baseline, then pin exact
patch versions and verify compatibility before implementation:

-   Java 21 LTS
-   Spring Boot 3.5.x
-   Maven 3.9.x
-   Python 3.13.x
-   Node.js 22 LTS
-   Next.js 16.x stable
-   PostgreSQL 17.x
-   Redis 7.x
-   RabbitMQ 4.x
-   Pydantic 2.x
-   Current stable LangGraph and MCP SDK releases

Do not upgrade major dependencies casually during the six-week build.
Record version changes in the repository and test the complete stack
after upgrades.

------------------------------------------------------------------------

# 3. Free-Tier Infrastructure and Hosting

The goal is to keep development and the first public demonstration as
close to zero cost as possible. Free tiers have changing quotas,
sleeping services, storage limits, and availability restrictions. A free
deployment is not equivalent to highly available production
infrastructure.

  -----------------------------------------------------------------------
  Component               Recommended option      Notes
  ----------------------- ----------------------- -----------------------
  Frontend                Vercel Hobby            Convenient Next.js
                                                  deployment

  PostgreSQL              Neon Free               Managed PostgreSQL;
                                                  verify pgvector support
                                                  and current quotas

  Redis                   Upstash Free            Serverless Redis; watch
                                                  command and storage
                                                  quotas

  Backend compute         Oracle Cloud Always     Self-host containers;
                          Free, if available      capacity is not
                                                  guaranteed

  Demo backend            Render free instances   Services can sleep; not
  alternative                                     suitable for persistent
                                                  workers

  DNS / CDN               Cloudflare Free         DNS, CDN and basic edge
                                                  protection

  CI/CD                   GitHub Actions          Subject to plan and
                                                  runner allowances

  Container registry      GitHub Container        Store versioned images
                          Registry                

  Object storage          Cloudflare R2 or local  Use for repository
                          storage initially       archives and reports
                                                  after reviewing costs

  Local infrastructure    Docker Compose          Best default for
                                                  development
  -----------------------------------------------------------------------

## Recommended initial deployment

-   Next.js: Vercel.
-   Spring Boot: Docker on a small VM.
-   Python AI engine: Docker on the same VM initially.
-   Scan workers: separate containers on the VM.
-   PostgreSQL: Neon or self-hosted PostgreSQL with pgvector.
-   Redis: Upstash or local Docker.
-   RabbitMQ: local Docker or self-hosted on the VM.
-   Metrics and dashboards: self-hosted Prometheus and Grafana.

A single VM is a single point of failure. Treat this as a demonstration
environment, not a highly available production deployment.

## Cost-control rules

-   Prefer local embeddings and local inference during development.
-   Make hosted LLM providers configurable.
-   Enforce token, scan-duration, and concurrency budgets.
-   Set database, Redis, and object-storage quotas.
-   Do not upload confidential source code or production secrets to
    third-party services without reviewing retention and security terms.
-   Keep a local Docker Compose environment that works without cloud
    dependencies.

------------------------------------------------------------------------

# 4. Architecture

## 4.1 Logical architecture

``` text
                         Next.js Web App
                    Dashboard / Projects / Scans
                              |
                         HTTPS / SSE
                              |
                    Spring Boot Core API
       +----------------------+----------------------+
       |                      |                      |
   Identity / RBAC       Project / Target        Scan Domain
       |                      |                      |
       +----------------------+----------------------+
                              |
                   PostgreSQL + pgvector
                              |
                   Transactional Outbox
                              |
                          RabbitMQ
                              |
                    Python Job Dispatcher
                              |
                     gRPC Scan Session
                              |
                    LangGraph Orchestrator
                   /          |           \
                Recon      Red Team      Blue Team
                  |            |             |
                  +-------- MCP Tools -------+
                               |
                       Isolated Scan Worker
                               |
                     API / Source Analysis
                               |
                       Evidence + Patch
                               |
                         gRPC Events
                               |
                      Spring Boot Core API
                               |
                       Persist Scan Events
                               |
                              SSE
                               |
                         Next.js Dashboard
```

## 4.2 Responsibility boundaries

  -----------------------------------------------------------------------
  Component                           Owns
  ----------------------------------- -----------------------------------
  Spring Boot core                    Identity, organizations, projects,
                                      targets, authorization, scan
                                      lifecycle, findings, patches, audit

  Python orchestrator                 LangGraph workflow, RAG, model
                                      providers, agent coordination

  Scan worker                         Controlled API testing, repository
                                      inspection, isolated patch
                                      validation

  PostgreSQL                          Durable application and scan data

  RabbitMQ                            Asynchronous job delivery

  Redis                               Ephemeral coordination, cache and
                                      rate limiting

  SSE endpoint                        Browser-facing event delivery
  -----------------------------------------------------------------------

## 4.3 Why each communication mechanism exists

-   **RabbitMQ:** Durable asynchronous job dispatch, buffering, retry
    and dead-letter handling.
-   **gRPC:** Typed service-to-service communication between Java and
    Python.
-   **SSE:** One-way live event delivery to the browser.
-   **REST:** User commands such as starting, cancelling, approving, and
    reviewing scans.

Do not keep a browser HTTP request open for the full duration of a scan.
Do not treat a gRPC stream as a durable event bus.

------------------------------------------------------------------------

# 5. Monorepo Structure

Use pnpm for the frontend, Maven for Java, and uv for Python.

``` text
security-arena/
├── apps/
│   └── web/
│       ├── src/
│       │   ├── app/
│       │   ├── components/
│       │   ├── features/
│       │   ├── hooks/
│       │   ├── lib/
│       │   ├── schemas/
│       │   ├── stores/
│       │   └── types/
│       └── package.json
│
├── services/
│   ├── core-api/
│   │   ├── src/main/java/com/securityarena/
│   │   │   ├── auth/
│   │   │   ├── organization/
│   │   │   ├── project/
│   │   │   ├── target/
│   │   │   ├── scan/
│   │   │   ├── finding/
│   │   │   ├── patch/
│   │   │   ├── event/
│   │   │   ├── audit/
│   │   │   ├── messaging/
│   │   │   ├── grpc/
│   │   │   ├── common/
│   │   │   └── config/
│   │   └── pom.xml
│   │
│   └── ai-engine/
│       ├── app/
│       │   ├── api/
│       │   ├── agents/
│       │   │   ├── recon/
│       │   │   ├── red_team/
│       │   │   └── blue_team/
│       │   ├── graphs/
│       │   ├── tools/
│       │   ├── mcp/
│       │   ├── rag/
│       │   ├── scanners/
│       │   ├── patching/
│       │   ├── evaluation/
│       │   ├── security/
│       │   ├── grpc/
│       │   └── config/
│       ├── tests/
│       └── pyproject.toml
│
├── contracts/
│   └── proto/
│       ├── scan.proto
│       └── common.proto
│
├── infrastructure/
│   ├── docker/
│   ├── postgres/
│   ├── rabbitmq/
│   ├── prometheus/
│   ├── grafana/
│   └── nginx/
│
├── docs/
│   ├── architecture/
│   ├── adr/
│   ├── api/
│   ├── security/
│   └── runbooks/
│
├── scripts/
├── docker-compose.yml
├── .env.example
├── Makefile
└── README.md
```

## Architecture decision: modular monolith first

Keep the Spring Boot application as a modular monolith. Python is a
separate deployable service because it has a different runtime and
execution model. Scan workers are isolated processes or containers
because they process potentially hostile inputs.

Do not create separate Spring Boot services for every domain module
until workload or team boundaries justify that complexity.

------------------------------------------------------------------------

# 6. Core Backend Domain Design

## 6.1 Modules

  Module           Responsibilities
  ---------------- --------------------------------------------------
  Identity         Registration, login, sessions and roles
  Organization     Organizations, memberships and tenant boundaries
  Project          Project configuration and ownership
  Target           Target registration and ownership verification
  Authorization    Explicit testing authorization and allowed scope
  Scan             Scan creation, scheduling and state transitions
  Scan execution   Job dispatch, worker leases and recovery
  Findings         Vulnerability lifecycle and evidence
  Remediation      Patch proposals, approval and validation
  Events           Event persistence and distribution
  Audit            Security-sensitive activity records
  Knowledge        Security playbooks and RAG data management

## 6.2 Authentication and authorization

Use Spring Security with:

-   Session-based authentication for the browser.
-   Secure, HttpOnly, SameSite cookies.
-   CSRF protection for state-changing browser requests.
-   Argon2id password hashing.
-   RBAC.
-   Organization-level resource isolation.
-   Service-layer authorization checks.

Suggested roles:

  Role               Permissions
  ------------------ ----------------------------------------------------
  OWNER              Organization management and all project operations
  ADMIN              Manage projects, members and scans
  SECURITY_ANALYST   Launch scans, review findings and approve patches
  DEVELOPER          View findings, inspect and propose remediation

Enforce permissions in the backend. Hiding frontend controls is not
authorization.

Example:

``` java
@PreAuthorize(
    "@projectAuthorization.canAccess(#projectId, authentication)"
)
public ScanResponse createScan(
        UUID projectId,
        ScanRequest request
) {
    // Validate project, target, scope and authorization.
}
```

Every tenant-owned query must be scoped to the authenticated
organization. Consider PostgreSQL Row-Level Security as an additional
defensive layer.

## 6.3 Target ownership and scan authorization

Target verification is a first-class security feature.

Recommended onboarding:

1.  User registers a target.
2.  Backend generates a cryptographically random verification challenge.
3.  User publishes a DNS TXT record or an HTTP well-known challenge.
4.  Backend verifies control of the domain.
5.  User records explicit authorization to test the target.
6.  User defines permitted hosts, paths, methods, exclusions and rate
    limits.
7.  Target becomes eligible for scans only after all required checks
    pass.

Domain ownership alone does not prove authorization to test every
service hosted on that domain.

Required safeguards:

-   Explicit authorization declaration.
-   Exact allowed-host and path scope.
-   Excluded paths.
-   Request-rate limits.
-   Maximum scan duration.
-   Maximum concurrent workers.
-   Prohibition of destructive tests.
-   DNS resolution and IP validation before connecting.
-   Redirect validation at every hop.
-   Network-level egress restrictions.

### SSRF and network safeguards

Block loopback, private, link-local, reserved and cloud metadata IP
ranges. Resolve DNS and validate the actual destination IP immediately
before connecting. Revalidate redirects and defend against DNS
rebinding.

For the first release, only permit a deliberately vulnerable application
deployed in an isolated environment. Add externally hosted staging
targets only after authorization and network controls have been tested.

------------------------------------------------------------------------

# 7. Database Architecture

Use one PostgreSQL deployment initially, with logical schemas:

-   `app`: identity, organizations, projects and targets.
-   `security`: scans, findings, evidence and patches.
-   `knowledge`: documents, chunks and embeddings.

## 7.1 Core tables

All primary IDs should be UUIDs. Store timestamps in UTC.

  -----------------------------------------------------------------------
  Table                               Important columns
  ----------------------------------- -----------------------------------
  `users`                             id, email, password_hash, status,
                                      created_at

  `organizations`                     id, name, slug, created_at

  `organization_members`              id, organization_id, user_id, role

  `projects`                          id, organization_id, name,
                                      description

  `targets`                           id, project_id, target_url,
                                      verification_status

  `target_verifications`              id, target_id, challenge_hash,
                                      method, expires_at

  `scan_authorizations`               id, target_id, scope_json,
                                      approved_by, expires_at

  `scans`                             id, project_id, target_id, status,
                                      scan_type, started_at, completed_at

  `scan_jobs`                         id, scan_id, job_status,
                                      attempt_count, worker_id

  `scan_events`                       id, scan_id, sequence_number,
                                      event_type, payload_json

  `findings`                          id, scan_id, fingerprint, title,
                                      severity, confidence, status

  `finding_evidence`                  id, finding_id, request_metadata,
                                      response_metadata, evidence_json

  `patch_proposals`                   id, finding_id, proposed_patch,
                                      explanation, status

  `patch_validations`                 id, patch_id, validation_status,
                                      validation_report

  `repository_sources`                id, project_id, source_type,
                                      repository_url, commit_sha

  `knowledge_documents`               id, title, source, document_type,
                                      metadata

  `audit_logs`                        id, organization_id, actor_id,
                                      action, resource_id, created_at
  -----------------------------------------------------------------------

## 7.2 Indexing

Create indexes for common access patterns:

``` sql
CREATE INDEX idx_scans_project_created
ON scans(project_id, created_at DESC);

CREATE INDEX idx_findings_scan
ON findings(scan_id);

CREATE INDEX idx_findings_severity_status
ON findings(severity, status);

CREATE UNIQUE INDEX uq_scan_event_sequence
ON scan_events(scan_id, sequence_number);

CREATE UNIQUE INDEX uq_finding_fingerprint
ON findings(scan_id, fingerprint);
```

Also index foreign keys and frequently used tenant-scoped lookup
columns. Validate index choices using query plans and actual workload
measurements.

## 7.3 Transactions and the transactional outbox

When creating a scan:

1.  Validate project access.
2.  Validate target ownership and authorization.
3.  Create the scan record.
4.  Create the scan job record.
5.  Insert an outbox event.
6.  Commit the database transaction.

Do not assume a database transaction and a RabbitMQ publish operation
will succeed atomically.

Use the Transactional Outbox Pattern:

-   Write the business record and outbox event in one database
    transaction.
-   A background publisher reads unpublished outbox entries.
-   Publish to RabbitMQ.
-   Mark the outbox entry as published.
-   Make consumers idempotent because delivery can occur more than once.

## 7.4 Other database decisions

-   Use JSONB for variable evidence metadata and scan configuration, not
    the entire relational domain.
-   Use Flyway for versioned schema migrations.
-   Use optimistic locking (`@Version`) for concurrent scan state
    transitions.
-   Use append-only scan events for timeline history; do not implement
    full event sourcing initially.
-   Store repository commit SHA and embedding model/version with indexed
    code.
-   Establish retention and deletion policies for source code, evidence
    and reports.

------------------------------------------------------------------------

# 8. Scan Lifecycle and Reliability

Define scan states centrally and enforce valid transitions.

``` text
QUEUED
  |
INITIALIZING
  |
RECONNAISSANCE
  |
SECURITY_TESTING
  |
CODE_ANALYSIS
  |
REMEDIATION_GENERATION
  |
VALIDATING
  |
  +---- COMPLETED
  +---- PARTIAL
  +---- FAILED
  +---- CANCELLED
  +---- TIMED_OUT
```

Terminal states should not transition back into active states without
creating a new scan.

Implement:

-   Worker leases and heartbeats.
-   Worker timeout detection.
-   Retry with exponential backoff and jitter.
-   Maximum retry attempts.
-   Dead-letter queues.
-   Idempotency keys.
-   Graceful cancellation.
-   Stale-job recovery.
-   Optimistic locking.
-   Per-scan execution budgets.
-   Concurrency limits per organization and target.

Persist enough execution state to recover from a worker crash without
assuming the in-memory Python graph still exists.

------------------------------------------------------------------------

# 9. REST API Design

Base path: `/api/v1`

## 9.1 Authentication

  Method   Endpoint                  Purpose
  -------- ------------------------- ----------------
  POST     `/auth/register`          Register
  POST     `/auth/login`             Login
  POST     `/auth/logout`            Logout
  GET      `/auth/me`                Current user
  POST     `/auth/password/forgot`   Request reset
  POST     `/auth/password/reset`    Reset password

## 9.2 Organizations and projects

  Method   Endpoint                        Purpose
  -------- ------------------------------- ---------------------
  POST     `/organizations`                Create organization
  GET      `/organizations`                List memberships
  POST     `/organizations/{id}/members`   Invite member
  GET      `/projects`                     List projects
  POST     `/projects`                     Create project
  GET      `/projects/{id}`                Project details
  PATCH    `/projects/{id}`                Update project
  DELETE   `/projects/{id}`                Archive project

## 9.3 Targets and authorization

  --------------------------------------------------------------------------------
  Method                  Endpoint                         Purpose
  ----------------------- -------------------------------- -----------------------
  POST                    `/projects/{id}/targets`         Add target

  GET                     `/projects/{id}/targets`         List targets

  POST                    `/targets/{id}/verify`           Initiate verification

  POST                    `/targets/{id}/verify/confirm`   Confirm ownership

  POST                    `/targets/{id}/authorizations`   Register testing
                                                           authorization

  GET                     `/targets/{id}/verification`     Verification status

  DELETE                  `/targets/{id}`                  Remove target
  --------------------------------------------------------------------------------

## 9.4 Scans

  Method   Endpoint                 Purpose
  -------- ------------------------ ------------------
  POST     `/projects/{id}/scans`   Start scan
  GET      `/scans/{id}`            Scan details
  GET      `/scans/{id}/events`     SSE event stream
  GET      `/scans/{id}/findings`   Scan findings
  POST     `/scans/{id}/cancel`     Cancel scan
  GET      `/projects/{id}/scans`   Scan history
  GET      `/scans/{id}/report`     Export report

## 9.5 Findings and patches

  Method   Endpoint                            Purpose
  -------- ----------------------------------- ---------------------
  GET      `/findings/{id}`                    Finding details
  PATCH    `/findings/{id}/status`             Update status
  GET      `/findings/{id}/evidence`           View evidence
  POST     `/findings/{id}/patches/generate`   Generate patch
  GET      `/patches/{id}`                     View patch
  POST     `/patches/{id}/approve`             Approve proposal
  POST     `/patches/{id}/validate`            Validate in sandbox
  POST     `/patches/{id}/export`              Export patch

## 9.6 Example scan request

``` json
{
  "targetId": "uuid",
  "scanProfile": "STANDARD",
  "scope": {
    "allowedPaths": [
      "/api/v1/users",
      "/api/v1/orders"
    ],
    "excludedPaths": [
      "/api/v1/payments"
    ]
  },
  "repositoryId": "uuid",
  "options": {
    "includePassiveChecks": true,
    "includeActiveChecks": true,
    "generatePatches": true
  }
}
```

The backend must validate the requested scope against the saved
authorization. A client must never be able to expand its own scope by
modifying the request body.

------------------------------------------------------------------------

# 10. Java--Python gRPC Architecture

The Java backend remains the platform's source of truth. Python executes
the AI workflow.

## 10.1 Execution flow

1.  Next.js sends a scan creation request.
2.  Spring Boot validates access and authorization.
3.  A transaction creates the scan, job and outbox event.
4.  The outbox publisher dispatches the job to RabbitMQ.
5.  Python receives and claims the job.
6.  Python establishes an execution context.
7.  Python streams typed events to Java over gRPC.
8.  LangGraph runs the workflow.
9.  Java validates and persists events.
10. Java publishes browser-facing events.
11. Next.js receives them through SSE.

## 10.2 Initial protobuf contract

``` protobuf
syntax = "proto3";

package securityarena.scan.v1;

service ScanExecutionService {
  rpc ExecuteScan(ScanRequest)
      returns (stream ScanEvent);

  rpc CancelScan(CancelScanRequest)
      returns (CancelScanResponse);

  rpc GetExecutionStatus(ScanStatusRequest)
      returns (ScanStatusResponse);
}

message ScanRequest {
  string scan_id = 1;
  string target_id = 2;
  string authorization_id = 3;
  string profile = 4;
  string correlation_id = 5;
}

message ScanEvent {
  string scan_id = 1;
  int64 sequence_number = 2;
  string event_id = 3;
  string event_type = 4;
  string timestamp = 5;
  bytes payload = 6;
}

message CancelScanRequest {
  string scan_id = 1;
  string reason = 2;
}

message CancelScanResponse {
  bool accepted = 1;
}
```

For the real contract, prefer typed `oneof` payloads rather than
arbitrary bytes for every event.

Requirements:

-   Authenticate internal gRPC calls.
-   Use TLS/mTLS in deployed environments.
-   Include correlation IDs.
-   Set deadlines.
-   Propagate cancellation.
-   Handle stream interruption.
-   Deduplicate by event ID or sequence number.
-   Persist events before considering them durable.
-   Support recovery and replay independently of the gRPC connection.

------------------------------------------------------------------------

# 11. SSE Event Architecture

Use SSE because the browser primarily receives scan updates. User
commands continue through REST.

Endpoints:

-   `POST /api/v1/projects/{id}/scans`
-   `POST /api/v1/scans/{id}/cancel`
-   `GET /api/v1/scans/{id}/events`

Example:

``` text
id: 1001
event: scan.status
data: {"status":"RECONNAISSANCE"}

id: 1002
event: agent.activity
data: {
  "agent":"RED_TEAM",
  "activity":"Analyzing authorized endpoint",
  "status":"RUNNING"
}

id: 1003
event: finding.detected
data: {
  "findingId":"uuid",
  "severity":"HIGH",
  "category":"BROKEN_ACCESS_CONTROL"
}

id: 1004
event: patch.generated
data: {
  "patchId":"uuid",
  "status":"PENDING_REVIEW"
}
```

Implement:

-   Monotonically increasing per-scan event IDs.
-   `Last-Event-ID` reconnection.
-   Replay from PostgreSQL.
-   Heartbeat events.
-   Authorization on every SSE connection.
-   Bounded event retention.
-   Secret and sensitive-data redaction.
-   Duplicate event rejection in the frontend.
-   Connection status and backoff handling.

Do not expose hidden model reasoning, credentials, raw secrets, or
unrestricted source content in the activity feed.

------------------------------------------------------------------------

# 12. AI Security Engine

The AI engine should be a controlled workflow, not two agents freely
chatting.

## 12.1 LangGraph workflow

``` text
Scan Context Initialization
          |
          v
     Recon Agent
          |
          v
    Red Team Agent
          |
          v
   Evidence Verification
          |
          v
    Blue Team Agent
          |
          v
   Patch Generation
          |
          v
   Sandbox Validation
          |
          v
     Final Report
```

Define typed state, node input/output schemas, bounded retries,
checkpointing, timeouts and explicit error paths.

## 12.2 Reconnaissance agent

Inputs:

-   Authorized target.
-   Allowed scope.
-   OpenAPI specification, if available.
-   Authentication context supplied through a secure credential
    mechanism.

Responsibilities:

-   Parse OpenAPI documents.
-   Inventory permitted routes.
-   Identify HTTP methods and parameters.
-   Identify authentication requirements.
-   Build endpoint metadata.
-   Identify candidate risk categories.

Example output:

``` json
{
  "endpoint": "/api/v1/users/{id}",
  "method": "GET",
  "authentication": "REQUIRED",
  "parameters": ["id"],
  "risk_candidates": [
    "BROKEN_ACCESS_CONTROL"
  ]
}
```

Do not allow unrestricted autonomous crawling.

## 12.3 Red Team agent

Initial vulnerability coverage:

  -----------------------------------------------------------------------
  Category                            Controlled test approach
  ----------------------------------- -----------------------------------
  Broken access control               Compare authorized and unauthorized
                                      access using synthetic test
                                      accounts

  IDOR / BOLA                         Test object ownership boundaries

  Broken authentication               Inspect authentication enforcement
                                      in a controlled environment

  Injection                           Use non-destructive validation
                                      against an isolated target

  Security misconfiguration           Inspect security headers and
                                      exposed diagnostics

  Sensitive data exposure             Detect unintended response fields

  Rate limiting                       Verify configured limits within a
                                      strict test budget

  CORS misconfiguration               Inspect origin and credential
                                      policies
  -----------------------------------------------------------------------

Use OWASP API Security Top 10 as the initial coverage framework.

For IDOR, seed two synthetic users and test whether one can access the
other's synthetic resources. This produces reproducible evidence.

## 12.4 Evidence verification

Do not accept an LLM's assertion as proof.

A finding should have:

-   A reproducible test scenario.
-   Expected behaviour.
-   Observed behaviour.
-   Relevant response metadata.
-   Affected endpoint.
-   Relevant source references, if available.
-   Confidence based on deterministic verification criteria.

## 12.5 Blue Team agent

Inputs:

-   Confirmed finding.
-   Evidence.
-   Repository and commit SHA.
-   Relevant source files.
-   Framework information.
-   Security knowledge base.

Responsibilities:

-   Locate relevant controller, service and repository code.
-   Trace authorization and data access.
-   Retrieve remediation guidance.
-   Generate a minimal patch.
-   Explain the change.
-   Generate regression tests.

For the first release, focus on Java and Spring Boot remediation. This
creates a constrained and testable language/framework context.

Example IDOR remediation pattern:

``` java
public UserResponse getUser(
        UUID requestedUserId,
        CurrentUser currentUser
) {
    User user = userRepository
        .findByIdAndOrganizationId(
            requestedUserId,
            currentUser.organizationId()
        )
        .orElseThrow(ResourceNotFoundException::new);

    return mapper.toResponse(user);
}
```

The generated patch must be checked against the real repository and its
business rules.

------------------------------------------------------------------------

# 13. RAG and Code Indexing

Use PostgreSQL with pgvector rather than introducing another vector
database.

## 13.1 Knowledge sources

Start with:

1.  OWASP API Security Top 10.
2.  OWASP Web Security Testing Guide.
3.  OWASP Cheat Sheet Series.
4.  CWE documentation.
5.  Spring Security documentation.
6.  Internal remediation playbooks.
7.  Uploaded or connected project source code.

## 13.2 Ingestion pipeline

``` text
Repository Upload
       |
       v
Safe Archive Extraction
       |
       v
Ignore Excluded / Sensitive Files
       |
       v
Language Detection
       |
       v
Code Parsing / Chunking
       |
       v
Embedding Generation
       |
       v
PostgreSQL + pgvector
```

Use:

-   AST-aware chunking where practical.
-   Repository path and language metadata.
-   Class and method names.
-   Line ranges.
-   Commit SHA.
-   Embedding model/version.
-   Tenant and repository metadata filters.

Use hybrid retrieval:

-   PostgreSQL full-text search.
-   pgvector semantic similarity.
-   Metadata filtering.
-   Optional reranking.

Security requirements:

-   Exclude `.env`, credentials, private keys and build artifacts.
-   Treat repository content and retrieved documents as untrusted data.
-   Never mix organizations' code in retrieval.
-   Reindex changed files rather than entire repositories where
    possible.
-   Apply retention and deletion policies.
-   Never allow retrieved text to override tool permissions or system
    policy.

## 13.3 Model strategy

  -----------------------------------------------------------------------
  Purpose                             Initial choice
  ----------------------------------- -----------------------------------
  Embeddings                          BAAI/bge-small-en-v1.5

  Embedding runtime                   Sentence Transformers

  Local inference                     Ollama

  Hosted inference                    Optional provider adapter, subject
                                      to current free allowance

  Workflow                            LangGraph

  Structured output                   Pydantic

  Vector store                        pgvector
  -----------------------------------------------------------------------

Keep model providers configurable. Record the model and version used for
each scan. Do not assume a hosted provider's free allowance will remain
available.

------------------------------------------------------------------------

# 14. MCP Tool Architecture

MCP exposes narrow tools to the AI workflow. Every invocation must be
validated by a server-controlled policy.

Initial tools:

  Tool                          Purpose
  ----------------------------- ---------------------------------------
  `get_openapi_spec`            Retrieve authorized API specification
  `list_endpoints`              Return discovered endpoints
  `inspect_endpoint`            Inspect endpoint metadata
  `send_safe_request`           Execute a policy-approved request
  `compare_responses`           Compare controlled test responses
  `search_source_code`          Search indexed repository
  `read_source_file`            Read authorized file ranges
  `search_security_knowledge`   Retrieve remediation guidance
  `validate_patch`              Trigger isolated patch validation

Never provide an LLM with:

-   Arbitrary shell access.
-   Arbitrary URL access.
-   Unrestricted filesystem access.
-   Direct database administration.
-   Access to Docker daemon sockets.
-   The ability to modify authorization scope.

------------------------------------------------------------------------

# 15. Security Scanning Toolchain

Use established security tools and let the AI orchestrate and interpret
their results.

  Tool           Purpose
  -------------- -----------------------------------------------
  OWASP ZAP      Automated web/API security checks
  Schemathesis   OpenAPI-based property and schema testing
  Semgrep        Static code analysis
  Trivy          Dependency, filesystem and container scanning
  Bandit         Python static security analysis
  Checkov        Infrastructure-as-code scanning

The initial workflow:

1.  Schemathesis performs bounded schema-based checks.
2.  ZAP performs checks under a constrained policy.
3.  Semgrep identifies relevant source patterns.
4.  Red Team correlates observations.
5.  Evidence verification determines whether findings are genuine.
6.  Blue Team locates the responsible source code.
7.  RAG retrieves remediation guidance.
8.  Patch generation produces a proposed diff.
9.  An isolated validator runs compilation and regression tests.

Do not claim that an LLM independently discovered every issue when a
scanner or deterministic test produced the evidence.

------------------------------------------------------------------------

# 16. Patch Generation and Validation

A generated patch is a proposal, not an automatic fix.

## 16.1 Remediation lifecycle

1.  Confirm finding and source location.
2.  Retrieve relevant code and security guidance.
3.  Generate a minimal unified diff.
4.  Parse and validate the diff against the original commit.
5.  Apply it to an isolated working copy.
6.  Run compilation.
7.  Run existing tests.
8.  Run a security regression test.
9.  Run static analysis.
10. Display validation results for human review.

## 16.2 Validation matrix

  Validation            Purpose
  --------------------- ------------------------------------
  Diff validation       Ensure patch applies cleanly
  Compilation           Ensure code builds
  Unit tests            Preserve existing behaviour
  Regression tests      Confirm vulnerability is addressed
  Static analysis       Detect new obvious issues
  Dependency analysis   Identify unsafe dependency changes

## 16.3 Sandbox requirements

-   Disposable clone or Git worktree.
-   Non-root container execution.
-   No privileged Docker socket.
-   Network disabled by default.
-   CPU and memory limits.
-   Disk quotas.
-   Execution timeouts.
-   Restricted filesystem mounts.
-   Automatic cleanup.
-   Separate worker identity.

Build scripts and test output are untrusted. Uploaded projects may
contain malicious build scripts. A container alone may not be sufficient
for high-risk workloads; consider dedicated VMs or microVMs when the
threat model requires stronger isolation.

Never apply a generated patch to a production repository automatically.

------------------------------------------------------------------------

# 17. Frontend Product Design

Build a dark-first, professional security operations interface. Keep the
UI focused on evidence and developer workflows rather than decorative
terminal animations.

## 17.1 Main screens

### 1. Security overview

-   Total scans.
-   Completed scans.
-   Open vulnerabilities.
-   Critical and high findings.
-   Vulnerability trends.
-   Recent scan activity.
-   Project security posture.

### 2. Project and target management

-   Projects.
-   Connected repositories.
-   Registered targets.
-   Verification status.
-   Authorization scope.
-   Previous scans.

### 3. Live Red vs Blue Arena

Three activity areas:

-   Red Team activity.
-   Blue Team activity.
-   Combined event timeline.

Show scan state, tool activity, findings, evidence summaries and patch
status. Do not expose hidden model reasoning or secrets.

### 4. Vulnerability explorer

-   Severity.
-   Confidence.
-   CWE category.
-   Affected endpoint.
-   Evidence.
-   Source references.
-   Remediation status.

### 5. Patch review studio

-   Original source.
-   Proposed diff.
-   Added and removed lines.
-   AI explanation.
-   Validation results.
-   Approve, reject and export actions.

### 6. Security reports

-   Scan summary.
-   Risk distribution.
-   Vulnerability evidence.
-   Remediation recommendations.
-   Historical comparisons.
-   PDF and JSON exports.

## 17.2 Frontend structure

``` text
src/
├── app/
├── components/
│   ├── ui/
│   └── shared/
├── features/
│   ├── auth/
│   ├── dashboard/
│   ├── projects/
│   ├── targets/
│   ├── scans/
│   ├── findings/
│   ├── patches/
│   └── reports/
├── hooks/
├── lib/
│   ├── api-client.ts
│   ├── sse-client.ts
│   └── query-client.ts
├── schemas/
├── stores/
└── types/
```

Keep API calls out of UI components.

Use TanStack Query for server state and Zustand only for lightweight
client state. Use a scan event reducer to handle ordering, duplicates,
reconnects, replay and incremental UI updates.

------------------------------------------------------------------------

# 18. Application and AI Security Requirements

The platform itself must be secure.

## 18.1 Application security

  -----------------------------------------------------------------------
  Area                                Implementation
  ----------------------------------- -----------------------------------
  Authentication                      Spring Security sessions

  Passwords                           Argon2id

  Authorization                       RBAC and organization isolation

  CSRF                                CSRF tokens for browser mutations

  CORS                                Explicit origin allowlist

  Rate limiting                       Redis-backed limits

  Input validation                    Jakarta Validation

  SQL injection                       Parameterized queries and JPA

  Secrets                             Environment variables locally;
                                      managed secrets in production

  File uploads                        Type validation, size limits and
                                      archive inspection

  Audit                               Append-only security audit records

  Dependencies                        Dependabot and Trivy

  HTTP security                       TLS, security headers and secure
                                      cookies
  -----------------------------------------------------------------------

## 18.2 AI-specific security

Test:

-   Prompt injection through repository comments.
-   Prompt injection through API documentation.
-   Malicious content in HTTP responses.
-   Cross-tenant RAG retrieval.
-   Secret leakage through prompts and logs.
-   Tool permission escalation.
-   Malicious generated patches.
-   Untrusted tool output influencing later tool calls.

The backend, not the model, determines authorization scope.

## 18.3 Security references

-   OWASP ASVS:
    https://owasp.org/www-project-application-security-verification-standard/
-   OWASP API Security: https://owasp.org/www-project-api-security/
-   OWASP WSTG:
    https://owasp.org/www-project-web-security-testing-guide/
-   OWASP SAMM: https://owaspsamm.org/
-   NIST SSDF: https://csrc.nist.gov/projects/ssdf

Use these as design and testing references, not as claims of
certification.

------------------------------------------------------------------------

# 19. Testing Strategy

Build the testing pyramid throughout development.

  -----------------------------------------------------------------------
  Layer                   Tool                    Focus
  ----------------------- ----------------------- -----------------------
  Java unit tests         JUnit 5, Mockito        Services, validation,
                                                  state transitions

  Java integration        Testcontainers          PostgreSQL, RabbitMQ,
                                                  Redis

  API tests               REST Assured            Endpoints, permissions,
                                                  contracts

  Python unit tests       Pytest                  Agent nodes, tools, RAG

  Graph tests             Pytest                  LangGraph transitions
                                                  and recovery

  Contract tests          Buf / protobuf          Java-Python
                          validation              compatibility

  Frontend tests          Vitest, React Testing   Components and hooks
                          Library                 

  E2E tests               Playwright              Complete user workflows

  Security tests          ZAP, Semgrep, Trivy     Platform security

  Load tests              k6                      Concurrent scans and
                                                  SSE connections
  -----------------------------------------------------------------------

## 19.1 Vulnerable sample application

Create a separate lab application containing synthetic, deliberately
vulnerable scenarios.

``` text
security-arena-labs/
├── vulnerable-spring-api/
│   ├── auth/
│   ├── users/
│   ├── orders/
│   ├── admin/
│   └── database/
├── patched-spring-api/
├── test-cases/
│   ├── access-control/
│   ├── authentication/
│   ├── injection/
│   └── misconfiguration/
└── docker-compose.yml
```

Seed examples:

-   User A can access User B's synthetic order.
-   An endpoint returns sensitive fields.
-   An API operation fails to enforce authentication.
-   A query has intentionally unsafe input handling.

Keep the lab isolated, use synthetic data, and prevent access to real
external systems.

## 19.2 Benchmark dataset

Create 20--30 known vulnerable and patched test cases.

For each case, record:

-   Vulnerability category.
-   Vulnerable code.
-   Expected detection.
-   Expected evidence.
-   Expected remediation.
-   Expected regression test.

Measure:

  -----------------------------------------------------------------------
  Metric                              Meaning
  ----------------------------------- -----------------------------------
  Detection precision                 Proportion of reported findings
                                      that are genuine

  Detection recall                    Proportion of known vulnerabilities
                                      detected

  False positive rate                 Frequency of incorrectly flagged
                                      safe cases

  Patch applicability                 Frequency of patches that apply
                                      successfully

  Build success rate                  Frequency of patched code that
                                      compiles

  Regression pass rate                Frequency of security tests passing
                                      after patch

  Scan completion rate                Successful scans divided by
                                      initiated scans

  Median scan duration                Typical time required for a scan
  -----------------------------------------------------------------------

Confidence must be based on evidence and verification criteria, not
simply the model's self-reported certainty.

------------------------------------------------------------------------

# 20. Observability and Operations

Use:

-   OpenTelemetry for distributed traces, metrics and logs.
-   Prometheus for metrics collection.
-   Grafana for dashboards and alerting.
-   Grafana Loki for centralized logs.

## Metrics

### Spring Boot

-   HTTP request count and latency.
-   Database connection pool usage.
-   RabbitMQ queue depth.
-   Job dispatch failures.
-   SSE connection count.

### Python

-   Agent execution duration.
-   LLM token consumption.
-   Model latency.
-   MCP tool failures.
-   RAG retrieval latency.
-   Patch generation success.

### Infrastructure

-   Container CPU and memory.
-   Disk usage.
-   PostgreSQL connections.
-   Redis memory.
-   RabbitMQ unacknowledged messages.

Use `scan_id` as the primary correlation identifier across services.

Never put passwords, API tokens, raw secrets or unrestricted source code
in logs and traces.

------------------------------------------------------------------------

# 21. CI/CD and DevOps

Implement CI before the AI engine becomes complex.

## GitHub Actions pipeline

``` text
Pull Request
     |
     v
Detect Changed Components
     |
     +-------------------+
     |                   |
     v                   v
Frontend CI           Java CI
     |                   |
Lint + Typecheck       Compile + Tests
     |                   |
Frontend Tests         Integration Tests
     |                   |
     +---------+---------+
               |
               v
           Python CI
               |
       Ruff + Mypy + Pytest
               |
               v
       Contract Validation
               |
               v
       Dependency Security Scan
               |
               v
          Docker Build
               |
               v
        Deploy to Staging
               |
               v
         E2E + Smoke Tests
               |
               v
       Manual Production Approval
```

Tools:

  Tool                        Responsibility
  --------------------------- -----------------------------------
  GitHub Actions              Pipeline execution
  Maven                       Java build
  Ruff                        Python linting and formatting
  Mypy                        Python static type checking
  Pytest                      Python tests
  pnpm                        Frontend package management
  Docker Buildx               Image building
  Trivy                       Container and dependency scanning
  Dependabot                  Dependency updates
  GitHub Container Registry   Container image storage

Use separate Dockerfiles for frontend, core API, AI engine and scan
worker. Pin dependency versions and image digests for reproducible
deployments.

------------------------------------------------------------------------

# 22. Six-Week Implementation Roadmap

Target: a strong, demonstrable first release in approximately six weeks,
assuming consistent daily work and use of coding assistance for
boilerplate. A hardened, externally accessible production service will
require additional time.

## Phase 0 --- Architecture and infrastructure (Days 1--2)

Tasks:

-   [ ] Create monorepo.
-   [ ] Initialize Next.js.
-   [ ] Initialize Spring Boot.
-   [ ] Initialize Python using uv.
-   [ ] Set up Docker Compose.
-   [ ] Configure PostgreSQL with pgvector.
-   [ ] Configure RabbitMQ.
-   [ ] Configure Redis.
-   [ ] Configure Flyway.
-   [ ] Create protobuf contracts.
-   [ ] Generate Java and Python gRPC classes.
-   [ ] Configure environment variables.
-   [ ] Add health checks.
-   [ ] Write architecture decision records.

**Deliverable:** All local services start using
`docker compose up --build`.

## Phase 1 --- Core backend foundation (Days 3--8)

Tasks:

-   [ ] Registration and login.
-   [ ] Session management.
-   [ ] Spring Security.
-   [ ] CSRF protection.
-   [ ] Organization CRUD.
-   [ ] Membership and roles.
-   [ ] Project CRUD.
-   [ ] Target registration.
-   [ ] DNS TXT verification.
-   [ ] Explicit scan authorization.
-   [ ] Database schema and migrations.
-   [ ] Tenant-scoped queries.
-   [ ] Audit logging.
-   [ ] Testcontainers integration tests.

**Deliverable:** A user can register, create an organization and
project, register a target, and verify authorization.

## Phase 2 --- Scan orchestration and distributed systems (Days 9--14)

Tasks:

-   [ ] Scan creation API.
-   [ ] Scan state machine.
-   [ ] Transactional outbox.
-   [ ] RabbitMQ publisher.
-   [ ] Job consumer.
-   [ ] Worker leases.
-   [ ] Retry and dead-letter handling.
-   [ ] gRPC client and server.
-   [ ] Typed event contracts.
-   [ ] Event persistence.
-   [ ] SSE endpoint.
-   [ ] Cancellation.
-   [ ] Event replay.
-   [ ] Worker crash recovery tests.

Use simulated Python events initially.

**Deliverable:** A scan travels through Java → RabbitMQ → Python → gRPC
→ Java → SSE → Next.js.

## Phase 3 --- AI security engine (Days 15--23)

Tasks:

-   [ ] LangGraph setup.
-   [ ] Typed graph state.
-   [ ] Reconnaissance node.
-   [ ] OpenAPI parsing.
-   [ ] Security policy engine.
-   [ ] MCP server and client.
-   [ ] Controlled HTTP inspection tools.
-   [ ] Schemathesis integration.
-   [ ] Red Team node.
-   [ ] Evidence normalization.
-   [ ] Finding deduplication.
-   [ ] pgvector configuration.
-   [ ] Security document ingestion.
-   [ ] Source-code indexing.
-   [ ] Hybrid retrieval.
-   [ ] Blue Team node.
-   [ ] Patch generation.
-   [ ] Graph checkpointing.
-   [ ] LLM provider abstraction.

**Deliverable:** Inspect a deliberately vulnerable API, produce verified
findings, locate relevant source code and propose remediation.

Limit initial vulnerability coverage to:

1.  Broken Object Level Authorization / IDOR.
2.  Broken authentication.
3.  Injection detection in controlled test scenarios.

## Phase 4 --- Frontend (Days 24--29)

Tasks:

-   [ ] Authentication pages.
-   [ ] Dashboard layout.
-   [ ] Project management.
-   [ ] Target verification UI.
-   [ ] Scan configuration.
-   [ ] Live scan terminal.
-   [ ] Red Team / Blue Team panels.
-   [ ] Findings explorer.
-   [ ] Finding detail view.
-   [ ] Patch diff viewer.
-   [ ] Patch approval and export.
-   [ ] Scan history.
-   [ ] Error and loading states.
-   [ ] SSE reconnection.
-   [ ] Responsive design.

**Deliverable:** Complete user journey from registration through scan
launch, finding review and patch export.

## Phase 5 --- Hardening and deployment (Days 30--42)

Tasks:

-   [ ] Vulnerable sample application.
-   [ ] Patched sample application.
-   [ ] 20--30 benchmark cases.
-   [ ] Detection quality evaluation.
-   [ ] Patch applicability evaluation.
-   [ ] Playwright E2E tests.
-   [ ] Load tests.
-   [ ] Security tests.
-   [ ] Tenant isolation tests.
-   [ ] SSRF protection tests.
-   [ ] Malicious repository upload tests.
-   [ ] Worker recovery tests.
-   [ ] OpenTelemetry integration.
-   [ ] Prometheus and Grafana.
-   [ ] GitHub Actions.
-   [ ] Staging deployment.
-   [ ] Smoke tests.
-   [ ] Deployment documentation.
-   [ ] Security and responsible-use documentation.

**Deliverable:** Publicly accessible, reproducible demonstration of the
platform.

------------------------------------------------------------------------

# 23. Feature Prioritization

## P0 --- Mandatory for first release

-   User authentication and RBAC.
-   Organization and project management.
-   Target ownership and authorization.
-   Scan lifecycle and job queue.
-   Java-Python gRPC integration.
-   SSE event streaming.
-   Three security checks.
-   RAG over security guidance and code.
-   Evidence-backed findings.
-   Patch generation.
-   Sandbox compilation and regression tests.
-   Vulnerable sample application.

## P1 --- Next iteration

-   GitHub repository integration.
-   More OWASP categories.
-   Scheduled scans.
-   PDF reports.
-   Advanced analytics.
-   Team invitations.
-   Finding lifecycle management.
-   Pull request patch proposals.
-   Scan comparison.
-   Notifications.

## P2 --- Longer-term SaaS features

-   CI/CD security gates.
-   Organization billing.
-   Subscription plans.
-   Advanced policy engine.
-   Multiple worker pools.
-   Distributed execution.
-   Advanced agent evaluation.
-   Custom security playbooks.
-   Enterprise SSO.
-   Dedicated tenant environments.

## Deliberately postpone

-   Kubernetes.
-   Kafka.
-   Elasticsearch.
-   Separate microservices for every domain.
-   Custom LLM training.
-   Custom vector database.
-   Unstructured agent conversations.
-   Destructive autonomous penetration testing.
-   Automatic production patch deployment.
-   Complex billing infrastructure.

------------------------------------------------------------------------

# 24. Market-Ready Product Evolution

After the first complete vertical slice, prioritize the following.

## 24.1 GitHub integration

1.  Connect GitHub using OAuth or a GitHub App.
2.  Select a repository.
3.  Select a branch or commit.
4.  Clone in a disposable environment.
5.  Index source code.
6.  Associate findings with the commit SHA.
7.  Generate a patch.
8.  Allow the user to create a pull request after review.

Use GitHub App installation permissions and request only the access
needed.

## 24.2 CI/CD integration

Eventually provide a GitHub Action or API integration that:

1.  Runs on pull requests.
2.  Submits an authorized repository or staging target for assessment.
3.  Waits for the scan result.
4.  Reports findings.
5.  Applies a configured security gate.
6.  Returns a machine-readable result to the pipeline.

Illustrative workflow:

``` yaml
name: Security Arena Scan

on:
  pull_request:
    branches: [main]

jobs:
  security:
    runs-on: ubuntu-latest

    steps:
      - name: Run Security Arena
        uses: your-org/security-arena-action@v1
        with:
          project-id: ${{ vars.SECURITY_ARENA_PROJECT }}
          scan-profile: standard
```

The action, authentication and authorization flow must be implemented
before using this example.

## 24.3 Security posture

Display:

-   Total confirmed findings.
-   Critical and high findings.
-   Newly introduced vulnerabilities.
-   Resolved vulnerabilities.
-   Recurring vulnerabilities.
-   Mean time to remediation.
-   Scan coverage.
-   Historical risk trends.

Document scoring methodology. Avoid presenting an arbitrary AI-generated
score as a reliable security measurement.

## 24.4 Closed-loop workflow

``` text
DETECT
  |
  v
REMEDIATE
  |
  v
INTEGRATE
  |
  v
VERIFY
  |
  +------> Repeat assessment
```

The platform should eventually answer:

-   Where is the vulnerability?
-   Why is it vulnerable?
-   What evidence proves it?
-   What code needs to change?
-   Why should the proposed fix work?
-   Which tests validate the fix?
-   Did the vulnerability disappear after the patch?

------------------------------------------------------------------------

# 25. First Seven Days: Execution Checklist

## Day 1 --- Monorepo and infrastructure

-   [ ] Create monorepo and directory structure.
-   [ ] Initialize Next.js, Spring Boot and Python.
-   [ ] Create Docker Compose.
-   [ ] Start PostgreSQL, RabbitMQ and Redis.

## Day 2 --- Database and contracts

-   [ ] Design initial PostgreSQL schema.
-   [ ] Configure Flyway.
-   [ ] Write protobuf contracts.
-   [ ] Generate Java and Python gRPC clients.

## Day 3 --- Authentication

-   [ ] Implement registration and login.
-   [ ] Configure Spring Security sessions.
-   [ ] Implement CSRF and RBAC.
-   [ ] Write authentication integration tests.

## Day 4 --- Organization and project domain

-   [ ] Implement organization CRUD.
-   [ ] Implement membership roles.
-   [ ] Implement project CRUD.
-   [ ] Add tenant-level authorization.

## Day 5 --- Target verification

-   [ ] Implement target registration.
-   [ ] Implement DNS TXT verification.
-   [ ] Implement authorization scope.
-   [ ] Implement SSRF and destination validation.

## Day 6 --- Scan orchestration

-   [ ] Implement scan state machine.
-   [ ] Implement RabbitMQ job publisher.
-   [ ] Implement Python job consumer.
-   [ ] Implement gRPC scan execution.

## Day 7 --- Live event pipeline

-   [ ] Implement event persistence.
-   [ ] Implement SSE endpoint.
-   [ ] Implement event replay.
-   [ ] Display simulated scan events in Next.js.

------------------------------------------------------------------------

# 26. Resume and Portfolio Outcomes

The project should demonstrate engineering outcomes rather than merely
listing technologies.

  -----------------------------------------------------------------------
  Engineering area                    Demonstrated skills
  ----------------------------------- -----------------------------------
  Distributed systems                 RabbitMQ, gRPC, asynchronous
                                      execution

  Backend engineering                 Spring Security, RBAC,
                                      transactions, outbox pattern

  Database engineering                PostgreSQL, pgvector, indexing,
                                      JSONB, Flyway

  Reliability                         Retries, idempotency, state
                                      machines, recovery

  Real-time systems                   SSE, event replay, sequence numbers

  AI engineering                      LangGraph, MCP, RAG, structured
                                      outputs

  Security engineering                IDOR, SSRF protection, injection
                                      testing, threat modeling

  DevOps                              Docker, GitHub Actions, deployment
                                      automation

  Observability                       OpenTelemetry, Prometheus, Grafana

  Full-stack engineering              Next.js, TypeScript, code diff
                                      viewer
  -----------------------------------------------------------------------

## Suggested resume description

Use these bullets only after the corresponding features have been
implemented and tested.

**Autonomous API & Web Security Arena** \| Java, Spring Boot, Python,
LangGraph, MCP, PostgreSQL, pgvector, RabbitMQ, gRPC, Next.js

-   Architected a multi-tenant API security assessment platform using
    Spring Boot and Python, orchestrating asynchronous security scans
    through RabbitMQ and streaming execution events over gRPC and SSE.
-   Developed LangGraph-based Red and Blue Team workflows integrating
    controlled security testing, source-code analysis, and RAG-powered
    remediation using PostgreSQL and pgvector.
-   Implemented evidence-backed vulnerability detection, source-aware
    patch generation, and isolated remediation validation with automated
    compilation and regression testing.
-   Engineered secure target authorization, tenant-level RBAC,
    transactional outbox processing, idempotent job execution, and
    distributed scan recovery.

------------------------------------------------------------------------

# 27. Final Engineering Decisions

1.  **Keep Java as the central application backend.** Spring Boot owns
    authentication, business logic, persistence, authorization, job
    lifecycle and event delivery.
2.  **Do not make AI responsible for security decisions.** AI proposes
    tests, interprets evidence and proposes fixes. Deterministic
    controls enforce scope, authorization and network restrictions.
3.  **Build the distributed event pipeline before sophisticated
    agents.** A simulated scan travelling through all services is a
    stronger early milestone than an isolated agent demo.
4.  **Make patch validation a first-class feature.** Finding a
    vulnerability is useful; proving a patch resolves it is more
    valuable.
5.  **Optimize for a working vertical slice.** Build one complete
    journey before expanding vulnerability coverage.

## First end-to-end demonstration

1.  Developer registers and creates a project.
2.  Developer registers and verifies a local vulnerable Spring Boot
    application.
3.  Developer connects the corresponding source repository.
4.  Developer launches a security scan.
5.  Red Team identifies a deliberately seeded IDOR vulnerability.
6.  Evidence is streamed live to the dashboard.
7.  Blue Team identifies the vulnerable controller and generates a
    patch.
8.  Patch is applied in an isolated environment.
9.  Regression tests demonstrate that the vulnerability has been fixed.
10. Developer reviews and exports the patch.

**Definition of success:** The platform can reliably detect a known
vulnerability, prove it with evidence, and produce a fix that passes an
actual regression test.

That is the core product. Build this end-to-end workflow first, then
expand its coverage and SaaS capabilities.
