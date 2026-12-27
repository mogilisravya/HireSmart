# HireSmart — AI-assisted recruitment portal

A Java full-stack portfolio project for a CSE graduate. Candidates discover jobs, upload PDF resumes, compare required skills, apply, and track interviews. Recruiters manage postings and review applicants. Administrators verify recruiters and moderate postings.

**Stack:** Java 21 • Spring Boot 3.4.5 • Spring Security • JWT • Spring Data JPA/Hibernate • MySQL 8.4 • React 18 • Vite • Tailwind CSS • Apache PDFBox • Spring AI • Swagger/OpenAPI • JUnit • Docker.

## 1. Run locally — easiest way

Install **JDK 21**, **Maven 3.9+** and **Node.js 22 LTS**. (Demo mode uses a persistent H2 database, so you do not need to install MySQL to try the project.)

Open two terminal windows in the extracted project directory.

**Terminal 1:**
```bash
cd backend
mvn spring-boot:run
```

**Terminal 2:**
```bash
cd frontend
npm ci
npm run dev
```

Open **http://localhost:5173**. Swagger: **http://localhost:8080/swagger-ui/index.html**.

The first start downloads dependencies; keep both terminals running. The UI proxies /api requests to port 8080. If either port is busy, stop the conflicting application or update the configuration.

### Local demo accounts

All demo accounts use **Demo1234!** as their password. Click role buttons on the sign-in screen to try them.

| Role | Email |
|---|---|
| Candidate | candidate@hiresmart.demo |
| Recruiter | recruiter@hiresmart.demo |
| Administrator | admin@hiresmart.demo |

Demo content is fictional. It includes six example job postings. Use `docs/sample-resume.pdf` to test resume upload and applications. To reset the demo, stop the backend and delete its `data/` directory.

**Important:** The demo profile uses a fixed local-only signing key and demo credentials. Never expose it publicly.

## 2. Run with MySQL and Docker (recommended for deployment practice)

Install Docker Desktop with Docker Compose v2.

1. Copy `.env.example` to `.env`.
2. Replace all example database passwords, JWT secret and administrator credentials with unique secrets. Use at least 32 random bytes for JWT_SECRET and a strong admin password at least 12 characters long. Do not commit .env.
3. In the project root run:

```bash
docker compose up --build
```

Open **http://localhost:3000**. API/Swagger is also available to the local machine at port 8080. The MySQL volume persists data. Register a recruiter and candidate from the UI, then sign in as the configured admin to verify the recruiter.

Stop with `docker compose down`. Do **not** add `-v` unless you intend to erase the database.

### MySQL without Docker

Create a database and restricted database account in MySQL, using unique passwords:

```sql
CREATE DATABASE hiresmart CHARACTER SET utf8mb4;
CREATE USER 'hiresmart'@'localhost' IDENTIFIED BY 'your-unique-password';
GRANT ALL PRIVILEGES ON hiresmart.* TO 'hiresmart'@'localhost';
```

Set the following environment variables before starting the backend (examples for Bash; on Windows PowerShell use `$env:NAME = "value"`):

```bash
export SPRING_PROFILES_ACTIVE=mysql
export DB_URL='jdbc:mysql://localhost:3306/hiresmart?serverTimezone=UTC'
export DB_USER=hiresmart
export DB_PASSWORD='your-unique-password'
export JWT_SECRET='replace-with-a-random-secret-of-at-least-32-bytes'
export ADMIN_EMAIL='admin@example.com'
export ADMIN_PASSWORD='replace-with-strong-password'
cd backend
mvn spring-boot:run
```

Admin bootstrap runs only if the configured email does not already exist. Hibernate creates/updates the tables for this learning project. Use migration scripts and a restricted migration role before production use.

## 3. Test the entire workflow

