# Arba (backend)

**Status:** working codebase; preparing for REST API + Web UI.

## What is inside
- Data collectors & processing services for market analytics.
- Database access via HikariCP (MySQL/SQLite supported).
- HTTP via OkHttp; Binance Connector for market data.
- Logging with SLF4J + Logback.

## Quick start
1. Install **JDK 17+** and **Maven 3.9+**.
2. Configure database and credentials using environment variables or `application.properties` (do not commit secrets).
3. Build:
   ```bash
   mvn -q -DskipTests package
   ```
4. Run your main class, for example:
   ```bash
   java -jar target/arba-backend-0.1.0-SNAPSHOT.jar
   ```

## Project layout (recommended)
```
arba-backend/
  src/
    main/
      java/            # sources
      resources/       # configs/templates (no secrets)
    test/
      java/            # (optional) unit tests later
  pom.xml
```

## Notes
- The legacy `lib/` jars are replaced with Maven dependencies (see `pom.xml`).  
  If any jar is missing on Maven Central, we will pin a vendor repo or provide instructions.
- Keep logs out of VCS. Secrets go to `.env` (not committed).

## Roadmap
- Extract services into Spring Boot (REST API).
- Separate `web/` (React/Vite) consuming REST only.
- Add integration tests and CI.
