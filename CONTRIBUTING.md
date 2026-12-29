# Contributing Guidelines

Thanks for contributing to the Vehicle Rental Management System (AOOP Project).

## Branch Workflow

1. Pull the latest `main` branch before starting new work.
2. Create a feature branch for your changes instead of committing directly to `main`:
   ```powershell
   git checkout -b feature/short-description
   ```
3. Keep commits small, focused, and clearly named.
4. Open a pull request into `main` so teammates can review before merging.

## Verification Before Pushing

With Maven installed:

```powershell
mvn test
```

With only JDK 21+ installed:

```powershell
New-Item -ItemType Directory -Force target/classes, target/test-classes | Out-Null
$javaFiles = @(Get-ChildItem src/main/java -Recurse -Filter *.java | ForEach-Object FullName)
javac --release 21 -d target/classes $javaFiles
javac --release 21 -cp target/classes -d target/test-classes src/test/java/com/vehiclerental/DomainContractChecks.java
java -cp "target/classes;target/test-classes" com.vehiclerental.DomainContractChecks
```

## Notes

- Keep generated files (`target/`, `*.class`, IDE settings) out of commits; `.gitignore` is configured to exclude them.
- Do not modify existing domain invariants without updating `DomainContractChecks.java` and `docs/RUN_AND_AOOP_GUIDE.md`.
