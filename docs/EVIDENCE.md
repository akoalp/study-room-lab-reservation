# Evidence index and team records

| Artifact | Version or link |
|---|---|
| Shared repository and Project | Add verified GitHub URLs |
| Requirements and models | [SRS](SRS.md), [models](MODELS.md), [proposal](PROPOSAL.md) |
| Kanban policies | [Board](BOARD.md) |
| TDD and review records | Add five or more attributable revision, issue and PR links below |
| CI, release, deploy, rollback | Add run, artifact, tag/revision and recovery links |
| Test results and coverage | Add report link, counts, scope, exclusions and line coverage |
| Client/independent review and changes | Link dated records below |
| Defects, improvements and metrics | Link records below and add snapshot URLs |
| User guidance | [README](../README.md), [operations](OPERATIONS.md) |

## Elicitation, validation and acceptance

Use an interview and a separate prototype walkthrough or structured document analysis. Sample interview questions: When may a room be reserved? Is touching the previous end time acceptable? Who can cancel? What should staff see? In the prototype, ask a user to book, discover an overlap and cancel. Record their actual words or observations and derived candidates. For each case record date, participants/roles, technique, source link, findings, assumptions, conflicting expectation, resolution and resulting requirement IDs. For the independent review record reviewer, findings on validity/consistency/completeness/realism/verifiability/traceability and resolution. Record actual acceptance or pending status.

| Date UTC | Participants and roles | Technique or review | Finding and source | Decision or question | IDs and status/version |
|---|---|---|---|---|---|

## Requirements changes

| CR | Date | Requester/source | Reason | Affected IDs, old and new behavior | Impact | Decision/status | Issue/PR/tests |
|---|---|---|---|---|---|---|

## Traceability and individual contribution

| Ticket | Requirements | Main tests | Planned owner | Red SHA and failure link | Green SHA and run link | Refactor SHA or reason | PR and reviewer |
|---|---|---|---|---|---|---|---|
| K01 | UR-02, SR-04 | TimeRulesTest | Mert | Pending | Pending | Pending | Pending |
| K02 | UR-02/03, SR-03/05/06/07 | BookingTest | Sencer | Pending | Pending | Pending | Pending |
| K03 | UR-05, SR-09/10 | CancellationTest | Alp | Pending | Pending | Pending | Pending |
| K04 | UR-04/06, SR-08/11 | AdministrationTest | Rafet | Pending | Pending | Pending | Pending |
| K05 | SR-12, NFR-02 | PersistenceTest | Tarık | Pending | Pending | Pending | Pending |
| K06 | UR-01–06, SR-01/02 | WorkflowTest and browser check | Rafet | N/A | Pending | N/A | Pending |

## Defects and controlled diagnostic exercises

| ID/type | Symptom and discovery | Requirement/severity | Root cause | Corrective action | Regression evidence |
|---|---|---|---|---|---|

## Checkpoints and improvements

| Time UTC | WIP | Weekly throughput | Median cycle hours and n | Ages of open items | Bottleneck and evidence |
|---|---|---|---|---|---|

| Date | Measured observation and before link | Policy or technical change with issue | After observation and comparable time window |
|---|---|---|---|

## Assistance disclosure

AI assistance produced a reference implementation, a requirements draft, test scaffolding and a staged handoff. For each adopted output record the artifact/commit, the team member who checked it, their verification and substantive corrections. Prewritten Red exercises are clearly identified as assisted references. Use the real approved requirement changes and findings to demonstrate original test-first development and record genuine activities.
