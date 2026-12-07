# Spring Boot TDD — Layered Task Manager API

A RESTful Task Manager service built with **Java** and **Spring Boot 4** following strict **Test-Driven Development (Red-Green-Refactor)** principles.

Developed and refactored as a hands-on verticalization on modern Spring Boot testing patterns, inspired by Maaike van Putten's LinkedIn Learning course *Test-Driven Development with Spring Boot*.

---

## Testing Strategy & Architecture

Rather than loading the full Spring application context for every test, this codebase isolates each architectural layer using the right level of test granularity:

* **Web Layer (`TaskControllerTest`) — `@WebMvcTest` Slice:** Verifies HTTP request/response contracts, status codes (`200`, `201`, `204`, `400`, `404`), `Location` headers, Bean Validation (`@Valid`), and exception mapping via `MockMvc` with a mocked service layer.
* **Service Layer (`TaskServiceTest`) — Pure JUnit 5 + Mockito:** Sub-second unit tests verifying business rules, repository interactions, and `TaskNotFoundException` handling without spinning up any Spring context.
* **Persistence Layer (`TaskRepositoryTest`) — `@DataJpaTest` Slice:** Integration tests backed by an in-memory **H2** database using `saveAndFlush()` to ensure SQL statements and schema constraints are eagerly executed against the database rather than masked by Hibernate's first-level cache.

---

## Development & Refactoring Workflow

The repository history reflects an incremental TDD progression across architectural layers (`Repository` → `Service` → `Controller`), followed by a dedicated refactoring pass (`tdd-refactoring` branch) with atomic per-layer commits to:
* Deduplicate test fixtures via `@BeforeEach` setups
* Enforce strict JPA persistence flushing (`saveAndFlush`) and entity safety (`@Getter`/`@Setter` instead of `@Data` on `@Entity`)
* Tighten Bean Validation (`@NotBlank`) and HTTP contract assertions

---

## Tech Stack

* **Language:** Java
* **Framework:** Spring Boot 4.x (Web, Data JPA, Validation)
* **Database:** H2 (in-memory for runtime & persistence slice tests)
* **Testing:** JUnit 5, Mockito, Spring Boot Test (`@WebMvcTest`, `@DataJpaTest`, `MockMvc`)
* **Build Tool:** Maven (`./mvnw`)

---

## API Endpoints

| Method | Endpoint | Description | Success Status |
| :--- | :--- | :--- | :--- |
| `GET` | `/tasks` | Retrieve all tasks | `200 OK` |
| `GET` | `/tasks/{id}` | Retrieve a task by ID | `200 OK` |
| `POST` | `/tasks` | Create a new task (`title` required, max 100 chars) | `201 Created` |
| `PUT` | `/tasks/{id}` | Update an existing task's title and status | `200 OK` |
| `DELETE` | `/tasks/{id}` | Delete a task by ID | `204 No Content` |

---

## Running the Tests

Clone the repository and run the full test suite using the Maven Wrapper:

```bash
git clone [https://github.com/massimilianobocchieri/spring-boot-tdd-task-manager.git](https://github.com/massimilianobocchieri/spring-boot-tdd-task-manager.git)
cd spring-boot-tdd-task-manager
./mvnw test