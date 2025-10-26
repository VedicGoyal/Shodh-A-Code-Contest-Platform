# Software Requirements Specification (SRS)
## Shodh‑a‑Code Contest Platform
**Version 1.0 – October 25 2025**

---
### Table of Contents
1. **Introduction**  
   1.1 Purpose  
   1.2 Scope  
   1.3 Definitions, Acronyms & Abbreviations  
   1.4 References  
   1.5 Overview
2. **Overall Description**  
   2.1 Product Perspective  
   2.2 Product Functions  
   2.3 User Classes & Characteristics  
   2.4 Operating Environment  
   2.5 Design & Implementation Constraints  
   2.6 Assumptions & Dependencies
3. **System Features & Functional Requirements**  
   3.1 Contest Management Module  
   3.2 Problem Management Module  
   3.3 Submission Queue Module  
   3.4 Judging Engine Module  
   3.5 Leaderboard Module  
   3.6 User & Auth Module  
   3.7 Front‑End Client Module  
   3.8 DevOps / Docker Orchestration Module
4. **External Interface Requirements**  
   4.1 User Interfaces  
   4.2 Software Interfaces (APIs)  
   4.3 Communications Interfaces
5. **Non‑Functional Requirements**  
   5.1 Performance  
   5.2 Reliability & Availability  
   5.3 Security  
   5.4 Usability  
   5.5 Maintainability & Scalability  
   5.6 Portability
6. **System Architecture**  
   6.1 High‑Level Component Diagram  
   6.2 Deployment Diagram  
   6.3 Data Model (ER Diagram)
7. **Appendices**  
   A. Glossary  
   B. Sample Data Sets  
   C. Open Issues  

---

## 1  Introduction
### 1.1 Purpose
This Software Requirements Specification (SRS) defines the functional and non‑functional requirements for the **Shodh‑a‑Code Contest Platform**—a full‑stack web application that enables real‑time coding contests with live code judging and leaderboards. The SRS is intended for software architects, developers, testers, DevOps engineers, and product stakeholders.

### 1.2 Scope
The product consists of:
* **Backend Service** (Spring Boot) that exposes REST endpoints, persists domain data, and orchestrates a secure, containerized judging engine.
* **Frontend Client** (React / Next.js + Tailwind CSS) that offers a contest join flow, code editor, real‑time submission status, and live leaderboard.
* **Dockerized Execution Environment** to compile/run untrusted user code with resource limits.

### 1.3 Definitions, Acronyms & Abbreviations
| Term | Definition |
|------|------------|
| **Contest** | A timed event identified by `contestId`, containing multiple problems. |
| **Problem** | Coding task with test cases, time/memory limits. |
| **Submission** | Source code uploaded for a problem by a user. |
| **Judge** | Service that compiles/executes submissions inside Docker and evaluates results. |
| **Leaderboard** | Ranked list of users in a contest based on accepted submissions and penalty rules. |
| **API** | Application Programming Interface. |

*(Additional acronyms may be added in later revisions.)*

### 1.4 References
* Shodh Hiring (Dev) PDF – Task specification, Oct 2025.
* IEEE Std 830‑1998 – Recommended Practice for Software Requirements Specifications.
* Docker Documentation (v24).
* Spring Boot 3.x Reference Guide.
* React 19.x Documentation.

### 1.5 Overview
Section 2 provides a high‑level description; Section 3 itemizes detailed functional requirements by module; Section 4 covers interfaces; Section 5 lists non‑functional requirements; Section 6 outlines architecture; Section 7 contains appendices.

---

## 2  Overall Description
### 2.1 Product Perspective
The platform is a **green‑field** product and will integrate with the existing Shodh AI education portal via SSO in later phases. For this MVP, authentication is simplified to a username entry.

### 2.2 Product Functions
* Host multiple coding contests concurrently.
* Serve contest/problem metadata to clients.
* Accept, queue, and judge code submissions asynchronously.
* Provide real‑time status updates and leaderboards via polling.

### 2.3 User Classes & Characteristics
| User Class | Description | Technical Expertise |
|------------|-------------|---------------------|
| Student Participant | Solves problems, views leaderboard. | Basic coding skills. |
| Contest Host | Creates contests/problems (via admin DB seeding in MVP). | Moderate. |
| System Administrator | Manages server infrastructure. | Advanced. |

### 2.4 Operating Environment
* **Backend**: Java 21, Spring Boot 3.x, PostgreSQL 15, Docker 24.
* **Frontend**: Node 20, Next.js 14, Tailwind CSS 3, CodeMirror editor.
* **Hosting**: Linux (Ubuntu 22.04) VM or container orchestrator (Docker Compose for local).

### 2.5 Design & Implementation Constraints
* Only open‑source dependencies allowed.
* Code execution must run in an isolated Docker container with CPU/memory limits.
* Database must be relational (PostgreSQL).

### 2.6 Assumptions & Dependencies
* Network latency between frontend and backend < 200 ms.
* At least one sample contest with ≥ 3 problems is pre‑seeded.
* Judging engine only supports Java submissions for MVP, additional languages in Phase II.

---

## 3  System Features & Functional Requirements
### 3.1 Contest Management Module (CMM)
**Description**: Manages contest lifecycle and metadata.

