# Course Waitlist Demo (Spring Boot + Gradle + Antigravity Setup)

## Prerequisites
- **Java 25** (`java -version`)
- **Gradle 9.1+** (or `./gradlew`)

## Build & Run Tests
```bash
chmod +x gradlew
./gradlew clean test
```

## Run the Spring Boot Application
```bash
./gradlew bootRun
```
The server starts on `http://localhost:8080` with seeded offering `CS-201-FALL` (capacity `2`, prerequisite `CS-101`).

## Sample API Requests
```bash
# Inspect offering state
curl -s http://localhost:8080/api/offerings/CS-201-FALL

# Enroll learner-1
curl -s -X POST http://localhost:8080/api/offerings/CS-201-FALL/enroll \
  -H "Content-Type: application/json" -d '{"learnerId":"learner-1"}'

# Drop learner-1 (promotes earliest eligible waitlisted learner if any)
curl -s -X POST http://localhost:8080/api/offerings/CS-201-FALL/drop \
  -H "Content-Type: application/json" -d '{"learnerId":"learner-1"}'
```

## Antigravity Agent Setup
- `AGENTS.md`: Root project rules for low-token scoped execution.
- `.agents/rules/java-spring-scope.md`: Always-on workspace rule enforcing Java 25, Spring Boot 4.1.2, Lombok, and concise responses.
- `.agents/workflows/waitlist-slice.md`: `/waitlist-slice` slash workflow for verification and documentation updates.

## Limitations & Follow-Up Risks
- **In-Memory State**: Data resets when the JVM stops; production persistence would require transactional DB locking (`SELECT ... FOR UPDATE` or optimistic `@Version`).
- **Single-Node Locking**: `ReentrantLock` is scoped per JVM; multi-instance deployments need distributed coordination or database serialization.
- **No Idempotency Keys**: Retried `POST /enroll` requests return `409 Conflict` rather than replaying a prior success response.
