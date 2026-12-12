# Study Room and Laboratory Reservation
## Software Engineering Semester Project

**Method:** Kanban

**Team:** Mert Yüksel, Muhammed Sencer Dede, Ahmet Alp Özdemir, Rafet Taşkın, Tarık Bozğan

**Document status:** Technical report with team evidence pending.

### 1. Product and client

The application helps students reserve shared study rooms and laboratory space. It exposes available intervals, blocks overlapping active reservations, shows a student's booking history, supports authorized cancellation and provides a staff overview. A university space coordinator is the simulated client. Students, administrators and laboratory instructors have different priorities around access, coordination and predictable schedules. The planned independent reviewer is an instructor or a peer team. Record the actual role-player, validation findings and acceptance outcome in the evidence index.

The MVP uses a small synthetic catalog and public demo identities. University authentication, recurring reservations and external calendars sit outside scope. The single-writer architecture limits deployment to one process per data file.

### 2. Requirements and design

The SRS documents six user requirements, twelve functional system requirements, four measurable product quality requirements and a development control. Its proposed operating policy allows positive same-day intervals within 09:00–18:00, capped at two hours. Intervals use half-open endpoints to admit adjacent bookings. Authorization depends on the authenticated demo role and the booking owner. The service checks and writes under the same lock to prevent a lost update or a double booking.

The browser communicates with a Java HTTP adapter. The domain service validates rules and commits a new local file snapshot before exposing the changed state. Java 21, Maven, JUnit 5 and Docker make the classroom application reproducible. The domain and interaction models appear in [MODELS](MODELS.md). The detailed requirements, decision table and acceptance scenarios appear in [SRS](SRS.md).

Complete the client interview and prototype walkthrough records using actual observations. For each accepted change, link the request, decision, updated requirement and tested revision. Identify at least one approved change to an implemented rule and its replaced expectation.

### 3. Kanban and integration

[Jira Campus Reservations](https://ahmetalpozdemir.atlassian.net/jira/software/projects/CR/boards/34) represents work from Backlog through Ready, In Progress, Review and Done. The team policy limits In Progress to three and Review to two. Work starts when pulled into In Progress and ends when accepted work reaches Done. Blocked items stay within their current limits. Jira issues, reviewed GitHub PRs and CI runs link the work to implementation. See [BOARD](BOARD.md).

| Checkpoint | Target outcome | Evidence to add |
|---|---|---|
| Week 1 | Baseline, board, initial core rules and CI | Figure 1, proposal decision, first reviewed PR and Red/Green run |
| Week 2 | Integrated booking, cancellation and staff view | Figure 2, feedback, acceptance test, integrated release and deployment |
| Week 3 | Updated and versioned deliverable | Figure 3, changes, NFR results, recovery and final release |

**Figure 1. Jira board at the close of Week 1.** Insert dated board capture and link.

**Figure 2. Jira board at the integrated review in Week 2.** Insert dated board capture and link.

**Figure 3. Jira board at the release checkpoint in Week 3.** Insert dated board capture and link.

Use [EVIDENCE](EVIDENCE.md) for measured WIP, throughput, cycle time, age, an observed bottleneck and its response. Include two process improvements with before/after observations and links. The three-week schedule is the team's internal plan. The assignment specifies a Week 3 integrated progress report and a Week 6 final checkpoint. Keep the repository available for the official review.

### 4. Verification

| Jira work | GitHub evidence | Recorded result |
|---|---|---|
| [CR-2](https://ahmetalpozdemir.atlassian.net/browse/CR-2) | [Setup CI](https://github.com/akoalp/study-room-lab-reservation/actions/runs/47659365325) | CI passed. Tarık recorded independent setup verification in Jira. |
| [CR-3](https://ahmetalpozdemir.atlassian.net/browse/CR-3) | [PR #9](https://github.com/akoalp/study-room-lab-reservation/pull/9) | Merged after successful CI. |
| [CR-4](https://ahmetalpozdemir.atlassian.net/browse/CR-4) | [PR #10](https://github.com/akoalp/study-room-lab-reservation/pull/10) | Merged after successful CI. |
| [CR-5](https://ahmetalpozdemir.atlassian.net/browse/CR-5) | [PR #11](https://github.com/akoalp/study-room-lab-reservation/pull/11) | Green CI, Mert's approval and merge confirmed. |
| CR-6 through CR-9 | Final integration pull request | AI-assisted application of prepared patches. Team review and release acceptance remain pending. |


The tests cover time boundaries, adjacent and competing requests, ownership and administrator access, state transitions and snapshot recovery. Three HTTP workflow scenarios exercise successful booking, overlap rejection and authorized cancellation. The test strategy includes independent setup, measurable quality checks and controlled fault detection. The evidence index must identify the actual revision and output for each Red/Green cycle, together with its contributor and independent reviewer. The reference exercises come from prewritten assistance. Attribute them and include team-authored verification or test-first changes.

The supplied baseline was compiled for Java 21 and passed all 15 JUnit tests in local verification. JaCoCo recorded 77 covered lines out of 81 (95.1%) across Reservations, its nested types and TimeRules. These figures describe the supplied baseline.

For the team release record, enter its exact test totals, core coverage, the four quality-check measurements and the outcome of the three defect investigations. For any open defect or missing measurement, state the practical limitation and supporting link.

### 5. Delivery and operation

Release tags trigger a GitHub workflow that verifies the code, builds a versioned Docker image and deploys it to a temporary test runner. The health endpoint returns a short response. The runtime logs the server port and request I/O failure category. Follow [OPERATIONS](OPERATIONS.md) to demonstrate the isolated deployment and a rollback using retained demo data. Cite the tag, source SHA, artifact and outcome in the evidence index.

### 6. Final assessment

The reference implementation delivers a small end-to-end workflow designed for the course demonstration. Before submission, state actual scope changes, deviations from the three-week plan, the client decision, unresolved issues and the team's evidence-based lessons. Link each member's substantive requirement, implementation, test and review work. Record AI assistance and verification in [EVIDENCE](EVIDENCE.md). Use the quick-start procedure in the repository README for the live demonstration.
