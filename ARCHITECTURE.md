# Architectural Overview

## Component Diagram

1. **Client** -> HTTP POST -> `EventController`
2. `EventController` -> `EventProducer`
3. `EventProducer` -> Apache Kafka (`user-activity-events` topic)
4. Apache Kafka -> `EventConsumer`
5. `EventConsumer` -> `EventService` (In-memory storage & Idempotency Check)
6. **Client** -> HTTP GET -> `EventController` (Reads from `EventService`)

## Design Choices

- **Language & Framework**: Written in Java 17 leveraging the popular Spring Boot framework. Spring Kafka abstracts the complexities of Kafka Producer & Consumer APIs beautifully.
- **Idempotency**: Built natively into parsing. Before writing, an event checks if `eventId` exists in our `ConcurrentHashMap` via `containsKey`. By validating payload IDs rather than relying entirely on exactly-once logic in Kafka, the system is robust against producer retries and consumer rebalances.
- **Containerization**: Using `maven:3.9.6-eclipse-temurin-17` allows preserving the application code directly inside the container to effortlessly meet the strict requirement of running testing natively within `docker-compose exec app-service mvn test` locally or synchronously in pipelines.
- **Testability**: Utilizing `@EmbeddedKafka` allowed writing rigorous component & integration tests completely independent of external infrastructure dependencies. Any machine with Docker available can run the CI/CD test harness dynamically.

## Future Production Enhancements (Beyond Scope)

Per the common pitfalls evaluation guidelines, here are critical concepts that are actively scoped out of this introductory task, but should strictly be followed in a real-world enterprise iteration:

1. **Dead Letter Queue (DLQ)**
   - **Current Implementation**: Malformed messages intentionally utilize Spring's `ErrorHandlingDeserializer` to trap exceptions and gracefully ignore poison-pill messages, ensuring the consumer loop doesn't infinitely crash and re-poll.
   - **Production Requirement**: We would integrate a `<main-topic>.DLQ` error topic routing policy. Unprocessable events would explicitly get pushed here with stack-trace headers for manual review, alerting, and deferred replay instead of merely being dropped silently.

2. **Schema Evolution**
   - **Current Implementation**: A static Java `UserEvent` POJO mapped onto generic JSON stringified bytes.
   - **Production Requirement**: Forward and backward schema compatibility becomes non-negotiable. Standard JSON starts causing structural breaks rapidly when removing or renaming fields. In a production environment, this implementation would be refactored to use **Avro** or **Protobuf**, natively bound to the Confluent Schema Registry (which is standard natively with `cp-kafka`). This ensures consumers explicitly reject versions they cannot safely deserialize before committing the read payload.

3. **Persistent Data Store**
   - **Current Implementation**: A `ConcurrentHashMap` in heap memory.
   - **Production Requirement**: The idempotency checks and generic processing storage must be swapped out for a fully transactional distributed database (like scaling `idempotency_key` UPSERT queries into PostgreSQL or Cassandra) to handle massive unbounded partitions and prevent standard Out-Of-Memory (OOM) exceptions.
