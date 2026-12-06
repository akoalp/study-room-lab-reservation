# Software requirements specification

Version 0.1 is the proposed baseline. Its policy choices are hypotheses for validation. Record later approvals and changes in [the evidence log](EVIDENCE.md) and update this document. Stakeholders, decision authority, risks and deferred scope appear in [the proposal](PROPOSAL.md).

## Scope and vocabulary

The system serves a synthetic campus catalog of study rooms and laboratories. A *resource* is a reservable space. A *reservation* is a record with an owner, resource, campus local start and end, and Active or Cancelled state. *Available* means the interval satisfies opening rules and does not overlap an active reservation at the time queried. Availability never holds a slot. One server owns one file. Opening rules apply to demo dates without a past-date or holiday restriction. Demo identities represent students and staff for role tests.

Sources: TOP is Assignment Topic 1, RULE is a proposed implementation policy requiring validation, and DEV is the course development and delivery requirement. Priority H is required for MVP and M is a measurable quality goal. All entries in the baseline carry status **Proposed**, version **0.1**. Verification methods name an automated test class or a planned check. Update status and version per ID in the evidence log when approved, changed or explicitly deferred.

## User requirements

| ID | Statement | Classification | Source | Rationale | Priority | Dependencies | Verification |
|---|---|---|---|---|---|---|---|
| UR-01 | Students shall view study rooms and laboratories. | User functional | TOP | Identify resources | H | SR-01/02 | Browser catalog |
| UR-02 | Students shall check a specific interval's availability. | User functional | TOP | Plan before booking | H | SR-03/04/06 | WorkflowTest |
| UR-03 | Students shall reserve a permitted, available slot. | User functional | TOP | Secure predictable access | H | SR-05/06/07 | WorkflowTest |
| UR-04 | Students shall see their own active and cancelled records. | User functional | RULE | Verify and manage requests | H | SR-02/08/12 | WorkflowTest |
| UR-05 | Owners and staff shall cancel active bookings within their authority. | User functional | TOP | Free unused slots | H | SR-09/10/12 | CancellationTest |
| UR-06 | Administrators shall see reservation records across identities. | User functional | TOP | Resolve scheduling conflicts | H | SR-02/11 | AdministrationTest |

## System requirements

| ID | Statement | Classification | Source | Rationale | Priority | Dependencies | Verification |
|---|---|---|---|---|---|---|---|
| SR-01 | The catalog shall expose name, identifier and category for each synthetic resource. | System functional | TOP | Distinguish spaces | H | None | Browser catalog/API |
| SR-02 | Reservation endpoints shall reject missing or invalid demo identities with 401. | System functional | RULE | Role context | H | None | WorkflowTest |
| SR-03 | The service shall reject unknown resource IDs with 404. | System functional | RULE | Valid references | H | SR-01 | BookingTest |
| SR-04 | The service shall accept only positive, same-day intervals inside 09:00–18:00, with duration at most 120 minutes; violations return 400. | System functional/domain | TOP/RULE | Restrict occupancy | H | SR-03 | TimeRulesTest |
| SR-05 | Successful creation shall return a unique identifier and Active state. | System functional | TOP | Manage later changes | H | SR-04/06/07 | WorkflowTest |
| SR-06 | The service shall reject overlapping active same-resource bookings with 409 and no write. Endpoints that touch shall be allowed. Cancelled entries shall be ignored for overlap. | System functional/domain | TOP | Avoid double allocation | H | SR-04 | BookingTest, CancellationTest |
| SR-07 | Concurrent same-slot requests shall produce at most one successful creation in the supported single process. | System functional/domain | TOP | Keep allocations consistent | H | SR-06 | BookingTest |
| SR-08 | The personal view shall return only the current identity's records, including cancelled entries. | System functional | RULE | Enable self-service | H | SR-02/05 | WorkflowTest, AdministrationTest |
| SR-09 | Only the owner or administrator shall cancel a known reservation; forbidden attempts return 403 with no mutation. | System functional/domain | TOP | Enforce authority | H | SR-02/05 | CancellationTest |
| SR-10 | Cancellation shall transition Active to Cancelled and release the interval. Unknown IDs return 404 and repeat cancellation returns 409. | System functional/domain | TOP/RULE | Consistent lifecycle | H | SR-09 | CancellationTest |
| SR-11 | Only administrators shall receive all reservations, including owners and both states; other identities receive 403. | System functional | TOP | Support oversight | H | SR-02/05 | AdministrationTest, WorkflowTest |
| SR-12 | Successful changes shall survive a restart using the same data path. Storage failures shall preserve the previous in-process state and return 500. | System functional | RULE | Demonstrate recovery | H | SR-05/10 | PersistenceTest plus smoke |
| NFR-01 | Two competing booking calls shall yield exactly one success in each of 20 runs on Java 21, one process and an empty dataset at each run. | System non-functional/reliability | TOP | Confidence in single-instance service | H | SR-07 | Repeat BookingTest concurrent case 20 times and record runner |
| NFR-02 | All two seeded records and both states shall survive a stop/start of the Docker release with the same local volume. | System non-functional/recoverability | DEV | Preserve demo bookings | H | SR-12 | Manual container drill, capture before and after |
| NFR-03 | At least 2 of 2 peer participants shall complete availability, booking and cancellation in at most three minutes each on a laptop browser using synthetic data, without facilitator intervention. | System non-functional/usability | RULE | Verify understandable workflow | M | UR-02/03/05 | Observe and record anonymized durations/errors |
| NFR-04 | On a Java 21 laptop with two CPU threads available and up to 100 stored rows, 30 sequential localhost availability requests following five warm-ups shall complete individually within 250 ms. | System non-functional/performance | RULE | Keep interactive checks responsive | M | SR-04/06 | Script times and environment, record maximum |
| DEV-01 | A normal change shall require another team member's review and successful CI before merge. | System non-functional/organizational | DEV | Protect integration | H | GitHub repository | PR and CI links |

