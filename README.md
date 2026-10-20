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

From the project folder:

```bash
javac -d bin src/speed/*/*.java
java -cp bin speed.app.Main
```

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

