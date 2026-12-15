# DevConnect Backend — Group B

RESTful Spring Boot backend for **DevConnect** (Group B, base package `com.devconnect.DevConnect`), enabling developers to manage profiles and skills, create collaborative projects, assign project roles, and search developers and projects by skill.

## Tech Stack

- **Language:** Java 17
- **Framework:** Spring Boot `4.1.2` (`spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`)
- **Database:** PostgreSQL (`org.postgresql:postgresql`) with HikariCP connection pooling and Hibernate ORM
- **Testing:** JUnit 5 (`spring-boot-starter-webmvc-test`)
- **Build Tool:** Apache Maven Wrapper (`./mvnw` / `mvnw.cmd`)

## Package Structure

```text
src/main/java/com/devconnect/DevConnect/
├── DevConnectApplication.java
├── controller/
│   ├── HealthController.java
│   ├── DeveloperController.java
│   └── ProjectController.java
├── dto/
│   ├── DeveloperCreateRequestDto.java
│   ├── DeveloperPutRequestDto.java
│   ├── DeveloperPatchRequestDto.java
│   ├── DeveloperResponseDto.java
│   ├── DeveloperSummaryDto.java
│   ├── EnrolledProjectSummaryDto.java
│   ├── ProjectCreateRequestDto.java
│   ├── ProjectPutRequestDto.java
│   ├── ProjectPatchRequestDto.java
│   ├── ProjectResponseDto.java
│   ├── ProjectSummaryDto.java
│   ├── ProjectMemberRequestDto.java
│   ├── ProjectMemberSummaryDto.java
│   ├── SkillRequestDto.java
│   └── SkillSummaryDto.java
├── mapper/
│   ├── DeveloperMapper.java
│   └── ProjectMapper.java
├── model/
│   ├── Developer.java
│   ├── MemberRole.java
│   ├── Project.java
│   ├── ProjectMember.java
│   ├── ProjectStatus.java
│   └── Skill.java
├── repository/
│   ├── DeveloperRepository.java
│   ├── ProjectRepository.java
│   └── SkillRepository.java
└── service/
    ├── DeveloperService.java
    ├── ProjectService.java
    └── Impl/
        ├── DeveloperServiceImpl.java
        └── ProjectServiceImpl.java
```

## Local PostgreSQL Setup

> **Security Note:** No database credentials are committed to the repository. `src/main/resources/application.properties` uses environment variable placeholders and imports an optional gitignored local configuration file. `.gitignore` ignores `application-local.properties`, `**/application-local.properties`, `.env`, and `*.local.properties`.

### 1. Create the Database and User

Run the following SQL in `psql` (as a PostgreSQL superuser such as `postgres`):

```sql
CREATE USER devconnect_b WITH PASSWORD 'your_secure_password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
GRANT ALL PRIVILEGES ON DATABASE "devconnectB" TO devconnect_b;
```

> Note the double quotes around `"devconnectB"` so PostgreSQL preserves the camelCase database name matching `jdbc:postgresql://localhost:5432/devconnectB`.

### 2. Configure Credentials (Choose Either Option)

`src/main/resources/application.properties` defines:

```properties
spring.config.import=optional:classpath:application-local.properties
spring.datasource.url=${DB_URL:jdbc:postgresql://localhost:5432/devconnectB}
spring.datasource.username=${DB_USERNAME:devconnect_b}
spring.datasource.password=${DB_PASSWORD:}
```

- **Option A — Environment Variables:**
  - Linux / macOS:
    ```bash
    export DB_URL="jdbc:postgresql://localhost:5432/devconnectB"
    export DB_USERNAME="devconnect_b"
    export DB_PASSWORD="your_secure_password"
    ```
  - Windows PowerShell:
    ```powershell
    $env:DB_URL = "jdbc:postgresql://localhost:5432/devconnectB"
    $env:DB_USERNAME = "devconnect_b"
    $env:DB_PASSWORD = "your_secure_password"
    ```

