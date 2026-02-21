# Event-Driven Microservice

This project is a foundational microservice that acts as both an Apache Kafka producer and consumer, built using Spring Boot. It demonstrates event-driven architecture principles, idempotency, and containerization with Docker.

## Project Architecture

- **Service Framework**: Spring Boot (Java 17)
- **Message Broker**: Apache Kafka (confluentinc/cp-kafka:7.4.0)
- **Containerization**: Docker & Docker Compose
- **Testing**: JUnit 5, Mockito, Testcontainers

The service exposes a REST API to generate events (`POST /events/generate`), pushes them to a Kafka topic (`user-activity-events`), consumes them via a Kafka listener, and stores them in an in-memory map. The API also allows querying the processed events (`GET /events/processed`). The consumer implements idempotency by tracking processed `eventId`s.

## Setup Instructions

### Prerequisites
- Java 17+
- Maven
- Docker and Docker Compose

### Running the Application

1. **Clone the repository** (if applicable) and navigate to the project directory:
   ```bash
   cd Event-Driven-microservice
   ```

2. **Start the Infrastructure**
   Start Kafka, Zookeeper, and the Spring Boot App service using Docker Compose:
   ```bash
   docker-compose up --build -d
   ```
   *Note: This might take a minute or two to start all the containers fully and for health checks to pass.*

3. **Verify the services are running**
   ```bash
   docker-compose ps
   ```
   You should see `zookeeper`, `kafka`, and `app-service` running.

### API Usage

#### 1. Generate an Event

**Endpoint:** `POST http://localhost:8080/events/generate`
**Content-Type:** `application/json`

**Sample Request:**
```json
{
  "userId": "user-12345",
  "eventType": "LOGIN",
  "payload": {
    "ipAddress": "192.168.1.100",
    "device": "mobile"
  }
}
```

**Sample Response (201 Created):**
```json
{
  "eventId": "ee223bed-27bc-4933-9bc7-c91f13b1f3c5"
}
```

#### 2. Get Processed Events

**Endpoint:** `GET http://localhost:8080/events/processed`

**Sample Response (200 OK):**
```json
[
  {
    "eventId": "ee223bed-27bc-4933-9bc7-c91f13b1f3c5",
    "userId": "user-12345",
    "eventType": "LOGIN",
    "timestamp": "2023-11-01T10:00:00Z",
    "payload": {
      "ipAddress": "192.168.1.100",
      "device": "mobile"
    }
  }
]
```

### Running Tests

You can run both unit and integration tests directly inside your running container as requested. The integration tests leverage Spring's EmbeddedKafka context.

```bash
# Run this while docker-compose up -d is actively running
docker-compose exec app-service mvn test
```

Or, run tests locally if Maven is installed:
```bash
mvn clean test
```

### Design Decisions

- **In-Memory Storage**: An in-memory map (`ConcurrentHashMap`) was chosen to handle local storage of processed messages to meet the "simplicity" requirement of the task while showcasing idempotency. In a production state, this would be swapped out entirely for a highly scalable operational datastore, like PostgreSQL or Cassandra.
- **Idempotency**: Based strictly on `eventId`. If an event is re-delivered by the broker (at-least-once delivery semantics), it's ignored.
- **Error Handling**: Graceful error handling via exceptions in consumers and straightforward 400 Bad Request / 500 error responses in the Controller tier.
- **Docker Health Checks**: Crucially added for sequencing Kafka start-up to wait upon Zookeeper readiness, and application startup to wait for Kafka broker readiness.
