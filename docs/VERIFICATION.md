# Verification report

## Passed

- Frontend dependency installation and Vite production build.
- Java 21 backend compilation (Eclipse Java compiler used in the verification environment, which provides a Java 21 runtime but not javac).
- Three unit tests: alias matching and token boundaries; 80% skill coverage; empty requirement handling.
- One Spring Boot integration test against H2: unauthenticated access, role registration restrictions, recruiter verification, job publication/search, PDF parsing, skill scoring, application submission, duplicate prevention, recruiter permission checks, shortlisting, interview scheduling, candidate tracking, notifications and admin API restrictions. **4 tests passed, 0 failures, 0 errors.**
- Browser smoke test with real React and Spring Boot processes: candidate sign-in, PDF upload, job search, 80% skill match, local advice, apply, recruiter sign-in, shortlist and schedule interview, admin sign-in/user listing, mobile navigation. No JavaScript page errors during the tested workflow.
- Desktop screenshots captured from the running application.

## Not tested in this environment

- MySQL server and Docker container build/runtime (Docker and MySQL are not installed here).
- Live OpenAI API calls and SMTP email (requires credentials and external access).
- Full production deployment, cross-browser accessibility and load testing.

The standard delivered Maven project uses JDK 21's javac. The alternate compiler configuration used solely for environment verification is not required or included in the source archive.