- **Option B — Gitignored Local Properties File:**
  Create `src/main/resources/application-local.properties` (never committed):
  ```properties
  spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectB
  spring.datasource.username=devconnect_b
  spring.datasource.password=your_secure_password
  ```

## Running the Application & Tests

- **Start the server** (runs on `http://localhost:8080`, `spring.jpa.hibernate.ddl-auto=update`):
  ```bash
  ./mvnw spring-boot:run
  ```
  On Windows:
  ```cmd
  mvnw.cmd spring-boot:run
  ```

- **Run the test suite:**
  ```bash
  ./mvnw test
  ```
  On Windows:
  ```cmd
  mvnw.cmd test
  ```

## API Endpoint Reference

### Health Endpoints

| Method | Path | Query / Path Params | Request Body | Success Response | Error Codes |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/health` | — | — | `200 OK` (`text/plain`: `"Devconnect backend is LIVE and HEALTHY!!!"`) | — |
| `GET` | `/api/v1/status` | — | — | `200 OK` (`Map`: `Service`, `Status`, `Version`, `Timestamp`) | — |

### Developer Endpoints (`/api/v1/developers`)

| Method | Path | Query / Path Params | Request Body | Success Response | Error Codes |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/api/v1/developers` | — | — | `200 OK` (`List<DeveloperResponseDto>`), `204 No Content` if empty | — |
| `GET` | `/api/v1/developers/{id}` | Path: `id` (`Long`) | — | `200 OK` (`DeveloperResponseDto`) | `400`, `404` |
| `GET` | `/api/v1/developers/search` | Query: `skill` (`String`, required) | — | `200 OK` (`List<DeveloperResponseDto>`), `204 No Content` if no match | `400` |
| `POST` | `/api/v1/developers` | — | `DeveloperCreateRequestDto` | `201 Created` (`DeveloperResponseDto`) | `400`, `404`, `409` |
| `PUT` | `/api/v1/developers/{id}` | Path: `id` (`Long`) | `DeveloperPutRequestDto` | `200 OK` (`DeveloperResponseDto`) | `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Path: `id` (`Long`) | `DeveloperPatchRequestDto` | `200 OK` (`DeveloperResponseDto`) | `400`, `404`, `409` |

### Project Endpoints (`/api/v1/projects`)

| Method | Path | Query / Path Params | Request Body | Success Response | Error Codes |
| --- | --- | --- | --- | --- | --- |
| `GET` | `/api/v1/projects` | — | — | `200 OK` (`List<ProjectResponseDto>`), `204 No Content` if empty | — |
| `GET` | `/api/v1/projects/{id}` | Path: `id` (`Long`) | — | `200 OK` (`ProjectResponseDto`) | `400`, `404` |
| `GET` | `/api/v1/projects/search` | Query: `skill` (`String`, required) | — | `200 OK` (`List<ProjectResponseDto>`), `204 No Content` if no match | `400` |
| `GET` | `/api/v1/projects/developer/{developerId}` | Path: `developerId` (`Long`) | — | `200 OK` (`List<ProjectResponseDto>`), `204 No Content` if none | `400`, `404` |
| `POST` | `/api/v1/projects` | — | `ProjectCreateRequestDto` | `201 Created` (`ProjectResponseDto`) | `400`, `404`, `409` |
| `PUT` | `/api/v1/projects/{id}` | Path: `id` (`Long`) | `ProjectPutRequestDto` | `200 OK` (`ProjectResponseDto`) | `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{id}` | Path: `id` (`Long`) | `ProjectPatchRequestDto` | `200 OK` (`ProjectResponseDto`) | `400`, `404`, `409` |

### Error Response Contract

Controllers return structured JSON error responses for domain validation, missing resources, and conflicts:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Developer not found with id: 999999"
}
```