## Interfaces

The English browser UI serves the demo workflow. HTTP exposes GET /health, /api/resources, /api/availability, /api/bookings and /api/admin/bookings. POST /api/bookings and /api/cancel require the demo action header and use URL-encoded query parameters. Start and end are ISO local date-time values; booking IDs are UUIDs. Responses are UTF-8 text or tab-separated records. The file stores IDs, owner, resource, timestamps and cancellation flag. No external identity provider or calendar is integrated.

## Operation forms

### F1 Reserve a slot

Input: demo identity, resource ID, local start and end. Preconditions: recognized identity, known resource, valid interval. Processing: serialize the active-overlap check and write in one call. On success, return 201 and the ID after saving an Active row. An overlapping interval returns 409 with no new record. Invalid values return 400, unknown resource 404 and write failure 500. A same-resource interval touching a boundary is legal.

### F2 Cancel a reservation

Input: current identity, cancellation target UUID and server-derived administrator role. Preconditions: valid identity and known ID. First verify ownership or administrator role, then verify that the record is Active. Return 200 and preserve the historical row as Cancelled after saving. A missing record returns 404, a forbidden actor 403, a repeated authorized cancellation 409 and storage failure 500. A valid cancellation frees the slot for a subsequent request.

| Known ID | Authorized actor | Active | Store succeeds | Outcome |
|---|---|---|---|---|
| No | Any | Any | N/A | 404 and no change |
| Yes | No | Any | N/A | 403 and no change |
| Yes | Yes | No | N/A | 409 and no change |
| Yes | Yes | Yes | No | 500 and no state change |
| Yes | Yes | Yes | Yes | 200, mark Cancelled and free slot |

## Acceptance scenarios

1. **Normal and adjacency.** With empty Study Room 1 and Student 1 selected, check 10:00–11:00 and reserve it. The response is 201 and the personal view shows Active. Student 2 sees 10:00–11:00 as occupied and can book 11:00–12:00. Two active adjacent rows remain.
2. **Concurrent contention.** With Laboratory 1 empty, two students simultaneously request 10:00–11:00. An availability read by both may have shown Available. Exactly one creation succeeds, the other returns 409, and one active row survives restart.
3. **Authorization and release.** Given Student 1's active booking, Student 2 attempts cancellation and receives 403 while the booking remains active. Administrator sees the row and cancels it, and Student 2 may immediately reserve the old interval. The cancelled original remains in history.

## Models, design and change control

See [UML and architecture](MODELS.md). Validate at least one ambiguous rule with a stakeholder and independently review the baseline for completeness, consistency, realism, traceability and feasibility. Log genuine change requests with source, rationale, impact, decision and results. Prepare a rule change against an already implemented behavior using the approved revision, a failing test, corrected implementation and full regression tests.
