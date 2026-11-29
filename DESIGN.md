# Design Specification: Course Waitlist Slice

## Service Boundary
The service slice (`CourseRegistrationService`) manages single-offering learner registration lifecycle operations (`enroll`, `drop`, and `getOfferingStatus`) exposed via a lightweight REST controller (`CourseOfferingController`). Out-of-scope concerns—such as multi-term course catalogs, payment holds, external IAM, and UI rendering—are excluded.

## Data & API Design
- **`CourseOffering`**: Aggregate root holding `offeringId`, `courseCode`, `requiredPrerequisiteCourseId`, positive `capacity`, an insertion-ordered `Set<String>` of enrolled learner IDs, an `ArrayDeque<String>` FIFO waitlist, and a per-offering fair `ReentrantLock`.
- **`Learner`**: Immutable record mapping `learnerId` to `Set<String> completedCourseIds`.
- **HTTP Endpoints**:
  - `GET /api/offerings/{offeringId}` — Returns current enrollment count, waitlist depth, and member snapshots.
  - `POST /api/offerings/{offeringId}/enroll` (`{"learnerId": "..."}`) — Enrolls or waitlists the learner (`200 OK`), or returns `422 Unprocessable Content` (prerequisite failure), `409 Conflict` (duplicate), or `400 Bad Request` (invalid input/unknown learner).
  - `POST /api/offerings/{offeringId}/drop` (`{"learnerId": "..."}`) — Drops an enrolled or waitlisted learner (`200 OK`) and atomically promotes the next eligible waitlisted learner if an enrolled seat opened.

## Enrollment & Capacity Invariants
1. **Capacity Bound**: Enrolled count never exceeds `capacity` and never drops below `0`.
2. **Mutual Exclusivity & Uniqueness**: Enrolled and waitlisted sets are disjoint, and neither structure contains duplicate learner IDs.
3. **Work-Conserving Seat Allocation**: Whenever eligible learners are waiting and seats are open, the seat is filled.

## Prerequisite & Waitlist Promotion Policy
- **Gatekeeping at Entry**: Learners must hold the offering's `requiredPrerequisiteCourseId` prior to enrollment **or** waitlist entry. Ineligible learners are rejected immediately (`PrerequisiteNotMetException`) and never enter the queue.
- **Skip-and-Evict at Promotion**: When an enrolled seat opens, `promoteEarliestEligible` polls from the head of the FIFO queue (`pollFirst`) and re-verifies prerequisite eligibility. If a waitlisted learner's prerequisite was revoked while waiting, they are **skipped and evicted** from the waitlist so they do not stall head-of-line promotion for subsequent eligible learners.
- **Waitlist Drop Support**: Calling `drop` for a learner currently on the waitlist removes them cleanly (`REMOVED_FROM_WAITLIST`) without affecting enrolled learners.

## Concurrency & Persistence Approach
- **Persistence**: `InMemoryCourseOfferingRepository` backed by `ConcurrentHashMap`.
- **Concurrency**: Each `CourseOffering` owns a fair `ReentrantLock(true)`. All state checks and mutations execute inside a `try/finally` lock block on that offering. Offering-level locking prevents race conditions (e.g., over-enrollment or lost waitlist promotions) without blocking operations on unrelated offerings.

## Run Commands
```bash
# Build and run all test cases (unit + concurrency)
./gradlew clean test

# Run application locally (port 8080)
./gradlew bootRun
```

## Limitations & Risks
- **In-Memory Volatility**: Offering and learner records are stored in memory (`ConcurrentHashMap`) and reset on process restart.
- **Single-JVM Lock Scope**: `ReentrantLock(true)` synchronizes operations within a single process; multi-instance deployment requires distributed locks or relational row-level locking (`SELECT ... FOR UPDATE`).
- **Network / Toolchain Dependency**: Running Gradle requires a Java 25 JDK runtime and a functional Gradle wrapper (`gradle-wrapper.jar`).
- **No Async Notification Pipeline**: Learner promotion occurs synchronously on `drop`; in a production system, an asynchronous notification or acceptance window would notify the promoted learner.
