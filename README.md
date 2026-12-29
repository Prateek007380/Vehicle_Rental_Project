# Vehicle Rental Management System

A Java 21 console application for the AOOP course. It includes customer, admin and rental manager menus, vehicle browsing, bookings, simulated payments and in-memory notifications.

## Run

Open PowerShell in this folder, where `pom.xml` is located.

With Maven installed

~~~powershell
mvn test
mvn package
java -cp target/classes com.vehiclerental.VehicleRentalApplication
~~~

With only JDK 21 installed

~~~powershell
New-Item -ItemType Directory -Force target/classes | Out-Null
$javaFiles = @(Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName)
javac --release 21 -d target/classes $javaFiles
java -cp target/classes com.vehiclerental.VehicleRentalApplication
~~~

Demo accounts are `customer@rental.local`, `manager@rental.local` and `admin@rental.local`. All use `Password123!`.

## Project structure

```text
Vehicle_Rental_Project/
├── pom.xml                        # Maven configuration (Java 21, JUnit 5)
├── src/
│   ├── main/java/com/vehiclerental/  # CLI entry point, domain model, services, repositories
│   └── test/java/com/vehiclerental/  # Domain contract checks and JUnit test
├── docs/                          # AOOP mapping, CLI file guide, and run guide
├── database/                      # Standalone PostgreSQL schema
├── legacy-web-backend/            # Legacy web backend (separate from CLI)
└── legacy-web-frontend/           # Legacy web frontend (separate from CLI)
```

## Guides

- [Running, testing and AOOP concepts](docs/RUN_AND_AOOP_GUIDE.md)
- [CLI file guide](docs/CLI_FILE_GUIDE.md)
- [AOOP concept mapping](docs/AOOP_CONCEPT_MAPPING.md)
- [Project progress](PROGRESS.md)

The CLI uses an in-memory store and resets on exit. The database schema and legacy web projects are separate from the CLI. The demo login and payments are for classroom use.
