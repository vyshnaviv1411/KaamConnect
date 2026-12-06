# KaamConnect

**Connecting local skills with everyday needs.**

KaamConnect is a full-stack local service marketplace that connects customers who need household or repair services with skilled professionals. It brings service discovery, booking, inspections, quotations, job completion and feedback into a single role-based platform.

![Java 21](https://img.shields.io/badge/Java-21-ED8B00) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F) ![MariaDB](https://img.shields.io/badge/MariaDB-003545) ![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F) ![Bootstrap](https://img.shields.io/badge/Bootstrap-5-7952B3)

## Contents

- [Motivation](#motivation)
- [Features](#features)
- [Architecture](#architecture)
- [Service workflows](#service-workflows)
- [Technical highlights](#technical-highlights)
- [Technology stack](#technology-stack)
- [Repository structure](#repository-structure)
- [Getting started](#getting-started)
- [Verification](#verification)
- [Contributions and learning](#contributions-and-learning)
- [Limitations and future work](#limitations-and-future-work)

## Motivation

Finding a suitable local professional can involve fragmented communication, uncertain availability, unclear service charges and difficulty tracking work. Professionals also need a way to discover relevant requests and manage their schedules.

KaamConnect provides a structured workflow for both sides, with an administrator workspace for catalogue management, verification and operational oversight. It separates preliminary inspection charges from the quotation for the actual service, and records the progress of a job from booking to completion.

## Features

| Customer | Worker / professional | Administrator |
| --- | --- | --- |
| Discover service categories and specialisations | Manage professional profile and offered services | Manage service categories and specialisations |
| Discover professionals and available slots | Configure availability, service areas and travel origin | Manage inspection and travel fee configurations |
| Request a direct booking | Accept or decline booking requests | Review professional verification submissions |
| Post custom job opportunities and review worker responses | Discover opportunities and express interest | Review travel-origin change requests |
| Manage bookings, inspections and quotations | Conduct inspections and prepare quotations | Oversee customers, workers and complaints |
| Confirm inspection-related payments and job completion | Manage assigned jobs and completion workflow | View operational dashboard statistics |
| View reviews, submit feedback and complaints | View reviews and notifications | Manage account and notifications |

Shared capabilities include authentication, role-specific dashboards, notifications, a help/support workspace and account management.

## Architecture

KaamConnect uses two separate Spring Boot applications. The frontend renders Thymeleaf views and communicates with the backend using HTTP REST calls. The backend handles authentication, authorization, business rules and persistence.

```mermaid
flowchart TD
    C[Customer] --> F
    W[Worker] --> F
    A[Administrator] --> F
    F[Spring Boot frontend<br/>Thymeleaf, Bootstrap, JavaScript<br/>Port 8095]
    F -->|REST API / JWT| B[Spring Boot backend<br/>Port 8090]
    B --> S[Spring Security]
    B --> L[Service layer and business rules]
    L --> R[Spring Data JPA repositories]
    R --> D[(MariaDB / MySQL protocol<br/>Port 3306)]
    L --> U[Private file storage]
    L --> O[OSRM routing service]
```

### Application layers

| Layer | Responsibility |
| --- | --- |
| Frontend controllers and templates | Page navigation, form handling, dashboard rendering and API integration |
| REST controllers and DTOs | API contracts, request handling and response models |
| Service layer | Booking rules, scheduling, inspections, quotations, jobs and other domain workflows |
| Repository layer | Database queries and persistence |
| Security layer | Authentication and role-based access |
| Database | Relational storage for accounts, catalogue and workflow records |

## Service workflows

The diagrams below are conceptual lifecycle summaries, rather than an exhaustive list of persisted status values or API endpoints.

### Direct booking

```mermaid
flowchart TD
    A[Customer discovers a service or professional] --> B[Select available slot and request booking]
    B --> C{Worker accepts?}
    C -->|No| D[Request declined]
    C -->|Yes| E[Accepted booking]
    E --> F[Inspection and applicable offline inspection fee]
    F --> G[Worker prepares quotation]
    G --> H{Customer accepts quotation?}
    H -->|No| I[Rejected quotation retained in history]
    H -->|Yes| J[Assigned repair job]
    J --> K[Service execution and completion verification]
    K --> L[Review and feedback]
```

### Custom job opportunity

```mermaid
flowchart TD
    A[Customer posts custom job] --> B[Eligible workers express interest]
    B --> C[Customer reviews worker responses]
    C --> D[Select worker and confirm fees and available slot]
    D --> E[Create accepted booking]
    E --> F[Inspection]
    F --> G[Quotation and customer decision]
    G -->|Accepted| H[Repair job and OTP-based completion]
    H --> I[Review and feedback]
    G -->|Rejected| J[Quotation closed]
```

The custom-job workflow reuses the booking and service lifecycle instead of stopping at worker selection.

## Technical highlights

- **Role-based access:** Separate Customer, Worker and Admin workspaces supported by Spring Security and JWT authentication.
- **Location-aware discovery:** Worker service areas, travel origin, routing information and distance-related eligibility support service discovery and booking.
- **Fee and quotation separation:** Inspection and travel charges are distinguished from the quotation for the repair or service. Offline payment handling is supported; this is not a claim of integrated online payment processing.
- **Scheduling and concurrency:** Booking logic includes availability and overlap checks, with database locking in relevant concurrent assignment operations.
- **Shared lifecycle:** Direct bookings and assigned custom opportunities use the existing inspection, quotation and job workflows.
- **Contact privacy:** Per-booking optional contact-sharing consent and authorization checks protect contact information. Detailed location information is restricted according to assignment and booking state.
- **Completion and accountability:** OTP-based completion, reviews, complaints and notifications support the service lifecycle.
- **Private file handling:** Profile and document upload workflows use configured storage directories. Real uploaded files and local credentials are excluded from the public repository.

## Technology stack

| Area | Technologies |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring MVC, Spring Security, Spring Data JPA, Hibernate |
| Authentication | JWT |
| Frontend | Spring Boot, Thymeleaf, HTML, CSS, JavaScript, Bootstrap 5 |
| Integration | REST APIs, RestTemplate (backend routing), RestClient (frontend API proxy) |
| Database | MariaDB (local XAMPP installation), MySQL Connector/J |
| Location and routing | OpenStreetMap, Nominatim, OSRM |
| Build and development | Maven, Maven Wrapper, Spring Tool Suite (STS), Git and GitHub |

## Repository structure

```text
KaamConnect/
├── src/
│   ├── main/
│   │   ├── java/com/example/demo/  # Backend application
│   │   └── resources/
│   │       ├── application.example.properties
│   │       └── db/manual/          # Historical manual migrations
│   └── test/                      # Backend tests
├── frontend/
│   ├── src/
│   │   ├── main/                  # Frontend controllers, API services and UI
│   │   └── test/                  # Frontend tests
│   ├── pom.xml
│   └── mvnw.cmd
├── database/
│   ├── schema.sql                 # Final database schema
│   └── seed.sql                   # Initial catalogue and fee configuration
├── pom.xml
├── mvnw.cmd
├── .gitignore
└── README.md
```

### Database design

The installation schema contains 41 tables. The main domain relationships include users and professional profiles; service categories and specialisations; opportunities and worker interests; bookings and inspections; quotations and repair jobs; reviews, complaints and notifications.

The following simplified diagram describes the domain relationships and does not replace the actual SQL schema.

```mermaid
flowchart LR
    CAT[Service category] --> SPEC[Specialisation]
    C[Customer] --> O[Opportunity]
    W[Worker] --> I[Worker interest]
    O --> I
    C --> B[Booking]
    W --> B
    SPEC --> B
    O -. optional origin .-> B
    B --> INS[Inspection]
    INS --> Q[Quotation]
    Q --> J[Repair job]
    J --> R[Review]
```

`database/schema.sql` is the complete installation baseline; do not rerun older manual migrations against a fresh database created from this file unless a later migration explicitly requires it. `database/seed.sql` contains only catalogue and fee-configuration tables, not existing user or booking records.

## Getting started

### 1. Prerequisites

- JDK 21 (verify using `java -version`)
- Git
- XAMPP with MariaDB, or a compatible database installation
- STS (optional when running with Maven)
- A locally configured OSRM-compatible routing endpoint for routing-dependent functionality

### 2. Clone the project

```bash
git clone https://github.com/vyshnaviv1411/KaamConnect.git
cd KaamConnect
```

### 3. Create a fresh database

Start **MySQL** in XAMPP Control Panel. Apache is only needed if using phpMyAdmin; the Spring Boot applications do not depend on Apache.

Create a new empty database named `kaamconnect`. For example, in the XAMPP Shell or a database SQL console:

```sql
CREATE DATABASE kaamconnect CHARACTER SET utf8mb4;
```

Use a fresh database, not an existing working installation. If the name already exists, choose another empty database and update the datasource URL accordingly. Use a character set and collation compatible with the table definitions in `schema.sql`.

In phpMyAdmin, select the new database and import these files in order:

1. `database/schema.sql`
2. `database/seed.sql`

The SQL files are intended for first-time installation, not repeated imports over live data. A dedicated database user with appropriate privileges is recommended instead of a passwordless root account outside isolated local development.

### 4. Configure the backend

Copy `src/main/resources/application.example.properties` to `src/main/resources/application-local.properties`. In PowerShell, from the repository root:

```powershell
Copy-Item src/main/resources/application.example.properties src/main/resources/application-local.properties
```

Set the database URL, username and password for your local database. Supply the JWT signing secret through `JWT_SECRET` and configure the routing endpoint through `OSRM_BASE_URL` as referenced in the example file. `JWT_SECRET` must be a Base64-encoded key that decodes to at least 32 bytes. Generate a local-only value with `openssl rand -base64 48`; do not use a sample or committed secret.

| Configuration | Purpose |
| --- | --- |
| `DB_URL` | JDBC connection URL; example uses localhost:3306/kaamconnect |
| `DB_USERNAME`, `DB_PASSWORD` | Local database credentials |
| `JWT_SECRET` | Private JWT signing secret |
| `OSRM_BASE_URL` | Routing service endpoint |
| `app.upload.*` | Local storage directories and limits |
| `app.admin-bootstrap.*` | Optional initial administrator setup |

The example configuration uses `spring.jpa.hibernate.ddl-auto=validate` and `spring.sql.init.mode=never`, so the database scripts must be imported before starting the backend.

The seed file intentionally creates no administrator or other user account. To provision an initial administrator, review the `app.admin-bootstrap.*` configuration and `AdminBootstrapRunner`, enable the bootstrap for initial setup only, and supply your own administrator details and strong password using local configuration or environment variables. Disable bootstrap after successful provisioning. Do not publish those values.

### 5. Run the backend

**Using STS:** Import the root `pom.xml` as an existing Maven project. In the Spring Boot run configuration, set the active profile to `local` and provide the required local environment variables. Run as a Spring Boot App.

**Using PowerShell:** From the repository root, with the required environment variables configured for the current process:

```powershell
.\mvnw.cmd -Dspring-boot.run.profiles=local spring-boot:run
```

The backend is configured for `http://localhost:8090`.

### 6. Run the frontend

Import the `frontend/pom.xml` as a separate Maven project in STS, or open a second PowerShell window:

```powershell
cd frontend
.\mvnw.cmd spring-boot:run
```

The frontend configuration is in `frontend/src/main/resources/application.properties`. Its backend API base URL should point to `http://localhost:8090` for local use.

Open [http://localhost:8095](http://localhost:8095) after both applications have started.

### 7. Explore the application

Register test customer and worker accounts through the available registration screens, then use the administrator workspace for applicable verification and catalogue settings. Use synthetic data and non-sensitive sample files for demonstrations. The complete service workflow also requires configured worker services, availability and applicable verification.

## Verification

A separate clean MariaDB database was created and populated using the schema and seed scripts. The following results were observed:

| Check | Result |
| --- | ---: |
| Tables created | 41 |
| Service categories | 10 |
| Service specialisations | 43 |
| Global inspection fee configuration | 1 |
| Category-specific inspection fee configuration | 1 |
| Existing user accounts imported | 0 |
| Existing bookings imported | 0 |

The backend and frontend have also been started successfully against the restored working database. These checks verify database installation and local application startup; they do not constitute a full automated regression test or an end-to-end test of a fresh installation.

Backend and frontend test sources are included in their respective `src/test` directories. Automated test execution should use the intended isolated test configuration, not the working service database.

## Contributions and learning

KaamConnect is a collaborative software project. Individual author attribution should be taken from the repository's GitHub contributor history and commit authorship; this README does not claim an unverified breakdown of each person's work.

The project demonstrates layered Java application design, REST API integration, relational data modelling, workflow state management, authentication, concurrency, debugging and database recovery.

## Limitations and future work

- The documented deployment is a local development setup, not a production deployment guide.
- Online payment gateway integration could be added to complement the current offline workflows.
- Routing-dependent features require a reachable routing service.
- Further work could include comprehensive automated end-to-end coverage, production deployment hardening, accessibility testing and improved observability.
