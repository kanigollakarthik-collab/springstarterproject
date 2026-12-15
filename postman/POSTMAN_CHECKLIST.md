# Postman Verification Checklist — DevConnect Group B

Use [DevConnect_GroupB.postman_collection.json](./DevConnect_GroupB.postman_collection.json) to execute and verify every endpoint and persistence behavior against a running local PostgreSQL instance.

## 1. Prerequisites
- [ ] PostgreSQL is running locally with database `devconnectB` and user `devconnect_b` configured.
- [ ] Database credentials are supplied via `DB_PASSWORD` (and optionally `DB_URL`, `DB_USERNAME`) or `src/main/resources/application-local.properties` (gitignored).
- [ ] Application started via `./mvnw spring-boot:run` (`mvnw.cmd spring-boot:run` on Windows) and listening on `http://localhost:8080`.
- [ ] Imported `postman/DevConnect_GroupB.postman_collection.json` into Postman (collection variable `baseUrl` set to `http://localhost:8080`).

## 2. Health Checks (`01 - Health`)
- [ ] `GET /health` returns `200 OK` with `"Devconnect backend is LIVE and HEALTHY!!!"`.
- [ ] `GET /api/v1/status` returns `200 OK` with JSON containing `Service`, `Status`, `Version`, and `Timestamp`.

## 3. Developer Module (`02 - Developers`)
- [ ] **Create & Retrieve**:
  - [ ] `POST /api/v1/developers` (Developer 1 & Developer 2) returns `201 Created`, assigns `developerId`, resolves skills case-insensitively, defaults omitted skill `category` to `"General"`, and populates `dev1Id`/`dev2Id` collection variables.
  - [ ] `GET /api/v1/developers/{id}` returns `200 OK` matching the created developer.
- [ ] **List**:
  - [ ] `GET /api/v1/developers` returns `200 OK` with the developer list (or `204 No Content` when the table is empty).
- [ ] **PUT Full Update**:
  - [ ] `PUT /api/v1/developers/{id}` returns `200 OK`, replaces all mutable fields and `skills`, clears omitted/null optional scalar fields, preserves `developerId` and `createdAt`, and refreshes `updatedAt`.
- [ ] **PATCH Partial Update**:
  - [ ] `PATCH /api/v1/developers/{id}` with partial fields and explicit `null` values (`"bio": null`, `"skills": null`) returns `200 OK`, updates only provided non-null fields, and keeps untouched/`null` fields unchanged.
  - [ ] `PATCH /api/v1/developers/{id}` with `"skills": []` clears the developer's skills while keeping scalar fields intact.
- [ ] **Skill Search (Matching & Non-Matching)**:
  - [ ] `GET /api/v1/developers/search?skill=java` returns `200 OK` with matching developers (case-insensitive).
  - [ ] `GET /api/v1/developers/search?skill=HaskellNonExistent` returns `204 No Content` with an empty response body.

## 4. Project Module (`03 - Projects`)
- [ ] **Create & Retrieve**:
  - [ ] `POST /api/v1/projects` returns `201 Created`, defaults omitted `status` to `OPEN` and omitted `memberRole` to `CONTRIBUTOR`, and saves `project1Id`.
  - [ ] `GET /api/v1/projects/{id}` returns `200 OK` with owner and member summaries.
- [ ] **List**:
  - [ ] `GET /api/v1/projects` returns `200 OK` with the project list (or `204 No Content` when empty).
- [ ] **PUT Full Update**:
  - [ ] `PUT /api/v1/projects/{id}` returns `200 OK`, replaces `title`, `description`, `status`, `ownerId`, and `members`, preserves existing `ProjectMember.id` and `joinedAt` for retained members, preserves `projectId` and `createdAt`, and refreshes `updatedAt`.
