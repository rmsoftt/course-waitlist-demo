# Course Waitlist Slice Rules
- Scope: Single course offering only (`enroll`, `drop`, `getOfferingStatus`).
- Out of scope: UI/frontend, catalog, payments, IAM, multi-term, DB/infra, policy engine.
- Policy: Enforce prerequisites before enroll/waitlist; on seat open, promote earliest eligible learner in FIFO order and **skip-and-evict** ineligible candidates so they never block the queue.
- Invariants: `0 <= enrolled <= capacity`; enrolled and waitlist are disjoint with unique learner IDs; duplicate/invalid requests fail cleanly without mutating state.
- Concurrency: Preserve per-offering `ReentrantLock(true)` locking; test capacity, full waitlist, duplicates, FIFO promotion, prerequisite failure, invalid/repeated drops, and concurrency.
- Docs: Maintain concise `DESIGN.md`, `AI_PROMPT_RECORD.md` (prompts, AI summary, accept/edit/reject, verification), run commands, and limitations/risks.
