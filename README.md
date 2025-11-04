# countryCurrency

A small Spring Boot service that fetches country data and currency exchange rates, matches countries with currency exchange rates, stores the results in a PostgreSQL database and generates a small summary image.

This project uses the public REST Countries API (https://restcountries.com) and the Open Exchange Rate API (https://open.er-api.com) to fetch data.

## Key features

- Fetch countries (name, capital, region, population, flag, currencies)
- Fetch latest exchange rates (base USD)
- Match countries to a primary currency code and the corresponding exchange rate
- Persist country records in PostgreSQL
- Generate a summary image saved to `cache/image.png`
- Expose REST endpoints to refresh data, query countries, get status and fetch generated image

## Prerequisites

- Java 17 (project property `java.version` = 17)
- Maven 3.6+
- PostgreSQL database

## Configuration

Configuration lives in `src/main/resources/application.properties`. By default the file includes example Postgres settings:

```
spring.datasource.url=jdbc:postgresql://localhost:5432/countries
spring.datasource.username=sherif
spring.datasource.password=password
spring.jpa.hibernate.ddl-auto=create-drop
```

Adjust these values to match your local environment or provide them as environment variables / external config.

If you want to run without Postgres for a quick smoke test, change the datasource to an embedded DB (not included by default) or configure a local Postgres instance as above.

## Setup (Postgres)

Example commands to create the database and user used in the default config (run with a PostgreSQL superuser):

```bash
sudo -u postgres psql
CREATE DATABASE countries;
CREATE USER sherif WITH ENCRYPTED PASSWORD 'password';
GRANT ALL PRIVILEGES ON DATABASE countries TO sherif;
\q
```

## Build

From the project root (where `pom.xml` is located):

```bash
mvn -q clean package
```

## Run

Run with Maven:

```bash
mvn spring-boot:run
```

Or run the packaged JAR:

```bash
java -jar target/countryCurrency-0.0.1-SNAPSHOT.jar
```

## Endpoints

All endpoints are prefixed with `/api/countries` (look at `Controller/Controller.java`).

- POST `/api/countries/refresh` — Fetches countries and exchange rates, matches and saves them, and generates `cache/image.png`. Returns the saved list of countries.
- GET `/api/countries` — List countries. Optional query parameters: `region` and/or `currency` to filter results. Example: `/api/countries?region=Africa&currency=NGN`.
- GET `/api/countries/all` — Shortcut to get all countries (same as GET without filters).
- GET `/api/countries/{countryName}` — Get a single country by name.
- GET `/api/countries/status` — Returns status information: total countries and last updated timestamp.
- GET `/api/countries/image` — Returns the generated image (`cache/image.png`) as PNG. If image is missing, returns 404 with a message.

Example usage:

```bash
# Refresh data (this will call external APIs)
curl -X POST http://localhost:8080/api/countries/refresh

# Get all countries
curl http://localhost:8080/api/countries

# Get image
curl http://localhost:8080/api/countries/image --output image.png
```

## Notes and internals

- `ApiFetchService` (service/ApiFetchService.java) uses Java HttpClient and Jackson to fetch and parse the remote APIs.
- `CountryService` (service/CountryService.java) contains the matching logic and persists `Country` entities via `CountryRepository`.
- `ImageGenerator` writes a simple image under `cache/image.png` when refresh runs.
- DTOs are under `dto/` and the entity is `entity/Country.java`.

## Tests

The project includes Spring Boot test dependencies. To run tests:

```bash
mvn test
```

Note: tests may attempt to access the database depending on how they are written; ensure your database is configured or adjust test configs.

## Troubleshooting

- If the app cannot connect to Postgres, check `spring.datasource.*` settings in `application.properties` and ensure the DB is running and accessible.
- If external APIs are unreachable, ensure your machine has network access and the APIs are not blocked.
- The project uses `spring.jpa.hibernate.ddl-auto=create-drop` by default, which will recreate schema on each start — change to `update` or `none` for persistent data.

## Next steps / Suggestions

- Add Dockerfile and docker-compose for easy startup (Postgres + app).
- Add integration tests with Testcontainers to run DB-backed tests reliably.
- Add simple API documentation (OpenAPI / Swagger).

---

If you'd like, I can also add a basic `docker-compose.yml` to spin up Postgres and the app, or add Swagger/OpenAPI documentation. Which would you prefer next?
