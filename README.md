# DevConnect API – Lab 01 (Group B)

**Name:** Mannat Shekhar
**Group:** B (starter: `ayushsharmasst/DevConnectGroupB`)

Spring Boot REST API for the **Developer** and **Project** modules. Every endpoint goes
HTTP request → controller → service → repository (JPA) → PostgreSQL and back, with
request/response DTOs at the controller boundary (no entities are accepted or returned).

## Tech

- Java 17+ (tested with Java 21), Spring Boot 4.1.2, Spring Data JPA / Hibernate
- PostgreSQL
- Maven wrapper (`./mvnw`), no separate Maven install needed

## Project structure

```
controller/   DeveloperController, ProjectController, HealthController   (HTTP in/out only)
dto/          developer/*, project/*  request + response DTOs
mapper/       DeveloperMapper, ProjectMapper     (entity <-> DTO conversion)
service/      DeveloperService, ProjectService (+ Impl), SkillResolver   (business rules)
repository/   DeveloperRepository, ProjectRepository, SkillRepository   (JPA)
model/        Developer, Project, ProjectMember, Skill, ProjectStatus, MemberRole
exception/    ResourceNotFoundException (404), DuplicateResourceException (409)
postman/      Postman collection used for testing
```

## Setup / database

1. Install PostgreSQL and create a database:

   ```sql
   CREATE DATABASE "devconnectB";
   ```

2. The connection settings are read from environment variables, so **no password is committed**:

   | Variable      | Default                                        |
   |---------------|------------------------------------------------|
   | `DB_URL`      | `jdbc:postgresql://localhost:5432/devconnectB` |
   | `DB_USERNAME` | `postgres`                                     |
   | `DB_PASSWORD` | *(empty)*                                      |

   macOS / Linux:

   ```bash
   export DB_USERNAME=postgres
   export DB_PASSWORD=your_password
   ./mvnw spring-boot:run
   ```

   Windows (PowerShell):

   ```powershell
   $env:DB_USERNAME="postgres"; $env:DB_PASSWORD="your_password"
   .\mvnw.cmd spring-boot:run
   ```

   In IntelliJ the same variables can be added in *Run Configuration → Environment variables*.

3. Tables are created automatically by Hibernate (`ddl-auto=update`):
   `developers`, `skills`, `developer_skills`, `projects`, `project_tech_stack`, `project_members`.

4. Check it is running: `GET http://localhost:8080/health`

## Endpoints

Base URL: `http://localhost:8080/api/v1`

### Developers

| Method | Path                              | Body                         | Success | Errors |
|--------|-----------------------------------|------------------------------|---------|--------|
| POST   | `/developers`                     | CreateDeveloperRequestDTO    | 201 + Location header | 400 invalid body, 409 duplicate |
| GET    | `/developers`                     | –                            | 200 (list, `[]` if empty) | – |
| GET    | `/developers/{id}`                | –                            | 200     | 404 |
| GET    | `/developers/search?skill=Java`   | –                            | 200 (list, `[]` if no match) | 400 if `skill` missing |
| PUT    | `/developers/{id}`                | UpdateDeveloperRequestDTO    | 200     | 400, 404, 409 |
| PATCH  | `/developers/{id}`                | PatchDeveloperRequestDTO     | 200     | 400, 404, 409 |

### Projects

| Method | Path                                   | Body                       | Success | Errors |
|--------|----------------------------------------|----------------------------|---------|--------|
| POST   | `/projects`                            | CreateProjectRequestDTO    | 201 + Location header | 400, 404 unknown owner, 409 duplicate title |
| GET    | `/projects`                            | –                          | 200 (list) | – |
| GET    | `/projects/{projectId}`                | –                          | 200     | 404 |
| GET    | `/projects/search?skill=Java`          | –                          | 200 (list, `[]` if no match) | 400 if `skill` missing |
| GET    | `/projects/developer/{developerId}`    | –                          | 200 (list, `[]` if the developer has none) | 404 unknown developer |
| PUT    | `/projects/{projectId}`                | UpdateProjectRequestDTO    | 200     | 400, 404 (project or owner), 409 |
| PATCH  | `/projects/{projectId}`                | PatchProjectRequestDTO     | 200     | 400, 404 (project or owner), 409 |

