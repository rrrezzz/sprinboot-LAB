# DevConnect API — Group C (Lab 01)

Spring Boot REST API for managing **Developers** and **Projects** with DTO contracts at the API boundary, layered service/mapper architecture, and Spring Data JPA persistence on PostgreSQL.

---

## 1. Local Setup & Database Configuration

### Prerequisites
- Java 17+ (verified with OpenJDK 21)
- PostgreSQL (local instance on `localhost:5432`)
- Maven Wrapper (`mvnw` / `mvnw.cmd`)

### Create the PostgreSQL Database & User
Connect to PostgreSQL (for example via `psql` or pgAdmin) as a superuser and run:

```sql
CREATE USER devconnect_c WITH PASSWORD 'your_local_password';
CREATE DATABASE devconnectc OWNER devconnect_c;
GRANT ALL PRIVILEGES ON DATABASE devconnectc TO devconnect_c;
```

### Configure Credentials Safely (Do Not Commit Secrets)
`src/main/resources/application.properties` reads database settings from environment variables or an untracked `application-local.properties` file:

- `DB_URL` (default: `jdbc:postgresql://localhost:5432/devconnectc`)
- `DB_USERNAME` (default: `devconnect_c`)
- `DB_PASSWORD` (default: empty — **must be provided locally**)

**Option A — Environment variables (PowerShell):**
```powershell
$env:DB_PASSWORD="your_local_password"
.\mvnw.cmd spring-boot:run
```

**Option B — Untracked `application-local.properties` (already in `.gitignore`):**
Create `src/main/resources/application-local.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/devconnectc
spring.datasource.username=devconnect_c
spring.datasource.password=your_local_password
```
Then run:
```powershell
.\mvnw.cmd spring-boot:run
```

---

## 2. API Endpoints

### Health & Status
| Method | Endpoint | Description |
| --- | --- | --- |
| `GET` | `/health` | Basic health check |
| `GET` | `/api/v1/status` | Service status metadata |

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Description | Status Codes |
| --- | --- | --- | --- |
| `POST` | `/api/v1/developers` | Create developer profile | `201`, `400`, `409` |
| `GET` | `/api/v1/developers` | List all developers (summary DTOs) | `200` |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID (full DTO) | `200`, `404` |
| `GET` | `/api/v1/developers/search?skill={skill}` | Case-insensitive skill search | `200`, `400` |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of developer fields | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer fields | `200`, `400`, `404`, `409` |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Description | Status Codes |
| --- | --- | --- | --- |
| `POST` | `/api/v1/projects` | Create project (validates owner & member IDs) | `201`, `400`, `404`, `409` |
| `GET` | `/api/v1/projects` | List all projects (summary DTOs) | `200` |
| `GET` | `/api/v1/projects/{projectId}` | Retrieve project by ID (with bounded owner & member summaries) | `200`, `404` |
| `GET` | `/api/v1/projects/search?skill={skill}` | Case-insensitive skill search | `200`, `400` |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects where developer is owner or member | `200`, `404` |
| `PUT` | `/api/v1/projects/{projectId}` | Full replacement of project fields | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update of project fields | `200`, `400`, `404`, `409` |

---

## 3. DTO Contracts & Update Semantics

### Server-Controlled Fields (Never Accepted in Request DTOs)
- **Developer:** `id`, `createdAt`, `updatedAt`
- **Project:** `projectId`, `projectCreatedAt`

### Developer DTOs
- **`CreateDeveloperRequest` / `ReplaceDeveloperRequest`**:
  - Required (non-blank): `name`, `phoneNumber`, `email`, `bio`
  - Optional: `city`, `skills` (`List<String>`), `linkedInURL`, `githubInURL`, `yearsOfExperience` (`Double`)
- **`PatchDeveloperRequest`**:
  - Same mutable fields with presence tracking.
  - **Omitted fields** stay unchanged.
  - **Explicit `null`** on nullable fields (`city`, `linkedInURL`, `githubInURL`, `yearsOfExperience`) clears the value to `null` (and `skills: null` clears the list to `[]`).
  - **Explicit `null` or blank** on required fields (`name`, `phoneNumber`, `email`, `bio`) returns `400 Bad Request`.
