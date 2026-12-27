# Deliverable 5 - Sanad Home Care Services

## Folder Structure

- `01_Editable_Diagrams/`: Astah `.asta` models (Final DCD, Package Diagram, First-Cut DCDs, Sequence and Communication Diagrams) and Draw.io CRC cards / First-Cut DCDs for the 4 simple use cases
- `02_Walking_Skeleton_RawExport/`: Raw Java skeleton exported from Astah (`view`, `domain`, `dataaccess`)
- `03_Sanad_Java_App/`: Runnable 3-layer Java Swing + SQLite app implementing `UC-E06` (Assign Caregiver to Visit) and `UC-E08` (Check Out of Visit)
- `04_Database/`: SQLite `schema.sql` and `seed_data.sql` matching `DatabaseConnection.java`

## Requirements

- JDK 17+ (tested on OpenJDK 17.0.21)
- SQLite JDBC + SLF4J JARs in `03_Sanad_Java_App/lib/`:
  - `sqlite-jdbc-3.47.1.0.jar`
  - `slf4j-api-2.0.16.jar`
  - `slf4j-nop-2.0.16.jar`

## Setup and Run

On first launch, `SanadApp` automatically creates `sanad.db` and loads the sample data (the same tables and rows in `04_Database/schema.sql` and `04_Database/seed_data.sql`).

From `D5/03_Sanad_Java_App/`:

```bash
mkdir -p out
javac -cp "lib/*" -d out $(find view domain dataaccess SanadApp.java -name "*.java")
java -cp "out:lib/*" SanadApp
```

On Windows PowerShell/CMD, replace `:` with `;` in `-cp "out;lib/*"`.

## Demo Scenarios

- **UC-E06 (Assign Caregiver to Visit):** Select `VST-2048` (Hajja Fatma, Companionship, 2 hrs). Trying to assign `Heba Mostafa` (`CG-02`, 9.0 / 10.0 hrs) triggers the 10-hour daily limit block; assigning `Nadia Samir` (`CG-01`, 6.0 / 10.0 hrs) saves the assignment and displays generated check-in/check-out codes.
- **UC-E08 (Check Out of Visit):** Select `VST-2041` (`IN_PROGRESS`) for `CG-01`, submit a wrong code to see the invalid-code validation error, then submit `739104` to complete check-out and update verified hours.
- Use **Reset Demo DB** in the top bar at any time to restore the initial seed data.
