<p align="center">
  <img src="docs/banner.png" alt="Hospital Management System: role-based desktop app for doctors, patients, receptionists and admins" width="100%">
</p>

<h1 align="center">Hospital Management System</h1>

<p align="center">
  A role-based desktop app for running a clinic: staff records, patient registration and<br>
  double-booking-safe appointment scheduling, built with <b>Java 17</b>, <b>Swing + FlatLaf</b> and <b>MySQL</b>.
</p>

<p align="center">
  <a href="https://github.com/ZeekJager/Hospital-Management-System/actions/workflows/ci.yml"><img src="https://github.com/ZeekJager/Hospital-Management-System/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <img src="https://img.shields.io/badge/Java-17-ED8B00?logo=openjdk&logoColor=white" alt="Java 17">
  <img src="https://img.shields.io/badge/UI-Swing%20%2B%20FlatLaf-0D9488" alt="Swing + FlatLaf">
  <img src="https://img.shields.io/badge/MySQL-8.4-4479A1?logo=mysql&logoColor=white" alt="MySQL 8.4">
  <img src="https://img.shields.io/badge/build-Maven-C71A36?logo=apachemaven&logoColor=white" alt="Maven">
</p>

---

## Highlights

- **Four workspaces, one app.** Admins, doctors, receptionists and patients each sign in to their own sidebar, dashboard and permissions.
- **Live dashboard.** KPI tiles, this week's appointments, a status donut, upcoming visits and doctors by specialty, all scoped to the signed-in user.
- **Booking without double-booking.** Pick a patient, specialty, doctor, day and a free half-hour slot. Taken and past slots are greyed out, and the slot is checked again inside a locked database transaction when you confirm.
- **Searchable, sortable tables** for doctors, patients, receptionists and appointments, with status filters, coloured badges and add / edit / delete dialogs generated from one field definition per entity.
- **Light and dark mode** with an animated switch that is remembered between runs.
- **Secure by default.** Every query is parameterised, passwords are stored as BCrypt hashes, and database credentials come from environment variables.

## Screenshots

| Sign in | Admin dashboard |
| --- | --- |
| ![Sign-in screen with role picker](docs/screenshots/login.png) | ![Admin dashboard with KPIs and charts](docs/screenshots/dashboard.png) |

| Appointments | Booking |
| --- | --- |
| ![Appointments table with status filters](docs/screenshots/appointments.png) | ![Four-step booking with a live summary](docs/screenshots/book.png) |

| Doctors | Add doctor |
| --- | --- |
| ![Doctors table with specialty badges](docs/screenshots/doctors.png) | ![Generated form dialog with validation](docs/screenshots/doctor-form.png) |