- **`DeveloperResponse`** (single-object): `id`, `name`, `phoneNumber`, `email`, `bio`, `city`, `skills`, `linkedInURL`, `githubInURL`, `yearsOfExperience`, `createdAt`, `updatedAt`.
- **`DeveloperSummaryResponse`** (list/search & embedded project owner/member summary): `id`, `name`, `email`, `city`, `skills`, `githubInURL`, `yearsOfExperience`.

### Project DTOs
- **`CreateProjectRequest` / `ReplaceProjectRequest`**:
  - Required: `projectTitle` (non-blank), `projectDescription` (non-blank), `projectOwnerId` (`Long`, must reference an existing Developer)
  - Optional: `skills` (`List<String>`), `gitHubUrl` (`String`), `memberIds` (`List<Long>`, each must reference an existing Developer)
- **`PatchProjectRequest`**:
  - Same mutable fields with presence tracking.
  - **Omitted fields** stay unchanged.
  - **Explicit `null`** clears `gitHubUrl` (`null`), `skills` (`[]`), or `memberIds` (`[]`).
  - **Explicit `null` or blank** on `projectTitle`, `projectDescription`, or `projectOwnerId` returns `400 Bad Request`.
- **`ProjectResponse`** (single-object): `projectId`, `projectTitle`, `projectDescription`, `skills`, `projectOwnerId`, `owner` (`DeveloperSummaryResponse`), `memberIds`, `members` (`List<DeveloperSummaryResponse>`), `gitHubUrl`, `projectCreatedAt`.
- **`ProjectSummaryResponse`** (list/search/by-developer): `projectId`, `projectTitle`, `projectDescription`, `skills`, `projectOwnerId`, `memberIds`, `gitHubUrl`, `projectCreatedAt`.

### Full Update (`PUT`) vs Partial Update (`PATCH`)
- **`PUT`** replaces all mutable fields on the resource; omitted optional fields are cleared (`null` / `[]`), while preserving server-managed IDs and creation timestamps.
- **`PATCH`** updates only the fields included in the JSON payload; omitted fields remain untouched.

### Duplicate & Relationship Rules
- **Developer:** `email` and `phoneNumber` must be unique across developers (`409 Conflict` on duplicate create/update).
- **Project:** `projectOwnerId` and all `memberIds` must reference existing `Developer` records (`404 Not Found` if missing). A `(projectTitle, projectOwnerId)` pair (case-insensitive title) cannot be duplicated for the same owner (`409 Conflict`).

---

## 4. Verification & Postman Collection

- Import `postman/DevConnect_Lab01.postman_collection.json` into Postman to execute the full endpoint checklist (CRUD, `PUT` vs `PATCH`, matching/non-matching skill search, projects by developer ID, unknown ID `404`, and duplicate conflict `409` checks).
- **Automated Maven test suite:**
  - Command: `.\mvnw.cmd test`
  - Result: **19/19 tests passed** (`DeveloperControllerTest`: 7, `ProjectControllerTest`: 5, `DevConnectApplicationTests`: 1 against PostgreSQL, `ServiceLayerTest`: 6).
- **Live PostgreSQL & restart persistence verification:**
  - Ran the packaged JAR (`DevConnect-0.0.1-SNAPSHOT.jar`) against local PostgreSQL (`devconnectc`) and verified all Developer and Project endpoints end to end:
    - Created records (`201`), listed summary DTOs (`200`), retrieved single DTOs (`200`), and checked unknown IDs (`404`).
    - Verified duplicate `email` / `phoneNumber` and duplicate `(projectTitle, projectOwnerId)` conflicts (`409`) and unknown owner (`404`).
    - Verified `PUT` full updates (preserving `id`, `createdAt`, `projectId`, `projectCreatedAt`) and `PATCH` partial updates (preserving omitted fields, clearing nullable fields on explicit `null`, and returning `400` for explicit `null` on required fields).
    - Verified matching and non-matching skill searches (`200` with matches / `[]`) and `GET /api/v1/projects/developer/{developerId}` (`200` for member/owner, `404` for unknown developer).
    - Stopped and restarted the Spring Boot server and re-queried the updated Developer and Project records to confirm all changes persisted in PostgreSQL.
