---
description: Implement single-offering waitlist slice and JUnit/Spring tests
---
1. Inspect existing domain, repository, service, controller, exception handler, and test files; preserve existing locking/persistence conventions.
2. Implement or refine `enroll`, `drop`, status lookup, and FIFO skip-and-evict promotion while enforcing capacity, uniqueness, prerequisite, and invalid/duplicate request invariants.
3. Add or update JUnit 5 tests covering: available capacity, full waitlist, duplicate requests, prerequisite failure, FIFO promotion/eviction, invalid/repeated drops, and concurrent access.
4. Run the test suite (`./gradlew clean test` or project build command) and report changed files, test results, and any remaining gaps concisely.