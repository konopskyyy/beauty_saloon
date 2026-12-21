# Aplikacja Beauty Saloon

## Stack

- Java 21
- Spring Boot 3.4.x + Gradle 8.12
- PostgreSQL 16 (Docker Compose)
- Thymeleaf jako silnik szablonów
- React 18 (UMD z CDN) montowany w szablonie Thymeleaf na stronie logowania

## Moduły (pakiety)

- `com.beautysaloon.app` — bootstrap aplikacji (`BeautySaloonApplication`)
- `com.beautysaloon.app.common` — kod współdzielony / przekrojowy
- `com.beautysaloon.app.health` — endpoint `/health`
- `com.beautysaloon.app.auth` — ekran logowania (`/`, `/login`)

## Uruchomienie

### Zwykły Docker Compose

Domyślny plik to `docker-compose.yml` (dev stack), więc nie trzeba podawać `-f`:

```bash
docker compose up -d
docker compose logs -f
docker compose down
```

`docker-compose.dev.yml` to symlink do `docker-compose.yml` (kompatybilność). Compose czyta `.env` (opcjonalnie; wartości mają domyślne wartości).

### Makefile

Główne wejście to `Makefile`:

```bash
make up                  # dev: app + PostgreSQL w tle (domyślne)
make up PROFILE=prod     # prod: multi-stage image + PostgreSQL
make down                # zatrzymanie obu stacków
make logs                # logi dev
make ps                  # status obu stacków
```

Jeśli `.env` / `.env.dev` / `.env.prod` nie istnieją, `make up` kopiuje je z `.env.*.example`.
Produkcyjne hasło w `.env.prod` trzeba zmienić przed deployem.

Stacki mają osobne nazwy projektów Compose (`beauty-saloon-dev`, `beauty-saloon-prod`), więc nie nadpisują swoich kontenerów, sieci i volumenów. Port 8080 jest współdzielony — zmień `APP_PORT` w `.env`, jeśli chcesz mieć oba naraz.

### Weryfikacja bez Compose

```bash
make check               # testy (lokalny Java+Gradle albo Docker)
make run                 # bootRun z profilem dev na :8080
make build               # bootJar przez Docker
```

`make check` wybiera lokalnego Gradle gdy jest Java, inaczej używa obrazu `gradle:8.12-jdk21`.

## Profile i baza

- `application.yml` — wspólna konfiguracja, profile wskazywany przez `SPRING_PROFILE` (domyślnie `dev`).
- `application-dev.yml` — `ddl-auto=update`, SQL w logach, Thymeleaf cache wyłączony.
- `application-prod.yml` — `ddl-auto=validate`, Thymeleaf cache włączony.
- Testy używają profilu `test` z wbudowanym H2 (`application-test.yml`).

Połączenie z bazą: `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` (ustawiane przez Compose z plików `.env`).

## Konteneryzacja

- `Dockerfile.dev` — obraz dev, kod montowany z `./app`, start przez `gradle bootRun`.
- `Dockerfile` — prod: etap `builder` robi `gradle bootJar`, etap `runtime` to `eclipse-temurin:21-jre` z JAR-em.
- `docker-compose.yml` — domyślny dev stack: app + `postgres:16-alpine`, volume `pgdata-dev`, cache Gradle.
- `docker-compose.dev.yml` — symlink do `docker-compose.yml`.
- `docker-compose.prod.yml` — zbudowany obraz app + `postgres:16-alpine`, sieć `backend`, volume `pgdata-prod`.

## Health check

- `GET /health` zwraca `{"status":"ok","database":"up"}`, gdy zapytanie `SELECT 1` się uda; inaczej `{"status":"degraded","database":"down"}`.
- Odpowiedź jest zawsze HTTP 200 — informację o stanie trzeba czytać z pól `status` i `database`.
- Strona query (CQS): `DatabaseHealthQuery` → `DatabaseHealthRepository` → `JdbcDatabaseHealthRepository` (`JdbcTemplate`).

## Ekran logowania

- URL: `/` oraz `/login`
- Kontroler: `com.beautysaloon.app.auth.LoginController` (Thymeleaf view `login`)
- Szablon: `app/src/main/resources/templates/login.html`
- React: `app/src/main/resources/static/js/login-form.js` (montowany w `#login-root`)

Formularz jest tylko UI (bez backendowej autoryzacji) — zgodnie z aktualnym zadaniem. Submit pokazuje komunikat informacyjny.
