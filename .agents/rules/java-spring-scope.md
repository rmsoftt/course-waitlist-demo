---
trigger: always_on
---
# Spring Boot Service Slice Rules
- **Scope**: Single-offering enrollment, drop, and FIFO waitlist promotion slice (`enroll`, `drop`, status query) in Spring Boot. No UI/frontend, catalog, payments, IAM, multi-term, external DB/infra, or policy engine.
- **Spring Boot & Domain Invariants**:
  - Keep business rules and per-offering concurrency control (`ReentrantLock` or repository/transaction pattern) in the service/domain layer, not controllers.
  - Enforce prerequisite eligibility before enrollment or waitlist entry.
  - Prevent duplicate enrollment or duplicate waitlist records for a learner.
  - On seat release, promote the earliest eligible learner in FIFO order and **skip-and-evict** ineligible candidates consistently so they never block eligible learners behind them.
  - Reject invalid, unknown, duplicate, or repeated requests cleanly without corrupting capacity, enrollment, or waitlist state.
  - Preserve `0 <= enrolled <= capacity` and disjoint enrolled/waitlist sets.
- **Token & Context Hygiene**:
  - Inspect only files relevant to the current step; do not re-read unchanged files or dump full source files/logs into chat.
  - Report concise diffs, test pass/fail counts, risks, and AI review decisions (`accepted` / `edited` / `rejected`).
  - Never include secrets, credentials, or sensitive personal data in code, tests, or prompt records.