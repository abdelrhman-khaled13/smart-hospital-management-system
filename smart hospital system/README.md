# Smart Hospital Management System

A Java Swing application for managing hospital patients, doctors, appointments, queues, consultations, prescriptions, pharmacy stock, billing, and reports. The project is organized into UI, application/security, service/domain, and persistence layers.

## Requirements

- JDK 21 or newer
- No third-party runtime dependencies

## Build and run

From this directory (`smart hospital system`), build and run the test suite with Maven:

```sh
mvn test
java -cp target/classes Main
```

The application creates and reads its CSV data under `data/` relative to the working directory. Keep that folder to preserve records; backups are stored under `data/backup/`.

User accounts are stored in `data/users.csv`. The file contains each username, role, active state, granted permissions, and a salted PBKDF2 password hash; plaintext passwords are never written. The first launch creates the administrator account and saves it to this file.

On a fresh run, sign in with:

- Username: `admin`
- Password: `Admin123!`

## Architecture notes

- Each screen follows a view/panel/presenter separation.
- Services enforce business rules and return `Result`; file failures use `StorageException`.
- UI actions and service calls run synchronously on Swing's event-dispatch thread; the application does not create worker threads.
- `UnitOfWork` snapshots and atomic CSV replacement provide rollback and persistence without concurrent execution.
- Project enums are represented as named value classes. Typed collections are retained.
- Design patterns and advanced failure scenarios are documented in [`docs/SCENARIOS_AND_PATTERNS.md`](docs/SCENARIOS_AND_PATTERNS.md).