- [ ] **PATCH Partial Update**:
  - [ ] `PATCH /api/v1/projects/{id}` with partial fields and explicit `null` values (`"title": null`, `"members": null`) returns `200 OK`, updates only non-null fields, and leaves untouched/`null` fields unchanged.
  - [ ] `PATCH /api/v1/projects/{id}` with `"members": []` clears all members while keeping `title`, `description`, `status`, and `owner` intact.
- [ ] **Skill Search (Matching & Non-Matching)**:
  - [ ] `GET /api/v1/projects/search?skill=java` returns `200 OK` matching via owner skill.
  - [ ] `GET /api/v1/projects/search?skill=docker` returns `200 OK` matching via enrolled member skill.
  - [ ] `GET /api/v1/projects/search?skill=RustNonExistent` returns `204 No Content` with an empty response body.
- [ ] **Projects by Developer ID**:
  - [ ] `GET /api/v1/projects/developer/{developerId}` returns `200 OK` for both project owner (`dev1Id`) and enrolled member (`dev2Id`), or `204 No Content` when an existing developer has no owned or enrolled projects.

## 5. Error Cases (`04 - Persistence & Error Cases`)
- [ ] **Unknown ID -> `404 Not Found`**:
  - [ ] `GET /api/v1/developers/999999` -> `404` (`{ status, error, message }`)
  - [ ] `GET /api/v1/projects/999999` -> `404`
  - [ ] `GET /api/v1/projects/developer/999999` -> `404`
  - [ ] `POST /api/v1/projects` with unknown `ownerId` (`999999`) -> `404`
- [ ] **Duplicate / Conflict -> `409 Conflict`**:
  - [ ] `POST /api/v1/developers` with an existing `email` (or `phoneNumber`, `linkedInURL`, `githubInURL`) -> `409`
  - [ ] `POST /api/v1/projects` with duplicate `developerId` in `members` -> `409`
- [ ] **Invalid Input -> `400 Bad Request`**:
  - [ ] `POST /api/v1/developers` with blank `name` / negative `yearsOfExperience` -> `400`
  - [ ] `GET /api/v1/developers/search?skill=` (blank query param) -> `400`
  - [ ] `GET /api/v1/developers/abc` (invalid `Long` path variable) -> `400`
  - [ ] `POST /api/v1/projects` with blank `title` -> `400`
  - [ ] `PUT /api/v1/projects/{id}` missing `status` -> `400`
  - [ ] `GET /api/v1/projects/search?skill=` (blank query param) -> `400`

## 6. Database Persistence Across Restart
- [ ] Stop the running Spring Boot application (`Ctrl+C`).
- [ ] Start the application again (`./mvnw spring-boot:run`, keeping `spring.jpa.hibernate.ddl-auto=update`).
- [ ] Run `GET Verify Persisted Developer 1 (Post-Restart Check)` and `GET Verify Persisted Project 1 (Post-Restart Check)` in `04 - Persistence & Error Cases`.
- [ ] Confirm both requests return `200 OK` with previously saved data, skills, and project memberships intact.

## 7. DTO Contract & Non-Recursive JSON Verification
- [ ] Confirm `DeveloperResponseDto` returns `SkillSummaryDto` (`skillId`, `name`, `category`), `ProjectSummaryDto` (`projectId`, `title`, `status`), and `EnrolledProjectSummaryDto` (`projectId`, `title`, `status`, `memberRole`, `joinedAt`) with **no** `developers`, `owner`, `members`, `developer`, or `project` back-references.
- [ ] Confirm `ProjectResponseDto` returns `DeveloperSummaryDto` (`developerId`, `name`, `email`, `city`) and `ProjectMemberSummaryDto` (`id`, `developerId`, `developerName`, `developerEmail`, `memberRole`, `joinedAt`) with **no** `ownedProjects`, `enrolledProjects`, `skills`, `project`, or `developer` back-references.
- [ ] Confirm no Hibernate lazy-loading serialization exceptions or infinite JSON loops occur on any endpoint.