| Dark mode | Doctor's dashboard |
| --- | --- |
| ![Dashboard in dark mode](docs/screenshots/dashboard-dark.png) | ![A doctor's own dashboard](docs/screenshots/doctor-dashboard.png) |

<details>
<summary>More screens</summary>

| Patients | Receptionists |
| --- | --- |
| ![Patients table](docs/screenshots/patients.png) | ![Receptionists table](docs/screenshots/receptionists.png) |

| My profile | Patient booking for themselves |
| --- | --- |
| ![Profile page](docs/screenshots/profile.png) | ![Patient booking view](docs/screenshots/patient-booking.png) |

| Appointments (dark) |
| --- |
| ![Appointments in dark mode](docs/screenshots/appointments-dark.png) |

</details>

## What each role can do

| | Admin | Receptionist | Doctor | Patient |
| --- | :---: | :---: | :---: | :---: |
| Dashboard scoped to their work | ✅ | ✅ | ✅ | ✅ |
| Add, edit, delete doctors and receptionists | ✅ | | | |
| Register and edit patients | ✅ | ✅ | | |
| View doctors | ✅ | ✅ | ✅ | ✅ |
| View patients | ✅ | ✅ | ✅ | |
| Book appointments | ✅ | ✅ | | for themselves |
| See appointments | all | all | their own | their own |
| Mark appointments completed | ✅ | ✅ | their own | |
| Cancel appointments | ✅ | ✅ | their own | their own |
| Edit own profile and change password | ✅ | ✅ | ✅ | ✅ |

Appointment permissions are enforced in the data layer too (for example `UPDATE … WHERE doctor_id = ?`), not only by hiding buttons.

## Quick start

You need **JDK 17+** and **Docker**. Maven is not required; the wrapper downloads it.

```bash
# 1. Start MySQL with the schema and demo data
docker compose up -d

# 2. Build the app (runs the unit tests too)
./mvnw package            # Windows: mvnw.cmd package

# 3. Run it
java -jar target/hms.jar
```

On the sign-in screen pick a role and click **Use demo**, or type one of these. Every demo account uses the password **`demo1234`**.

| Role | Username |
| --- | --- |
| Admin | `admin` |
| Doctor | `dr.abebe` |
| Receptionist | `reception` |
| Patient | `kalkidan` |

Demo appointments are dated relative to the day the database is created, so the dashboard always shows a live week. To start over, run `docker compose down -v` and then `docker compose up -d`.

### Configuration

| Variable | Default | Used for |
| --- | --- | --- |
| `HMS_DB_URL` | `jdbc:mysql://localhost:3306/hospital?allowPublicKeyRetrieval=true&useSSL=false` | JDBC URL |
| `HMS_DB_USER` | `hms` | Database user (also used by `docker compose`) |
| `HMS_DB_PASSWORD` | `hms` | Database password (also used by `docker compose`) |
| `HMS_DB_PORT` | `3306` | Host port for the MySQL container |

They can also be passed as JVM properties, for example `java -DHMS_DB_URL=... -jar target/hms.jar`. Without Docker, run `db/01-schema.sql` and `db/02-seed.sql` against your own MySQL 8 server.

## How it's built

```mermaid
flowchart LR
    subgraph UI["Swing UI (FlatLaf, MigLayout)"]
        Login[LoginFrame] --> Main[MainFrame + Sidebar]
        Main --> Pages["Dashboard · EntityPage · Appointments · Booking · Profile"]
    end
    subgraph Data["Data layer (plain JDBC)"]
        Repo["EntityRepository<br/>AppointmentRepository<br/>DashboardRepository<br/>AccountService"]
        Meta["EntityType + Field<br/>(one definition per entity)"]
    end
    Pages -- "SwingWorker (off the UI thread)" --> Repo
    Meta --> Repo
    Meta --> Pages
    Repo -- "PreparedStatement" --> DB[("MySQL 8")]
```

- **Metadata-driven CRUD.** `EntityType` lists each entity's fields (kind, label, validation, whether it appears in the table). The repository builds SQL from those constant column names and binds every value as a parameter. The table columns and the add / edit dialog are generated from the same list, so adding a field is a one-line change.
- **Consistent bookings.** `AppointmentRepository.book` locks the doctor row (`SELECT … FOR UPDATE`), re-checks the slot and inserts in one transaction.
- **Responsive UI.** Database calls run in `SwingWorker`s, and failures surface as toasts with readable messages (for example, "Can't reach the database at localhost:3306/hospital").
- **Theme-aware painting.** Cards, charts, badges and icons read their colours from `Theme` at paint time, which is what lets light and dark mode switch live.

```
src/main/java/io/github/zeekjager/hms
├── App.java                  entry point
├── data/                     JDBC repositories, entity metadata, BCrypt, validators
└── ui/
    ├── LoginFrame, MainFrame, Sidebar, Theme, Icons
    ├── components/           Card, StatCard, Charts, Pill, Toast, Segmented, Tables …
    └── pages/                Dashboard, EntityPage + form dialog, Appointments, Booking, Profile
db/                           schema and seed data (auto-loaded by docker compose)
tools/                        screenshot and banner generators used for this README
```

## Tests

```bash
./mvnw test
```

Unit tests cover password hashing, input validation, and a guard that every SQL identifier in the entity metadata is a safe constant. CI also loads the schema and seed data into a real MySQL 8.4 service to make sure they stay valid.

The screenshots in this README are generated from the running app against the demo database:

```bash
java -cp target/hms.jar tools/Screenshots.java docs/screenshots
java -cp target/hms.jar tools/Banner.java docs/screenshots/dashboard.png docs/banner.png
```

## Project history

This started as a course project at HiLCoE: a set of separate Swing windows over a MySQL database. Version 2 is a full rewrite of that project:

| Before | After |
| --- | --- |
| A new `JFrame` per screen, absolute positioning, stock background photos | One window with a sidebar, MigLayout, a FlatLaf theme and light/dark mode |
| SQL built by string concatenation (open to SQL injection) | `PreparedStatement` everywhere |
| Plain-text passwords, root credentials hard-coded in the source | BCrypt hashes, credentials from environment variables |
| No schema in the repository, so the app couldn't run from a clone | `docker compose up` with schema and realistic demo data |
| Bugs such as an `UPDATE patients` with no `WHERE`, and queries against tables and columns that don't exist | Normalised schema with foreign keys and indexes, plus end-to-end checks |
| No build tool or tests | Maven wrapper, unit tests, GitHub Actions CI, a runnable fat jar |

## Credits

- [FlatLaf](https://www.formdev.com/flatlaf/) look and feel and the [Inter](https://rsms.me/inter/) font (Apache 2.0 / SIL OFL)
- [MigLayout](https://www.miglayout.com/) (BSD)
- Icons adapted from [Lucide](https://lucide.dev/) (ISC)
- [jBCrypt](https://www.mindrot.org/projects/jBCrypt/) (ISC-style)

All names and records in the demo data are fictional.