Error responses use Spring's default error JSON and include a `message`, for example:

```json
{ "status": 409, "error": "Conflict", "message": "A developer with email asha@example.com already exists", "path": "/api/v1/developers" }
```

## Request / response fields

`id`, `createdAt` and `updatedAt` are **always set by the server**. They are not part of any
request DTO, so if a client sends them they are ignored.

### CreateDeveloperRequestDTO (POST) and UpdateDeveloperRequestDTO (PUT)

| Field              | Type          | Required | Notes |
|--------------------|---------------|----------|-------|
| name               | string        | yes      | 2–100 chars |
| email              | string        | yes      | valid email, stored lower‑case, unique |
| phoneNumber        | string        | yes      | 10–15 digits, optional leading `+`, unique |
| bio                | string        | yes      | max 2000 |
| city               | string        | no       | |
| yearsOfExperience  | number        | yes      | 0–60 |
| githubUrl          | string        | no       | unique |
| linkedinUrl        | string        | no       | unique |
| skills             | string[]      | no       | skill names, e.g. `["Java","Spring Boot"]`. Existing skills are reused (case-insensitive), new ones are created with category `General`. Duplicates like `java`/`Java` are merged. |

The two DTOs have the same fields, but they are separate classes because the meaning is different.
**PUT replaces the whole profile**: optional fields that are left out become `null`, and
`skills` replaces the full list (left out or `[]` removes all skills).

### PatchDeveloperRequestDTO (PATCH)

All fields are the same as above but **all optional**.

- A field that is **omitted** is not changed.
- A field sent as **explicit `null`** is also not changed. A plain DTO cannot tell "missing" from
  "null", so both mean "keep the current value". This also means required columns can never be nulled.
- `city`, `githubUrl`, `linkedinUrl` can be **cleared by sending `""`**.
- `skills`: omitted/`null` = unchanged, `[]` = remove all, list = replace.
- `name`, `email`, `bio` cannot be blank (400).

### DeveloperResponseDTO

`id, name, email, phoneNumber, bio, city, yearsOfExperience, githubUrl, linkedinUrl, skills (string[]), createdAt, updatedAt`

Projects are not nested inside a developer. Use `GET /projects/developer/{id}` for those.

### CreateProjectRequestDTO (POST)

| Field       | Type     | Required | Notes |
|-------------|----------|----------|-------|
| title       | string   | yes      | max 150 |
| description | string   | yes      | max 2000 |
| status      | enum     | no       | `OPEN` (default), `IN_PROGRESS`, `COMPLETED`, `CANCELLED` |
| ownerId     | number   | yes      | id of an existing developer (looked up through the repository, 404 if missing) |
| techStack   | string[] | no       | skill names the project needs |

### UpdateProjectRequestDTO (PUT)

Same as create, but `status` is **required** (no default for a full update). `techStack` replaces the list.

### PatchProjectRequestDTO (PATCH)

All fields optional. Omitted or `null` means unchanged. `title`/`description` cannot be blank.
`ownerId` moves the project to another existing developer. `techStack`: `null` = unchanged, `[]` = remove all.

### ProjectResponseDTO

```json
{
  "id": 1,
  "title": "DevConnect Portal",
  "description": "Developer network",
  "status": "OPEN",
  "owner": { "id": 1, "name": "Asha Rao", "email": "asha@example.com" },
  "techStack": ["Java", "PostgreSQL"],
  "memberCount": 0,
  "createdAt": "2026-12-14T14:58:16.248096",
  "updatedAt": "2026-12-14T14:58:16.248096"
}
```

The owner is a small summary DTO (`DeveloperSummaryDTO`), not the entity, so the JSON never recurses.

## Business rules

- **Developer duplicates (409):** email, phone number, GitHub URL and LinkedIn URL must be unique
  (these are the unique columns of the `developers` table). On update, a developer never conflicts with itself.
- **Project duplicates (409):** one developer cannot own two projects with the same title (case-insensitive).
  The same title for a *different* owner is allowed.
- **Relationships:** `ownerId` is resolved with `developerRepository.findById` before it is assigned. An unknown id gives 404.
- **Updates** keep the existing `id` and `createdAt`. `updatedAt` is refreshed by `@PreUpdate`.
- **Empty results** (search/list) return `200` with `[]`. Unknown ids return `404`.