- **`400 Bad Request`:** Blank required fields, negative/non-finite `yearsOfExperience`, blank `skill` query param, missing `status` on project `PUT`, missing required query params, malformed JSON/enum values, or invalid path/query parameter types.
- **`404 Not Found`:** Missing developer ID, project ID, `ownerId`, member `developerId`, or requested `skillId`.
- **`409 Conflict`:** Duplicate developer `email`, `phoneNumber`, `linkedInURL`, or `githubInURL`; or duplicate `developerId` in project `members`.

## Request & Response DTO Reference

### Developer DTOs

#### `DeveloperCreateRequestDto` / `DeveloperPutRequestDto` / `DeveloperPatchRequestDto`

| Field | Type | Create / PUT | PATCH | Notes |
| --- | --- | --- | --- | --- |
| `name` | `String` | Required, non-blank | Optional (non-blank if non-null) | Trimmed on save |
| `email` | `String` | Required, non-blank, unique | Optional (non-blank, unique if non-null) | Trimmed on save |
| `phoneNumber` | `String` | Required, non-blank, unique | Optional (non-blank, unique if non-null) | Trimmed on save |
| `bio` | `String` | Required, non-blank | Optional (non-blank if non-null) | Trimmed on save |
| `city` | `String` | Optional | Optional | Blank trims to `null` |
| `linkedInURL` | `String` | Optional, unique if non-blank | Optional, unique if non-blank | Blank trims to `null` |
| `githubInURL` | `String` | Optional, unique if non-blank | Optional, unique if non-blank | Blank trims to `null` |
| `yearsOfExperience` | `Double` | Optional (`>= 0`, finite) | Optional (`>= 0`, finite) | Validated when non-null |
| `skills` | `List<SkillRequestDto>` | Optional (PUT `null`/`[]` clears) | Optional (`null` keeps, `[]` clears) | Deduplicated by ID/name |

#### `SkillRequestDto`

| Field | Type | Notes |
| --- | --- | --- |
| `skillId` | `Long` | Optional; if provided, looks up existing skill by ID (`404` if missing). |
| `name` | `String` | Required & non-blank when `skillId` is omitted; matched case-insensitively or created. |
| `category` | `String` | Optional when creating a new skill; defaults to `"General"` if omitted or blank. |

#### `DeveloperResponseDto` (Bounded, Non-Recursive)

| Field | Type | Description |
| --- | --- | --- |
| `developerId` | `Long` | Primary key |
| `name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInURL`, `githubInURL`, `yearsOfExperience` | Scalar | Profile details |
| `skills` | `List<SkillSummaryDto>` | Items with `skillId`, `name`, `category` (no `developers` back-reference) |
| `ownedProjects` | `List<ProjectSummaryDto>` | Items with `projectId`, `title`, `status` (no `owner`/`members` back-reference) |
| `enrolledProjects` | `List<EnrolledProjectSummaryDto>` | Items with `projectId`, `title`, `status`, `memberRole`, `joinedAt` |
| `createdAt`, `updatedAt` | `LocalDateTime` | Audit timestamps |

### Project DTOs

