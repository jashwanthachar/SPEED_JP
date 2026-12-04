# S.P.E.E.D.

## Smart Personalized Engineering Education & Development System

S.P.E.E.D. is a Java console application for organizing student profiles, subjects, tasks, projects, assessments, goals, and study progress.

## Source layout

- `src/speed/app` — console application entry point
- `src/speed/model` — students and other application data
- `src/speed/service` — student, task, and progress operations
- `src/speed/repository` — in-memory student repository and text-file persistence
- `src/speed/exception` — validation exceptions
- `src/speed/util` — supporting utilities

## Compile and run

Requires Java 25 LTS (JDK). From the project folder:

```bash
javac --release 25 -d bin src/speed/*/*.java
java -cp "bin;lib/mysql-connector-j-26.10.0.jar" speed.app.Main
```

## MySQL student persistence

The JDBC repository uses `jdbc:mysql://localhost:3306/speed_db` and expects the
`students` table to contain `student_id`, `name`, `email`, `branch`, and
`academic_year` columns. Configure credentials in the environment; do not put
them in source code:

```powershell
$env:SPEED_DB_USER = "your_mysql_username"
$env:SPEED_DB_PASSWORD = "your_mysql_password"
```

On macOS/Linux, use `export SPEED_DB_USER=...` and
`export SPEED_DB_PASSWORD=...` in the shell that runs Java.

The connection and insert/read smoke test is opt-in and creates then deletes a
temporary student row:

```bash
java -cp "bin;lib/mysql-connector-j-26.10.0.jar" speed.app.DatabaseConnectionTest
```

On macOS/Linux, replace the classpath semicolon with a colon.

The application saves data in `data/speed-data.txt` when records change and when you exit.

## Progress calculations

- Subject progress: completed topics divided by total topics
- Task completion: completed tasks divided by all tasks
- Project progress: 0% while in progress and 100% when complete
- Overall progress: average of the available subject, task, and project progress values

## Project status

Days 1–12 — Java foundations, OOP, collections, exceptions, file persistence, layered structure, console application, and progress engine.

## Developer

Jashwanth