## Repository queries

- JpaRepository built-ins: `save`, `saveAndFlush`, `findById`, `findAll`, `existsById`
- Derived queries: `findByEmail`, `findByPhoneNumber`, `findByGithubInURL`, `findByLinkedInURL`,
  `existsByEmailOrPhoneNumber`, `findByNameIgnoreCase` (skills), `findByOwnerDeveloperIdAndTitleIgnoreCase` (projects)
- JPQL with parameter binding:
  - `findDevelopersBySkill`: `SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)`
  - `findProjectsBySkill`: `SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE LOWER(s.name) = LOWER(:skillName)`
  - `findProjectsByDeveloperId`: `SELECT DISTINCT p FROM Project p LEFT JOIN p.members m WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId`
    (projects the developer **owns** + projects where they are a **member**)

`DISTINCT` is used in every join query so the same developer/project is never returned twice.

## Changes made to the starter

- **Project entity:** added getters/setters (the starter had only owner/members) and a
  `techStack` (`@ManyToMany` to `Skill`, table `project_tech_stack`), which the project skill search needs.
- **Developer entity:** `setSkills` now *replaces* the list (it used to only append, so a PUT could never remove a skill).
  Also fixed `addSkills` with a null list.
- **DeveloperRepository:** fixed the skill JPQL (`LOWER(s)` → `LOWER(s.name)`) and replaced the invalid native
  query `SELECT COUNT FROM ...` with a derived `existsByEmailOrPhoneNumber`.
- **CreateDeveloperRequestDTO:** the phone `@Pattern` had an empty regex, which rejected every phone number.
- Controllers no longer return entities. `getDeveloperByID` uses `findById` instead of `getReferenceById`.
- `application.properties`: credentials moved to environment variables. `open-in-view=false`, so all
  lazy loading happens inside the service transaction.

## Checks performed

Tested with the Postman collection in [`postman/DevConnect-GroupB.postman_collection.json`](postman/DevConnect-GroupB.postman_collection.json)
(31 requests with test scripts; run the folders in order on an empty database) and with curl.

- [x] Create developer → 201; retrieve by id → 200; list → 200
- [x] Duplicate email / phone / GitHub URL on create → 409
- [x] Invalid create body → 400
- [x] `id` / `createdAt` sent by client are ignored (server values used)
- [x] Unknown developer id on GET / PUT / PATCH → 404
- [x] Skill search with matching skill (case-insensitive) → list; non-matching → `[]`
- [x] PUT replaces all fields (omitted `city` becomes null, skills replaced)
- [x] PUT with another developer's email → 409
- [x] PATCH only `bio` → name, city, skills, URLs unchanged
- [x] PATCH explicit `null` → field unchanged; `""` clears `city`; blank name → 400
- [x] PATCH with own email → 200 (no false conflict); with another developer's email → 409
- [x] Create project → 201 with owner summary; unknown owner → 404; invalid status → 400
- [x] Duplicate project title for the same owner → 409; same title for a different owner → 201
- [x] Project skill search match / no match; unknown project id → 404
- [x] Projects by developer: owned projects returned; projects where the developer is only a member returned;
      owner who is also a member gets the project only once (DISTINCT); developer with no projects → `[]`; unknown developer → 404
- [x] PUT project (status required → 400 when missing), title clash → 409
- [x] PATCH project status only → other fields unchanged; change owner → 200; unknown owner → 404; title clash with new owner → 409
- [x] `updatedAt` changes after PUT/PATCH, `createdAt` never changes
- [x] Data checked in PostgreSQL (`psql`) and **identical after restarting the application**
- [x] Response JSON has only DTO fields, no recursive relationships
- [x] `./mvnw test` passes (context loads against PostgreSQL)

## Incomplete / out of scope

- There is no endpoint to add or remove project **members** (`ProjectMember`). It was not part of this lab.
  The projects-by-developer query already includes memberships. For testing, member rows were inserted directly in the database.
- No DELETE endpoints (not required for this lab).
- Bean Validation is only basic and there is no global exception handler, so validation errors return Spring's default
  400 response without field details. Authentication and pagination were not required.
