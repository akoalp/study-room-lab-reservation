# Models and architecture

## Use cases

The boundary encloses the reservation system. Developer-facing health checks are outside this student-facing view.

```mermaid
flowchart LR
  Student[Student]
  Admin[Administrator]
  subgraph System["Reservation system"]
    Browse([Check availability])
    Book([Reserve space])
    Mine([View personal history])
    Cancel([Cancel reservation])
    All([Inspect all reservations])
  end
  Student --> Browse
  Student --> Book
  Student --> Mine
  Student --> Cancel
  Admin --> Cancel
  Admin --> All
```

## Domain classes

```mermaid
classDiagram
  class Reservations {
    available(resource, start, end)
    reserve(owner, resource, start, end)
    cancel(actor, administrator, id)
    mine(owner)
    all(administrator)
  }
  class Resource {
    id
    name
    category
  }
  class Booking {
    UUID id
    String owner
    LocalDateTime start
    LocalDateTime end
    boolean cancelled
  }
  class TimeRules {
    valid(start, end)
  }
  Reservations "1" o-- "3" Resource : catalogs
  Reservations "1" o-- "0..*" Booking : stores
  Resource "1" <-- "0..*" Booking : refers by ID
  Reservations ..> TimeRules : validates
```

## Successful booking sequence

```mermaid
sequenceDiagram
  actor Student
  participant Web as Browser
  participant API as HTTP server
  participant Domain as Reservations
  participant File as Snapshot
  Student->>Web: Select resource and interval
  Web->>API: POST booking with demo identity
  API->>Domain: Validate and reserve
  Domain->>Domain: Check active overlaps inside lock
  Domain->>File: Atomically replace snapshot
  File-->>Domain: Committed
  Domain-->>API: New booking ID
  API-->>Web: HTTP 201
```

## Cancellation sequence with alternative

```mermaid
sequenceDiagram
  actor Actor
  participant API as HTTP server
  participant Domain as Reservations
  participant File as Snapshot
  Actor->>API: POST cancellation
  API->>Domain: Cancel with server-derived role
  alt Other student owns the booking
    Domain-->>API: Forbidden
    API-->>Actor: HTTP 403
  else Owner or administrator and active
    Domain->>File: Replace snapshot
    File-->>Domain: Committed
    Domain-->>API: Cancelled record
    API-->>Actor: HTTP 200
  end
```

## Reservation lifecycle

```mermaid
stateDiagram-v2
  [*] --> Active: Valid booking persisted
  Active --> Cancelled: Authorized cancellation persisted
```

Cancelled records remain in history. Invalid, conflicting and failed requests do not create transitions. Model trace: creation sequence and domain classes cover SR-03–07 and SR-12. Cancellation sequence and state diagram cover SR-09/10/12. Record model revisions alongside any approved rule change.

## Decisions

The browser uses an English UI and a small HTTP interface. The server resolves synthetic roles, parses requests and maps validation results to HTTP. The domain owns availability, state transitions and synchronization. Using a single Java process and atomic file replacement makes deployment reproducible and allows concurrent HTTP requests to be tested. It limits deployment to one writer per file and provides no distributed transaction support. A timezone-free representation keeps campus opening-hour checks deterministic and avoids network or account setup for the demo. Outside campus-local contexts, production use would require an explicit timezone and real identity integration.