| ID | Functional Requirement | Priority |
|----|------------------------|----------|
| FR‑CMM‑1 | System shall retrieve contest details via `GET /api/contests/{contestId}`. | High |
| FR‑CMM‑2 | System shall return 404 for invalid or inactive `contestId`. | High |
| FR‑CMM‑3 | System shall expose contest duration, start/end timestamps, and problem list. | High |

### 3.2 Problem Management Module (PMM)
**Description**: Stores problem statements, constraints, and test cases.

| ID | Functional Requirement | Priority |
|----|------------------------|----------|
| FR‑PMM‑1 | System shall persist multiple test cases per problem, each with stdin and expected stdout. | High |
| FR‑PMM‑2 | System shall store time‑limit (ms) and memory‑limit (MB) per problem. | Medium |

### 3.3 Submission Queue Module (SQM)
**Description**: Accepts submissions and queues them for judging.

| ID | Functional Requirement | Priority |
|----|------------------------|----------|
| FR‑SQM‑1 | System shall accept a submission via `POST /api/submissions` with fields `{ contestId, problemId, username, language, sourceCode }`. | High |
| FR‑SQM‑2 | System shall generate a unique `submissionId` and initial status `Pending`. | High |
| FR‑SQM‑3 | System shall enqueue the submission for asynchronous processing. | High |

### 3.4 Judging Engine Module (JEM)
**Description**: Compiles and executes code inside Docker and evaluates output.

| ID | Functional Requirement | Priority |
|----|------------------------|----------|
| FR‑JEM‑1 | System shall execute `docker run` with a mounted working directory containing the submission. | High |
| FR‑JEM‑2 | System shall enforce per‑test resource limits (CPU 1 core, Memory 256 MB, Time ≤ 2 s) using Docker flags. | High |
| FR‑JEM‑3 | System shall stream stdin from each test case and capture stdout/stderr. | High |
| FR‑JEM‑4 | System shall compare output to expected and assign verdict (`Accepted`, `Wrong Answer`, `Runtime Error`, `Time Limit Exceeded`). | High |
| FR‑JEM‑5 | System shall update submission status in DB and clean up containers/temp files. | High |

### 3.5 Leaderboard Module (LBM)
**Description**: Computes real‑time rankings per contest.

| ID | Functional Requirement | Priority |
|----|------------------------|----------|
| FR‑LBM‑1 | System shall calculate score = (# problems solved, total penalty time) per username. | High |
| FR‑LBM‑2 | System shall return ordered ranking via `GET /api/contests/{contestId}/leaderboard`. | High |
| FR‑LBM‑3 | System shall cache leaderboard for ≤ 15 s to reduce DB load. | Medium |

### 3.6 User & Authentication Module (UAM)
*(Phase II enhancement; simplified username entry in MVP)*

### 3.7 Front‑End Client Module (FECM)
Key UI requirements:
* **Join Page**: Input `contestId`, `username`; validates via backend.
* **Main Contest Page**: Problem viewer, code editor, submission status panel, leaderboard panel.
* **Polling**: Every 2–3 s for submission status; 15–30 s for leaderboard updates.

### 3.8 DevOps / Docker Orchestration Module (DDOM)
* Provide `Dockerfile` for judge image (open‑jdk‑21‑slim base).
* Provide `docker‑compose.yml` for backend, PostgreSQL, and judge network.

---

## 4  External Interface Requirements
### 4.1 User Interfaces
* Web‑based UI with responsive design.
* Code editor supports syntax highlighting for Java.

### 4.2 Software Interfaces (REST API)
| Method & URI | Request Body | Response | Purpose |
|--------------|-------------|----------|---------|
| GET `/api/contests/{contestId}` | – | Contest DTO | Fetch contest details |
| POST `/api/submissions` | Submission DTO | `{ submissionId }` | Enqueue submission |
| GET `/api/submissions/{submissionId}` | – | Submission DTO | Poll status |
| GET `/api/contests/{contestId}/leaderboard` | – | Leaderboard DTO | Fetch rankings |

### 4.3 Communications Interfaces
* Protocol: HTTPS 1.1 / HTTP 2
* Data format: JSON (UTF‑8)

---

## 5  Non‑Functional Requirements
| Category | Requirement |
|----------|-------------|
| Performance | Average API latency ≤ 300 ms; judge turnaround ≤ 5 s per submission. |
| Reliability | 99.5 % uptime during contest window. |
| Security | Docker containers run with non‑root user; network isolated; max file upload 64 KB. |
| Usability | Frontend accessible on modern browsers; WCAG 2.1 AA text contrast. |
| Scalability | Able to handle 500 concurrent participants and 50 submissions/minute on a single VM. |
| Maintainability | Codebase follows clean architecture; 80 % unit test coverage. |

---

## 6  System Architecture
### 6.1 High‑Level Component Diagram
*(Placeholder – to be detailed in design spec.)*

### 6.2 Deployment Diagram
*(Docker Compose stack showing backend, DB, judge container pool.)*

### 6.3 Data Model (ERD)
Entities: **Contest**, **Problem**, **TestCase**, **Submission**, **User**.

---

## 7  Appendices
### A. Glossary
*(See Section 1.3)*

### B. Sample Data Sets
Provide SQL seed scripts for sample contest and problems.

### C. Open Issues
* Multi‑language support (Python, C++) – deferred.  
* WebSocket push vs polling – optional enhancement.

---
**End of Document**

