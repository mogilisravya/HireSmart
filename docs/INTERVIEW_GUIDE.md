# Sravya's HireSmart interview preparation

## Project explanation (60 seconds)

HireSmart is a role-based recruitment web application with a React frontend and Java Spring Boot REST backend. Candidate profiles and resume PDFs are stored in a relational database. PDFBox extracts text from resumes, a deterministic matcher calculates the coverage of job-required skills, and an optional Spring AI integration provides study advice. Recruiters manage jobs, shortlist candidates and schedule interviews; administrators verify recruiter accounts. The server checks permissions and ownership on every relevant action rather than trusting the frontend.

## Resume-ready bullets

Use only bullets you have personally understood, verified and can demonstrate. Do not claim employers used the project or that you achieved business impact without evidence.

**HireSmart | AI-assisted Recruitment Portal**
*Java 21, Spring Boot, React, MySQL, Spring Security, JWT, Spring AI, Docker*

- Built a role-based recruitment portal supporting job posting, search, PDF resume uploads, applications and interview scheduling.
- Implemented stateless JWT authentication, BCrypt password hashing, validated REST APIs and resource ownership checks.
- Designed relational entities with JPA/Hibernate, foreign keys, uniqueness constraints and transactional application updates.
- Implemented explainable skill-coverage matching using Apache PDFBox and optional Spring AI learning advice.
- Added JUnit tests, Swagger documentation, Docker Compose configuration and GitHub Actions CI.

## Interview questions

1. **Why use Spring Boot?** Auto-configuration and starter dependencies simplify setup; controllers, services and repositories separate responsibilities.
2. **How is a JWT validated?** The filter checks signature/expiry and retrieves the current user from the database. Roles aren't trusted from client input.
3. **Why BCrypt?** Adaptive, salted password hashing; the server stores only hashes, not plaintext passwords.
4. **How do you prevent IDOR?** Check candidate identity or recruiter ownership in the service before returning or mutating data, including PDF downloads.
5. **How are duplicate job applications prevented?** Service-level precheck improves feedback; a unique database constraint enforces the invariant even for concurrent requests.
6. **What is @Transactional?** Application changes and notification creation succeed atomically or roll back; email delivery is scheduled after a commit.
7. **What is optimistic locking?** @Version prevents two concurrent status updates from silently overwriting each other.
8. **How does matching work?** Deduplicated required skills, known aliases, token boundary checks and equal weights. 4/5 matched skills gives 80%. No ranking or automatic rejection.
9. **Why Spring AI separately?** Learning suggestions are optional, subject to provider availability, and do not change the deterministic score.
10. **Why DTOs?** Separate public API data from persistence entities, avoid accidentally exposing password hashes, and validate requests.
11. **How can you scale search?** Current demo search filters a small result set in memory. Move filtering and pagination to database queries and add indexes/full-text search.
12. **How would you productionize this?** Flyway migrations, TLS, token hardening, rate limits, password reset, PDF security scanning and object storage, auditing, observability, backups, stronger accessibility and testing.
13. **How is the UI connected?** Shared fetch wrapper adds bearer tokens and handles HTTP errors; separate role-specific views call backend endpoints.
14. **What happens if AI/SMTP fails?** Advice falls back to local tips. The persisted notification remains available even if asynchronous email delivery fails.

## Demonstration checklist

- [ ] Run the demo from both terminals.
- [ ] Explore all three roles.
- [ ] Read every service and explain each permission check.
- [ ] Upload the sample resume, compare score, apply and schedule an interview.
- [ ] Run the tests and understand assertions.
- [ ] Run MySQL profile if possible and inspect relationships in MySQL Workbench.
- [ ] Take original screenshots for GitHub; record a short walkthrough.
- [ ] Add your own improvements before applying for jobs.

## Suggested personal extensions

Implement database-side paging, test coverage for edge cases, keyboard-friendly modals, saved jobs, password reset, recruiter activity audit trails, a PDF object-storage integration, or employer search. Pick two features and be prepared to explain the implementation.
