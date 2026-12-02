# GameVault

A local single-user video game library. Java 21 / Spring Boot MVC, pure Java domain models, JPA / SQL Server, React and Vite. One modular-monolith backend and one browser frontend.

Follow the accompanying fresh-build tutorial to provision the dedicated local GameVaultDev database, configure the process environment and start the app. 
Flyway applies V1 and V2 using the same dedicated development login as Hibernate. No SQL password belongs in source control. 
The reference source has a declared npm manifest; the first `npm.cmd install` creates the real lockfile, which must be committed. Subsequent installs use `npm.cmd ci`.

## Run locally

Keep `backend/src/main/resources/application.properties` secret-free. Enter the SQL password once per Backend terminal using masked input (Task 5.05 C). From Backend PowerShell:

```powershell
Set-Location "$HOME\source\GameVault\backend"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new('', (Read-Host 'Database password' -AsSecureString)).Password
mvn spring-boot:run
```

Frontend terminal, from `frontend/`:

```powershell
npm.cmd ci
npm.cmd run dev
```

Open http://127.0.0.1:5173/. API health: http://127.0.0.1:8080/actuator/health.

## Verify

`mvn verify` runs fast Java tests; the real SQL test is opt-in (`RUN_SQL_TESTS=true` with credentials and the initialized development DB). `npm.cmd run lint`, `npm.cmd test`, `npm.cmd run build` check the frontend. With both servers running, `node tests/live-smoke.mjs` from frontend checks the HTTP API, Vite proxy and persisted CRUD.

## Scope

Docker Compose uses an isolated SQL Server Developer container, not the Windows instance. CI checks builds and unit tests and a disposable SQL Server migration/persistence test without developer DB secrets. Local development only: no authentication, production TLS, pagination, or multi-user concurrency controls. Record actual local test results before claiming completion.