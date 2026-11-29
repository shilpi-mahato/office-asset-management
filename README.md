# Office Asset Request & Allocation System

Backend REST API (no UI) where employees request office assets, managers approve or reject
the requests of their own team, and the admin allocates a specific asset from stock and
records the return.

## 1. Technology

| Part | Choice |
|---|---|
| Language / build | Java 21, Maven |
| Framework | Spring Boot 3.5.7 (Web, Data JPA, Security, Validation) |
| Database | MySQL 8, schema managed by Flyway |
| Security | JWT created with jjwt, custom filter, BCrypt passwords, method-level RBAC |

## 2. How to run

1. Install JDK 21, MySQL 8 and Maven (or use the included `mvnw`).
2. Create an empty database:

       CREATE DATABASE asset_db;

3. Set three environment variables (IntelliJ: Run > Edit Configurations > Environment variables):

       DB_USERNAME=root
       DB_PASSWORD=your_mysql_password
       JWT_SECRET=<Base64 text of at least 32 random bytes>

   Generate a secret with `openssl rand -base64 48`, or in PowerShell:

       $b = New-Object byte[] 48; [Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($b); [Convert]::ToBase64String($b)

4. Start the app:

       mvn spring-boot:run

   The app listens on `http://localhost:8080`. On first start Flyway creates the tables and
   inserts the demo data (`src/main/resources/db/migration`).

To build without running the tests (they need a running MySQL and the variables above):

    mvn clean package -DskipTests

### Setting up the database by hand instead

`db/schema.sql` and then `db/data.sql` contain exactly the same SQL as the Flyway migrations.
Run them in MySQL, then start the app. Flyway notices the existing tables and does not run
the migrations again (`spring.flyway.baseline-on-migrate=true`, `baseline-version=2`).

## 3. Demo logins

| Username | Password | Role | Team |
|---|---|---|---|
| admin | admin123 | ADMIN | |
| ravi | manager123 | MANAGER | shilpi, meera |
| kiran | manager123 | MANAGER | arjun |
| shilpi | employee123 | EMPLOYEE | manager: ravi |
| meera | employee123 | EMPLOYEE | manager: ravi |
| arjun | employee123 | EMPLOYEE | manager: kiran |

Passwords are stored as BCrypt hashes.

## 4. How it works

**Request lifecycle**

    PENDING -> APPROVED or REJECTED -> ALLOCATED -> (RETURN_REQUESTED) -> RETURNED

1. An employee raises a request for a **category** with a reason (status PENDING).
2. The employee's manager approves or rejects it with a comment (APPROVED / REJECTED).
3. The admin allocates a specific AVAILABLE asset of the same category (ALLOCATED).
4. The employee can ask to return it (RETURN_REQUESTED). The admin records the return
   (RETURNED), and the asset becomes AVAILABLE again, or DAMAGED. The admin may also record
   a return directly from ALLOCATED.

**Business rules**

- An employee cannot have two open requests for the same category
  (open = PENDING, APPROVED, ALLOCATED, RETURN_REQUESTED).
- Only an APPROVED request can be allocated, only with an AVAILABLE asset of the requested category.
- Serial numbers are unique (stored trimmed and in capitals).
- An employee must have a manager, and a manager must have the role MANAGER.
- The admin can only mark an asset DAMAGED or AVAILABLE. ALLOCATED is set only by allocating.

## 5. API

Every endpoint except login needs the header `Authorization: Bearer <token>`.

| Method and path | Role | What it does |
|---|---|---|
| POST `/auth/login` | public | Username and password in, JWT out |
| POST `/categories`, PUT `/categories/{id}` | ADMIN | Create or rename a category |
| GET `/categories` | any role | List categories (paged) |
| POST `/assets` | ADMIN | Add an asset (starts AVAILABLE) |
| GET `/assets`, GET `/assets/{id}` | ADMIN | List (filters `status`, `categoryId`) or read one |
| PATCH `/assets/{id}/status` | ADMIN | Mark DAMAGED or AVAILABLE |
| GET `/assets/{id}/history` | ADMIN | Full allocation history of one asset |
| GET `/assets/my` | EMPLOYEE | Assets I hold right now |
| POST `/users`, GET `/users`, GET `/users/{id}`, PUT `/users/{id}` | ADMIN | Manage users |
| POST `/requests` | EMPLOYEE | Raise a request |
| GET `/requests/my`, GET `/requests/{id}` | EMPLOYEE | My requests only |
| POST `/requests/{id}/return` | EMPLOYEE | Ask to return an allocated asset |
| GET `/manager/requests`, GET `/manager/requests/{id}` | MANAGER | My team's requests only |
| POST `/manager/requests/{id}/approve` and `/reject` | MANAGER | Decide with a comment |
| GET `/admin/requests`, GET `/admin/requests/{id}` | ADMIN | All requests (filters `status`, `categoryId`) |
| POST `/admin/requests/{id}/allocate` | ADMIN | Allocate an asset (`{"assetId": n}`) |
| POST `/admin/requests/{id}/return` | ADMIN | Record a return (`{"assetStatus": "AVAILABLE" or "DAMAGED"}`) |
| GET `/reports/assets-by-status` | ADMIN | Assets per status (optional `categoryId`) |

All list endpoints support `page`, `size` (maximum 50) and `sort`, for example
`?page=0&size=5&sort=requestedAt,desc`.

## 6. Security

- Login returns a JWT (username, role, expiry 1 hour) signed with HMAC.
- A custom filter validates the token on every request. There is no server session.
- The user is loaded from the database on every request, so a deleted user stops working at once.
- Roles are enforced with `@PreAuthorize`. Data is also filtered by owner: an employee sees only
  their own requests, a manager only their team's. A record that is not yours returns 404.
- Missing, invalid or expired token: 401. Wrong role: 403. Both as JSON.
- Wrong username and wrong password give the same message.

## 7. Errors

Every error uses one JSON shape:

    {
      "timestamp": "2026-11-30T10:15:30",
      "status": 409,
      "error": "Conflict",
      "message": "You already have an open request for this category",
      "path": "/requests",
      "fieldErrors": []
    }

`fieldErrors` lists `{field, message}` for validation errors (400). Codes used:
400 bad input, 401, 403, 404, 409 rule violation, 500 generic message with no stack trace.

## 8. Transactions and the rollback demo

Services use `@Transactional` (reads are `readOnly`). Allocation is one transaction:
the request becomes ALLOCATED, the asset becomes ALLOCATED, and an allocation-history row is
inserted. The request and asset rows are locked, so two admins cannot allocate the same asset.

To prove the rollback, `app.demo.rollback-enabled=true` (default in `application.properties`)
lets an admin break the allocation after the two updates have been sent to MySQL:

    POST /admin/requests/{id}/allocate?simulateFailure=true
    {"assetId": <available asset of the same category>}

The call returns 500, and afterwards the request is still APPROVED, the asset is still AVAILABLE
and there is no new history row. The Postman folder `06 Request lifecycle` runs this check.
Set the property to `false` outside a demo.

## 9. Postman

Import `postman/asset-management.postman_collection.json` and start the app. Run the folders
in order. Folder 01 logs in every demo user and stores the tokens as collection variables.
Folders 06 and 07 must run in order. The collection checks success and failure cases
(400, 401, 403, 404, 409) and that every error has the standard JSON shape with no stack trace.

## 10. Project structure

    controller/   REST endpoints and role checks
    service/      business rules and transactions
    repository/   Spring Data repositories (derived queries and JPQL)
    entity/       JPA entities
    dto/          request and response classes (entities are never returned)
    security/     JWT service, filter, security configuration
    exception/    global exception handler and error format
    enums/        Role, AssetStatus, RequestStatus, Decision
    resources/db/migration/   Flyway SQL (tables and demo data)

## 11. Known limits

- No rate limiting or account lockout on login.
- Plain HTTP only. Real deployments need HTTPS.
- Managers cannot raise their own requests.