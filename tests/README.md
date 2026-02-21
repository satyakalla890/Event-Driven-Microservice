# Tests Directory

Per standard Maven + Java conventions, all **Unit** and **Integration Tests** are located natively in `src/test/java`.
- `EventControllerTest.java` (Controller Unit Isolation logic)
- `EventProducerTest.java` (Mock Producer validation logic)
- `EventServiceTest.java` (Idempotency and Processing logic)
- `EventIntegrationTest.java` (End-to-end framework test using EmbeddedKafka)

## E2E Docker Compose Script
An additional explicit bash script `e2e.sh` is provided in this root mapping to test the actual running Docker Compose network endpoints for the final end-to-end user validations.

1. Ensure services are running via `docker-compose up -d`
2. Run `./e2e.sh`
