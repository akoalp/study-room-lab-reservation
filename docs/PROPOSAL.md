# Project proposal

| Student | Primary responsibility |
|---|---|
| Mert Yüksel | Time rules and requirements baseline |
| Muhammed Sencer Dede | Availability, overlap and concurrency |
| Ahmet Alp Özdemir | Board coordination, cancellation and release |
| Rafet Taşkın | Administration and browser workflow |
| Tarık Bozğan | Persistence, integration and recovery |

The team will use Kanban to pull small, independently verifiable items as client decisions and reviews become available. The simulated client is a university space coordinator. Before development, appoint a real role-player and record their agreement. Ask another team or the instructor for an independent requirements review. The coordinator is the decision authority for booking policy and acceptance. Students want predictable and fair access. Staff operate the administrator view and want fewer allocation disputes. Lab instructors may be affected by reservations without using the system and want a predictable schedule. Raise policy conflicts with the coordinator in the weekly feedback issue and record unresolved questions before carrying assumptions forward.

The minimum product delivers catalog and availability, booking with conflict handling, personal history, cancellation and administrator oversight. The app uses local synthetic identities and data. University SSO, external calendars and recurring reservations are deferred. Java 21, Maven, JUnit 5, a Java HTTP server, a simple browser UI and Docker fit a single-instance classroom demo. GitHub Issues and Projects hold operational history. Pull requests and GitHub Actions connect code review, testing and package delivery.

Candidate requirements are UR-02 for slot visibility, UR-03 for conflict-safe booking and UR-05 for controlled cancellation. For example, with Study Room 1 booked from 10:00 to 11:00, a second 10:30–11:30 request should return a conflict without creating a record. A request from 11:00 to 12:00 should succeed. Review the opening hours and booking limit with the client before claiming approval.

| Risk | Owner | Likelihood | Impact | Mitigation |
|---|---|---|---|---|
| Both concurrent requests succeed | Sencer | Medium | High | Atomic rule check and update in one process, plus a two-caller test |
| Data is lost during restart | Tarık | Medium | High | Atomic snapshot and retained volume with restart and rollback drills |
| Policy conflicts delay approval | Mert | Medium | High | Ask for examples early and track assumptions and decisions |
| Review queues grow | Alp | Medium | Medium | Limit Review to two and pull review before starting another card |
| Setup fails on an independent machine | Rafet | Medium | High | Verify README, container and smoke check from a clean checkout |