**Enums:**
- `ProjectStatus`: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`
- `MemberRole`: `OWNER`, `ADMIN`, `MENTOR`, `CONTRIBUTOR`

#### `ProjectCreateRequestDto` / `ProjectPutRequestDto` / `ProjectPatchRequestDto`

| Field | Type | Create | PUT | PATCH |
| --- | --- | --- | --- | --- |
| `title` | `String` | Required, non-blank | Required, non-blank | Optional (non-blank if non-null) |
| `description` | `String` | Required, non-blank | Required, non-blank | Optional (non-blank if non-null) |
| `status` | `ProjectStatus` | Optional (defaults to `OPEN`) | Required (non-null) | Optional (keeps existing if null) |
| `ownerId` | `Long` | Required (must exist -> `404`) | Required (must exist -> `404`) | Optional (must exist if non-null) |
| `members` | `List<ProjectMemberRequestDto>` | Optional | Optional (`null`/`[]` clears) | Optional (`null` keeps, `[]` clears) |

#### `ProjectMemberRequestDto`

| Field | Type | Notes |
| --- | --- | --- |
| `developerId` | `Long` | Required (`400` if null, `404` if missing, `409` if duplicated in list) |
| `memberRole` | `MemberRole` | Optional; defaults to `CONTRIBUTOR` when omitted or `null` |

#### `ProjectResponseDto` (Bounded, Non-Recursive)

| Field | Type | Description |
| --- | --- | --- |
| `projectId` | `Long` | Primary key |
| `title`, `description`, `status` | Scalar / Enum | Core project metadata |
| `owner` | `DeveloperSummaryDto` | Bounded summary: `developerId`, `name`, `email`, `city` |
| `members` | `List<ProjectMemberSummaryDto>` | Bounded items: `id`, `developerId`, `developerName`, `developerEmail`, `memberRole`, `joinedAt` |
| `createdAt`, `updatedAt` | `LocalDateTime` | Audit timestamps |

## PUT vs PATCH Behavior

- **`PUT` (`replaceDeveloper`, `replaceProject`) — Full Replacement:**
  - All required fields must be sent (including `status` on `PUT /api/v1/projects/{id}`).
  - On `Developer`, omitted or explicit `null` optional scalar fields (`city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`) are overwritten with `null`.
  - On both modules, `skills` or `members` replaces the full collection (`null` or `[]` clears all existing associations).
  - For projects, existing `ProjectMember` rows whose `developerId` remains in the new list are updated in-place (preserving `id` and `joinedAt`), preventing unique-constraint collisions on `(project_id, developer_id)`.
  - `developerId` / `projectId` and `createdAt` are preserved; `updatedAt` is refreshed.

- **`PATCH` (`updateDeveloper`, `updateProject`) — Partial Update:**
  - **Omitted or explicit `null` fields** leave existing values unchanged. Use `PUT` to clear nullable scalar fields (note: passing empty/whitespace strings for `city`, `linkedInURL`, or `githubInURL` trims to `null`).
  - When required string fields (`name`, `email`, `phoneNumber`, `bio`, `title`, `description`) are supplied non-null, they must be non-blank (`400 Bad Request` otherwise).
  - **`skills` / `members` handling in `PATCH`:**
    - **Omitted or `null`:** existing `skills` / `members` remain unchanged.
    - **Empty array `[]`:** clears all existing `skills` / `members`.
    - **Non-empty array `[...]`:** replaces existing `skills` / reconciles `members` in-place.
  - `developerId` / `projectId` and `createdAt` are preserved; `updatedAt` is refreshed.

## Postman Verification

- **Collection:** [`postman/DevConnect_GroupB.postman_collection.json`](postman/DevConnect_GroupB.postman_collection.json)
- **Checklist:** [`postman/POSTMAN_CHECKLIST.md`](postman/POSTMAN_CHECKLIST.md)

Import the collection into Postman, ensure the server is running on `{{baseUrl}}` (`http://localhost:8080`), and run folders `01 - Health` through `04 - Persistence & Error Cases` in order. Built-in Postman test scripts capture `dev1Id`, `dev2Id`, and `project1Id` and assert status codes, DTO fields, PATCH preservation, skill searches, developer project lookups, non-recursive JSON, and error payloads.

## Verification & Current Status

- **Spring Boot Context Test (`mvnw.cmd test`):** Verified passing against live PostgreSQL 18.6 (`DevConnectApplicationTests`: `1` test run, `0` failures, `0` errors, `0` skipped).
- **Live API & Restart Persistence Verification:** Verified all `40/40` scenarios from `postman/DevConnect_GroupB.postman_collection.json` and `postman/POSTMAN_CHECKLIST.md` against the running Spring Boot server (`http://127.0.0.1:8080`) backed by PostgreSQL (`devconnectB`), including full `PUT` replacement, `PATCH` partial updates preserving untouched/null fields, matching & non-matching skill searches, projects-by-developer lookups, `400`/`404`/`409` error handling, non-recursive DTO JSON responses, and post-restart data persistence.
- **Incomplete Work:** None.