1. Sign in as candidate. In **Profile & resume**, upload the sample PDF.
2. Open **Explore jobs**, select Java Full Stack Developer and inspect the skills match.
3. Click **Get learning advice** to see constructive study suggestions, then **Apply now**.
4. Sign out and sign in as recruiter. Open **Applicants**, shortlist the candidate, schedule an interview using a future local date/time and a valid HTTPS meeting URL.
5. Sign back in as candidate. Open **My applications** and **Notifications**.
6. Sign in as admin to review users and moderation controls. Register a new recruiter to demonstrate verification.
7. Try duplicate applications, unauthorized roles or a PDF with no selectable text; the backend rejects invalid requests.

Candidates can withdraw open applications; employers can shortlist, schedule/reschedule, offer, or reject in accordance with status transitions. The application uses the candidate's current uploaded resume rather than a frozen copy.

## 4. Optional AI and email

The default score is reproducible and runs **without API keys**: the number of distinct required job skills present in a profile or extracted resume, divided by the number of distinct required skills, rounded to a percentage. Matching recognizes some aliases and token boundaries. It does not infer competency, personal traits or hiring suitability.

To enable Spring AI suggestions, set the server-side `OPENAI_API_KEY` and, if desired, `OPENAI_MODEL` before starting. The explicit **Get learning advice** action sends only matched/missing skill labels to the configured provider. Raw resumes, candidate names and email addresses are not sent by this feature. Provider billing and availability apply; on failure, the UI uses local text suggestions. No AI is used for rejecting or ranking candidates.

Email is disabled by default. In-app notifications are stored regardless. To send email after committed application updates, configure `EMAIL_ENABLED=true`, `SMTP_HOST`, `SMTP_PORT`, `SMTP_USERNAME`, `SMTP_PASSWORD`, and `EMAIL_FROM`. SMTP authentication/STARTTLS are enabled by default and configurable.

## 5. Testing and build

```bash
cd backend
mvn test
mvn package
cd ../frontend
npm ci
npm run build
```

The automated test suite covers skill matching and a full backend registration-to-interview flow (including authentication and permission checks). GitHub Actions runs backend tests and frontend builds. Import the Postman collection in docs or use Swagger to explore APIs.

## 6. Code map

```text
HireSmart/
├── backend/
│   ├── pom.xml
│   ├── src/main/java/com/hiresmart/
│   │   ├── config/        Security, seed demo data, Swagger
│   │   ├── controller/    REST endpoints
│   │   ├── dto/           Validated requests and response records
│   │   ├── entity/        JPA models and enums
│   │   ├── repository/    Spring Data JPA interfaces
│   │   ├── security/      JWT issue/verify and request filter
│   │   ├── service/       Workflows, PDF extraction, matching, AI, email
│   │   └── exception/     Consistent API errors
│   └── src/test/         Unit and integration tests
├── frontend/             React application and responsive styles
├── docs/                 Sample resume, database/API guide, interview guide
├── compose.yml
└── .github/workflows/ci.yml
```

## 7. Security and scope

This is a portfolio-ready **learning project**, not a production hiring platform. It has BCrypt password hashing, expiring JWTs, validated input, backend role/ownership checks, restricted resume download, unique application constraint, and transactional application transitions. H2 and MySQL are selectable. The local demo is not safe to publicly deploy.

Before real production use: use TLS and secure cookie/token storage (the learning SPA stores JWT in localStorage); rotate keys, add rate limiting, email verification/reset, stronger input controls and audit logs; add object storage, antivirus/sandbox PDF processing, retention/deletion policy, accessibility review, DB-side search paging and indexes, Flyway migrations and complete monitoring. Replacing or deleting a resume affects its availability to past recruiters. Admin moderation closes a job but does not permanently delete records. Notifications are in-app and optional SMTP, not WebSocket push. The portal does not automatically assess, sort, or reject people using AI.

See the interview guide for how to explain the design accurately.

## 8. Screenshots

The following are actual captures of the running local demo, with fictional sample data:

![Sign in](docs/screenshots/login.png)
![Candidate dashboard](docs/screenshots/candidate-dashboard.png)
![Resume skill matching](docs/screenshots/resume-match.png)
![Recruiter applicants](docs/screenshots/recruiter-applicants.png)
![Admin accounts](docs/screenshots/admin-users.png)

See `docs/VERIFICATION.md` for the tested workflows and remaining deployment checks.
