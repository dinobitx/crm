
# Simple CRM System (Test Assignment)

This project is an implementation of a simplified **CRM system** for a test assignment.
It provides basic management of **clients**, **contacts**, **tasks** and real‑time
notifications about important events.

The application is built with **Spring Boot** and **Thymeleaf** and runs with
**PostgreSQL**, **Redis** and **WebSocket** support. Optional logging integration
with **ELK / Logstash** is also included.

---

## 1. Domain model

The data model follows the assignment specification.

### Client

- `id` – primary key  
- `companyName` – company title  
- `industry` – industry / domain  
- `address` – company address  

### Contact

- `id` – primary key  
- `firstName`  
- `lastName`  
- `email`  
- `phone`  
- `client` – reference to **Client** (many contacts per client)

### Task

- `id` – primary key  
- `description` – task description  
- `status` – `OPEN`, `IN_PROGRESS`, `DONE`  
- `dueDate` – deadline (date + time)  
- `contact` – reference to **Contact**; through contact the task is related to a client

### Additional entities (optional part of assignment)

- **User** – system user for authentication & authorization  
- **ChatRoom / ChatMessage** – group chats related to tasks  
- **Subscription** – subscription of a user to a client or task for event notifications  
- **Notification** – stored notifications displayed in the UI

---

## 2. Features

### Core requirements

- CRUD for **clients** and **contacts**
  - create / update / delete client
  - create / update / delete contact linked to a client
  - search clients and contacts by text query

- Task management
  - create task for a selected contact
  - change task status
  - edit / delete tasks
  - view tasks for the selected client

- View interactions per client/contact
  - contact list per client
  - task list per client and per contact
  - basic audit log of important actions (task status change, delete, etc.)

- Search
  - client search by company name / industry / address
  - contact search by name / email within selected client

- Real‑time notifications (WebSocket)
  - notifications on task status changes, new tasks and chat messages
  - counter of unread notifications in the header
  - notification panel with history
  - toast pop‑ups for new events

### Additional requirements implemented

- REST API for external integrations (JSON under `/api/**`)
- Group chats for tasks (WebSocket based)
- Subscriptions to specific clients and tasks
  - user can subscribe/unsubscribe to events
  - only subscribers receive WebSocket events for that entity
- Logging and audit
  - audit service records important user actions
  - Logback configuration for structured logs
  - optional Logstash TCP appender for integration with ELK stack
- Data export
  - export tasks of a client to **Excel** and **PDF** from the UI

---

## 3. Technology stack

- **Java 17**
- **Spring Boot** (Web, Data JPA, Security, WebSocket, Validation)
- **Thymeleaf** + Bootstrap – simple UI
- **PostgreSQL** – main database
- **Flyway** – DB migration scripts (`src/main/resources/db/migration`)
- **Redis** – caching of frequently requested DTO lists
- **Spring Cache** – cache abstraction over Redis
- **Spring Security** – form login with simple in‑DB users
- **SockJS + STOMP** – WebSocket messaging
- **Logback + Logstash encoder** – structured logging
- **Maven** – build tool
- **JUnit 5 / Spring Test** – unit and integration tests
- **Docker & docker‑compose** – local environment

---

## 4. Architecture overview

- Layered structure: **controller → service → repository → entity**.
- DTO mappers used between entities and REST/Thymeleaf views.
- Caching is applied at the **service** layer for read‑only methods:
  - lists of clients
  - tasks by client
  - tasks by status
- Cache eviction is triggered on create/update/delete in the corresponding services.

### WebSocket & subscriptions

- Endpoint: `/ws` (SockJS + STOMP)
- Users subscribe to:
  - `/topic/notifications/{username}` – personal notification stream
  - additional destinations for chats
- For each domain event (task changed, task created, chat message, etc.):
  - service records audit
  - finds all **Subscription** entities for the relevant client/task
  - sends notifications only to subscribed users

---

## 5. Security

- Spring Security form login
- Simple roles: `ADMIN` and `USER` (can be extended)
- Basic method security on admin‑only operations can be added if required.

For the test task the focus is on having authentication & authorization in place
rather than a complex user management UI.

---

## 6. Running the application

### Prerequisites

- Java 17+
- Maven 3.9+
- Docker & docker‑compose (for full stack with PostgreSQL/Redis/Logstash)

### 6.1. Start via Docker (recommended)

1. Copy `.env.example` to `.env` (or use provided `.env`) and adjust if needed.
2. Build and start all services:

   ```bash
   mvn clean package -DskipTests
   docker-compose up --build
   ```

3. Open the app in a browser:

   - http://localhost:8080

4. Default credentials (can be changed in data migration or application config):

   - **login:** `admin`  
   - **password:** `admin`

The `docker` Spring profile is used automatically for the `app` container.

### 6.2. Run locally without Docker

1. Start PostgreSQL and Redis locally or in containers.
2. Adjust **application-local.yml** (or `application.properties`) with proper DB and Redis settings.
3. Run the application:

   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=local
   ```

### 6.3. Test profile

For automated tests a lightweight `test` profile is used.

Example (inside IDE or CLI):

```bash
mvn test -Dspring.profiles.active=test
```

The profile configures an in‑memory database (or a dedicated test DB) and disables
external integrations such as Logstash.

---

## 7. Using the UI

1. Log into the application.
2. **Clients column**
   - create a client
   - search/select client
   - subscribe to client events
3. **Contacts column**
   - add contacts for the selected client
   - search contacts
4. **Tasks column**
   - create tasks for a selected contact
   - update status, due date, description
   - open chat for a task, subscribe to task events
   - export tasks of a client to Excel/PDF
5. **Notifications**
   - notification counter in the header
   - click the counter to open the notifications panel
   - real‑time toasts appear on new events

---

## 8. API overview (short)

REST endpoints (prefix `/api`), examples:

- `GET /api/clients` – list clients
- `GET /api/clients/search?query=...` – search clients
- `POST /api/clients` – create client
- `PUT /api/clients/{id}` – update client
- `DELETE /api/clients/{id}` – delete client and related data

- `GET /api/contacts?clientId={id}` – contacts of client
- `POST /api/contacts/client/{clientId}` – create contact
- `PUT /api/contacts/{id}` – update contact
- `DELETE /api/contacts/{id}` – delete contact and its tasks

- `GET /api/tasks?clientId={id}` – tasks for client
- `POST /api/tasks/contact/{contactId}` – create task
- `PUT /api/tasks/{id}` – update task
- `DELETE /api/tasks/{id}` – delete task
- `POST /api/tasks/{id}/status` – change task status

- `GET /api/notifications` – list notifications of current user
- `GET /api/notifications/unread-count` – unread counter
- `POST /api/notifications/mark-read` – mark all as read

- `GET /api/subscriptions` – list subscriptions of current user
- `POST /api/subscriptions/clients/{clientId}` – subscribe to client
- `POST /api/subscriptions/tasks/{taskId}` – subscribe to task
- `DELETE /api/subscriptions/{id}` – unsubscribe

This is enough for demonstrating integration with external systems if needed.

---

## 9. Logging & monitoring

- Application logs are written to console and to `logs/app.log`.
- Optional Logstash TCP appender sends structured JSON logs to
  `${LOGSTASH_HOST}:${LOGSTASH_PORT}` (configured in `application-docker.yml`).
- Logstash pipeline can forward logs further to Elasticsearch / Kibana
  according to assignment requirements.

---

## 10. Notes

- The project focuses on clarity and demonstrating the requested features
  rather than pixel‑perfect UI.
- The code is organised to be easy to extend (more entities, more events,
  advanced security, etc.).
