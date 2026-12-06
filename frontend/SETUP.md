# KaamConnect Frontend

For shared Java/Maven requirements, XAMPP configuration, independent build
commands, and troubleshooting, see the repository-root `DEVELOPMENT.md`.

## 1. Project Overview

KaamConnect is a local services and skilled-worker connection
platform.

It connects customers who need services with skilled
professionals who want to find work opportunities.

The frontend is developed using Spring Boot, Thymeleaf,
HTML, CSS and JavaScript.

Development is organized into phases and batches.

## 2. Technology Stack

- Java 21
- Spring Boot
- Spring MVC
- Thymeleaf
- Spring Security
- Spring RestClient
- Jackson
- Bootstrap 5
- Bootstrap Icons
- HTML5
- CSS3
- JavaScript
- Maven

## 3. Application Configuration

Frontend:
http://localhost:8095/

Backend REST API:
http://localhost:8090/

Frontend communicates with the backend through
server-side HTTP requests.

## 4. Design Identity

Direction:

Crafted Local + Trusted Neighbourhood + Urban Grid

Colors:

- Background: #F7F6F0
- Primary text: #242923
- Forest green: #244F3D
- Deep green: #193B2D
- Terracotta: #D96B43

Typography:

- Manrope — English
- Noto Sans Telugu — Telugu
- Noto Sans Devanagari — Hindi

Supported languages:

- English
- Telugu
- Hindi

The selected language preference is stored in browser
localStorage using the key:

kaamconnect-language

## 5. Phase 1 — Public Website Foundation

### Batch 1 — Landing Page

Status: Implemented; final verification tracked separately.

Components:

- HomeController
- Shared HTML head fragment
- Shared navigation fragment
- Shared footer fragment
- Shared scripts fragment
- Landing page
- Responsive CSS design system
- Service category preview
- Customer and worker journeys
- Trust and transparency section
- Mobile responsive styles
- Basic animations

Main files:

- controller/HomeController.java
- templates/index.html
- templates/fragments/head.html
- templates/fragments/navbar.html
- templates/fragments/footer.html
- templates/fragments/scripts.html
- static/css/style.css
- static/js/app.js

### Batch 1.5 — Multilingual Foundation

Status: Implemented; manual verification tracked separately.

Supported languages:

- English
- Telugu
- Hindi

Components:

- Language selector
- Translation dictionary
- Browser language preference
- Telugu and Hindi typography
- Responsive language selector

Files:

- static/css/i18n.css
- static/js/i18n.js

### Batch 2 — Authentication Experience

Status: Implemented.

Features:

- Customer login
- Worker login
- Separate administrator login route
- Customer registration
- Worker registration
- Role selection
- Password visibility
- Confirm-password validation
- Email and phone validation
- Backend registration integration
- Backend login integration
- Backend error handling
- JWT session storage
- Session ID rotation after login
- Logout
- Temporary role-specific welcome page
- English, Telugu and Hindi authentication screens

Files:

- config/RestClientConfig.java
- config/SecurityConfig.java
- controller/AuthPageController.java
- controller/AuthFlowController.java
- service/AuthApiService.java
- service/AuthApiException.java
- templates/login.html
- templates/register.html
- templates/welcome.html
- static/css/auth.css
- static/js/auth.js
- static/js/auth-i18n.js

Backend endpoints:

Registration:

POST /api/auth/register

Login:

POST /api/auth/login

Registration request fields:

- fullName
- email
- phone
- password
- role

Login request fields:

- email
- password

Public registration roles:

- CUSTOMER
- WORKER

ADMIN registration is not permitted.

JWT is stored in the frontend server-side session.
It is not stored in browser localStorage.

Session timeout:

30 minutes of inactivity.

## 6. Backend Integration

The backend base URL is configured through:

backend.api.base-url

The frontend uses Spring RestClient to communicate
with the REST API.

Browser forms submit to the frontend application.
The frontend server forwards authentication requests
to the backend.

This avoids requiring browser-to-backend CORS
configuration for authentication.

## 7. Admin Workspace

The Admin dashboard loads its statistics from
`GET /api/admin/dashboard`. User management, identity and skill
verification, service categories and specialisations, inspection fees,
complaints, and the Admin profile use the existing `/api/admin/**` routes.
The frontend forwards the Admin JWT from the server-side session and keeps
browser mutations behind Spring Security CSRF-protected Thymeleaf forms.

Verification files are previewed or downloaded through the frontend Admin
workspace; document storage paths and direct backend document URLs are not
rendered in the page. Qualification data can be viewed in worker details,
but the backend does not expose a separate qualification review action.

## 8. Running the Application

Run the following commands from the corresponding module directories. Start
the backend first in a separate terminal.

Backend:

From the repository root:

```powershell
.\mvnw.cmd -Dspring-boot.run.profiles=local spring-boot:run
```

Start the frontend in a separate terminal from the `frontend` directory.

Frontend:

```powershell
.\mvnw.cmd spring-boot:run
```

Open:

http://localhost:8095/

## 9. Authentication Testing Checklist

- [ ] Customer registration
- [ ] Worker registration
- [ ] Duplicate email rejection
- [ ] Duplicate phone rejection
- [ ] Password confirmation validation
- [ ] Invalid email validation
- [ ] Customer login
- [ ] Worker login
- [ ] Administrator login
- [ ] Role mismatch handling
- [ ] Invalid password handling
- [ ] Inactive account handling
- [ ] Logout
- [ ] Session ID rotation
- [ ] JWT not exposed in browser storage
- [ ] English language
- [ ] Telugu language
- [ ] Hindi language
- [ ] Desktop layout
- [ ] Mobile layout

## 10. Publication and repository workflow

Keep local credentials, uploaded files, database dumps containing records, and
`application-local.properties` out of version control. The public setup files
and example configuration should contain placeholders and safe defaults only.

## 11. External Resources

The frontend currently uses:

- Google Fonts
- Bootstrap CDN
- Bootstrap Icons CDN
- Unsplash image URLs

An internet connection is required for these
external resources.