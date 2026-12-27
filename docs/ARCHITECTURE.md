# HireSmart architecture and API reference

## Design

```mermaid
flowchart TB
  A[Candidate / Recruiter / Admin] --> B[React SPA]
  B -->|JSON + Bearer JWT| C[Spring Security JWT filter]
  C --> D[REST controller + validation]
  D --> E[Transactional portal service]
  E --> F[JPA repositories]
  F --> G[(MySQL or H2)]
  E --> H[PDFBox text extraction and exact skill matching]
  D --> I[Optional Spring AI learning advice]
  E --> J[In-app notification and optional SMTP after commit]
```

## Entity relationship model

```mermaid
erDiagram
  USERS ||--o{ JOBS : posts
  USERS ||--o| RESUMES : owns
  USERS ||--o{ APPLICATIONS : submits
  JOBS ||--o{ APPLICATIONS : receives
  USERS ||--o{ NOTIFICATIONS : receives
```

- **users**: ID, email (unique), BCrypt hash, role, verified, profile information including self-reported skills.
- **jobs**: ID, recruiter foreign key, title, description, required skill labels, workplace, salary, employment type, active flag.
- **resumes**: unique candidate foreign key, filename, extracted text, PDF bytes and update timestamp.
- **applications**: job/candidate foreign keys, unique pair, status, cover letter, interview date/link/notes, created/updated timestamps and optimistic lock version.
- **notifications**: user foreign key, message, read status and timestamp.

Candidate/recruiter roles share a user table to avoid duplicate auth models. Interview details live in application rows because the MVP supports one current interview per application. Matching scores are calculated on demand from current profile/resume; no stale score table.

## Status state machine

```mermaid
stateDiagram-v2
  [*] --> APPLIED
  APPLIED --> SHORTLISTED
  APPLIED --> REJECTED
  APPLIED --> WITHDRAWN
  SHORTLISTED --> INTERVIEW
  SHORTLISTED --> OFFERED
  SHORTLISTED --> REJECTED
  SHORTLISTED --> WITHDRAWN
  INTERVIEW --> INTERVIEW: reschedule
  INTERVIEW --> OFFERED
  INTERVIEW --> REJECTED
  INTERVIEW --> WITHDRAWN
```

## Core routes

All routes start with /api. Request bodies and examples are available in Swagger and Postman. All non-public requests require Authorization: Bearer TOKEN.

| Method | Path | Role |
|---|---|---|
| POST | /auth/register | Public (candidate/recruiter) |
| POST | /auth/login | Public |
| GET | /health | Public |
| GET | /jobs, /jobs/{id} | Public |
| GET, PUT | /me | Signed in |
| GET, POST, DELETE | /candidate/resume | Candidate |
| GET | /resumes/{candidateId}/pdf | Candidate owner or verified recruiter with an application |
| GET | /candidate/jobs/{id}/match | Candidate |
| POST | /candidate/jobs/{id}/advice | Candidate |
| POST | /candidate/jobs/{id}/apply | Candidate |
| GET | /candidate/applications | Candidate |
| GET, POST | /recruiter/jobs | Recruiter; verification required for POST |
| PUT | /recruiter/jobs/{id} | Verified owning recruiter |
| PATCH | /jobs/{id}/active | Verified owning recruiter or admin |
| GET | /recruiter/applications | Verified recruiter |
| PATCH | /applications/{id}/status | Owning recruiter or candidate, constrained transition |
| POST | /recruiter/applications/{id}/interview | Verified owning recruiter |
| GET | /admin/users, /admin/jobs | Admin |
| PATCH | /admin/recruiters/{id}/verify | Admin |
| GET | /notifications | Signed in |
| POST | /notifications/read | Signed in |
