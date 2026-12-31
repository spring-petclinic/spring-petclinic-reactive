# Reactive Implementation of Spring PetClinic

![Spring PetClinic Reactive](hero.png)

This repository is a fully reactive REST implementation of the **Spring PetClinic** sample application built with **Spring Boot 4.2**, **Java 21**, **Spring WebFlux**, and **Spring Data Cassandra Reactive**, paired with the pinned [`spring-petclinic-angular`](https://github.com/spring-petclinic/spring-petclinic-angular) frontend submodule.

## Technology Stack

* **Java 21** (no Lombok — Java `record` types for Cassandra entities and REST DTOs)
* **Spring Boot 4.2** & **Spring WebFlux** (non-blocking reactive REST API)
* **Spring Data Cassandra Reactive** (`ReactiveCassandraRepository` + Apache Cassandra Java Driver 4.19)
* **Apache Cassandra 5.0** (local via Docker Compose / Testcontainers, with optional **DataStax Astra DB** support)
* **Spring Security 7** (optional HTTP Basic authentication toggled via `petclinic.security.enable`)
* **SpringDoc OpenAPI 3 / Swagger UI** (`/swagger-ui.html`, `/v3/api-docs`)
* **Observability**: Spring Boot Actuator, Prometheus metrics (`/actuator/prometheus`), Grafana, Micrometer Tracing (Brave) + Zipkin
* **Testing**: JUnit 5, Reactor `StepVerifier`, `@WebFluxTest` + `@MockitoBean`, and end-to-end **Testcontainers Cassandra 5.0** (`@ServiceConnection`)

## Getting Started

### Prerequisites

* **Java 21+**
* **Docker** (for Apache Cassandra 5.0 and Testcontainers)
* **Node.js 24+** (only if running the Angular frontend directly without Docker)

Clone the repository with its `spring-petclinic-angular` submodule:

```bash
git clone --recurse-submodules https://github.com/spring-petclinic/spring-petclinic-reactive.git
cd spring-petclinic-reactive
```

### Build and Run Tests

Tests include unit tests (`StepVerifier`), WebFlux slice tests (`@WebFluxTest`), security tests, and a full integration test against an Apache Cassandra 5.0 container via Testcontainers:

```bash
./mvnw verify
```

### Run Locally (Backend + Cassandra)

1. Start Cassandra (and optionally Zipkin, Prometheus, and Grafana):

```bash
docker compose up -d cassandra
```

2. Run the reactive backend:

```bash
./mvnw spring-boot:run
```

On startup, the application automatically creates the `spring_petclinic` keyspace, creates the Cassandra tables (`schema-action: create-if-not-exists`), and seeds the canonical PetClinic dataset when tables are empty.

* **REST API**: `http://localhost:9966/petclinic/api/...`
* **Swagger UI**: `http://localhost:9966/swagger-ui.html` (root `/` redirects here)
* **Actuator / Prometheus**: `http://localhost:9967/actuator/health`, `http://localhost:9967/actuator/prometheus`

### Run the Angular Frontend

From the pinned `spring-petclinic-angular` submodule:

```bash
cd spring-petclinic-angular
npm ci
npm start
```

Open `http://localhost:4200`.

### Run the Full Stack with Docker Compose

Build and start Cassandra 5.0, the reactive backend, the Angular frontend, Zipkin, Prometheus, and Grafana together:

```bash
docker compose up --build
```

| Service | URL |
|---|---|
| Angular Frontend | `http://localhost:8080` |
| Reactive API & Swagger UI | `http://localhost:9966/swagger-ui.html` |
| Actuator / Metrics | `http://localhost:9967/actuator` |
| Zipkin Tracing UI | `http://localhost:9411` |
| Prometheus | `http://localhost:9091` |
| Grafana | `http://localhost:3002` |

## Optional Configuration

### Enable HTTP Basic Security

Security is disabled by default (`petclinic.security.enable=false`). To enable HTTP Basic authentication (`user`/`user` and `admin`/`admin`):

```bash
SECURE_API=true ./mvnw spring-boot:run
```

### Connect to DataStax Astra DB

To run against a managed DataStax Astra DB instance instead of local Cassandra:

```bash
CASSANDRA_USE_ASTRA=true \
CASSANDRA_KEYSPACE_CREATE=false \
CASSANDRA_KEYSPACE_NAME=<your-keyspace> \
ASTRA_DB_BUNDLE=/path/to/secure-connect-bundle.zip \
ASTRA_DB_USERNAME=<client-id> \
ASTRA_DB_PASSWORD=<client-secret> \
./mvnw spring-boot:run
```

## Cassandra Data Model

The relational PetClinic domain (`Owner` → `Pet` → `Visit`, `Vet` ↔ `Specialty`, `PetType`) is stored in Cassandra using denormalized partition/clustering keys (see [ddl-schema.cql](src/main/resources/cassandra/ddl-schema.cql)):

* `petclinic_owner` — `PRIMARY KEY ((id))` + secondary index on `last_name`
* `petclinic_pet_by_owner` — `PRIMARY KEY ((owner_id), pet_id)`
* `petclinic_visit_by_pet` — `PRIMARY KEY ((pet_id), visit_id)`
* `petclinic_vet` — `PRIMARY KEY ((id))` + `specialty_ids set<int>`
* `petclinic_pet_type` — `PRIMARY KEY ((id))`
* `petclinic_specialty` — `PRIMARY KEY ((id))`

## Contributing

The [issue tracker](https://github.com/spring-petclinic/spring-petclinic-reactive/issues) is the preferred channel for bug reports, feature requests, and pull requests.

## License

This project is released under the [Apache License 2.0](LICENSE.md).
