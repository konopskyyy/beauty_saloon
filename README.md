# Beauty Saloon

Spring Boot (Java 21) + Gradle + Thymeleaf z formularzem logowania opartym o React (CDN),
uwierzytelnianiem sesyjnym (Spring Security) oraz panelem administratora w React-admin.
Docker Compose dla dev i prod, z bazą PostgreSQL.

## Szybki start

Wymagania: Docker + Docker Compose (zalecane) albo lokalnie Java 21+ i Gradle.

### Sama Compose (bez Make)

W repo jest domyślny `docker-compose.yml` (dev stack: app + PostgreSQL), więc działa zwykłe:

```bash
docker compose up -d
docker compose logs -f
docker compose down
```

`docker-compose.dev.yml` jest dowiązaniem (symlinkiem) do `docker-compose.yml` — zostawione dla kompatybilności z poprzednimi komendami. Compose czyta `.env` (jeśli jest), a wartości mają domyślne wartości więc zadziała też bez pliku `.env`.

### Przez Makefile (zalecane)

```bash
# domyślnie dev (app + PostgreSQL) w tle — używa .env.dev
make up

# prod (multi-stage image + PostgreSQL)
make up PROFILE=prod

# status i logi
make ps
make logs          # dev
make logs-prod

# zatrzymanie obu stacków
make down
# alias: make stop
```

Po uruchomieniu:
- `http://localhost:8080/` — ekran logowania (przekierowanie do `/login`, sesja Spring Security)
- `http://localhost:8080/panel` — panel po zalogowaniu
- `http://localhost:8080/admin` — panel administratora (React-admin, wymaga roli `ADMIN`)
- `http://localhost:8080/health` — health check

### Konta testowe (tylko profile `dev` i `test`)

Fixture'y są ładowane automatycznie pri uruchomieniu aplikacji w profilu `dev`/`test` (idempotentnie):

| E-mail | Hasło | Rola |
| --- | --- | --- |
| `admin@beautysaloon.pl` | `Admin123!` | `ADMIN` |
| `manager@beautysaloon.pl` | `Admin123!` | `ADMIN` |
| `anna@beautysaloon.pl` | `User123!` | `USER` |
| `katarzyna@beautysaloon.pl` | `User123!` | `USER` |
| `maria@beautysaloon.pl` | `User123!` | `USER` |
| `piotr@beautysaloon.pl` | `User123!` | `USER` |

Na produkcji fixture'y się nie ładują; pierwszego administratora można utworzyć przez CLI:
`java -jar app.jar --create-user=email=...;firstName=...;lastName=...;password=...;role=ADMIN`
(dostępne też `--list-users`, `--seed-users`, `--help`).

### Panel administratora (React-admin)

Źródła w `admin/` (Vite + TypeScript + react-admin + ra-data-simple-rest), zbudowane zasoby w
`app/src/main/resources/static/admin-static/` są serwowane bezpośrednio przez Spring Boot pod `/admin`.
Rozwój UI: `cd admin && npm install && npm run dev` (Vite na :5173, proxy `/api` na :8080),
po zmianach `npm run build` aktualizuje statyki w `app/`.

Panel korzysta z tej samej sesji co logowanie (`JSESSIONID`) i ochrony CSRF (`XSRF-TOKEN` / `X-XSRF-TOKEN`).
REST API admina (format zgodny z `ra-data-simple-rest`, tylko rola `ADMIN`):
- `GET/POST/PUT/DELETE /api/admin/users` — zarządzanie użytkownikami
- `GET/POST/PUT/DELETE /api/admin/ai-accounts` — konta dostawców AI (OpenAI, Anthropic, Gemini, Azure OpenAI, inne)

Klucze API kont AI są szyfrowane AES-256-GCM przed zapisem w bazie (klucz z zmiennej `AI_KEY_SECRET`,
w dev domyślny klucz tylko do lokalnego użycia — **na produkcji ustaw własny, 32-bajtowy sekret w Base64**;
aplikacja odmawia startu w profilu `prod` z domyślnym kluczem). API i panel zwracają wyłącznie
zamaskowaną postać klucza (`sk-••••••••3210`) — nie istnieje endpoint odszyfrowujący klucz.
Zwykły użytkownik (`USER`) nie ma dostępu do listy, szczegółów ani edycji kont AI (403).

Dodatkowo `GET /api/accounts/me` oraz `GET /api/accounts/{id}` udostępniają wyłącznie własne konto
zalogowanego użytkownika (bez hasła); próba odczytu innego konta zwraca `403`.

`make up` jest aliasem do `make up-dev`. Dostępne też: `make up-dev`, `make up-prod`, `make dev`, `make prod`.

## Testy / lokalne uruchomienie

```bash
make check         # testy (auto: lokalny Java+Gradle, inaczej Docker)
make run           # bootRun z profilem dev na :8080 (auto: lokalny/Docker)
make build         # zbudowanie JAR-a produkcyjnego przez Docker
make clean
```

## Konfiguracja środowisk

Pliki `.env`, `.env.dev` i `.env.prod` są ignorowane przez git. `make up`/`make up PROFILE=prod` samodzielnie utworzą je z `.env.*.example`, jeśli nie istnieją.

- `.env.example` — domyślne wartości dla zwykłego `docker compose up`
- `.env.dev.example` — hasła developerskie, `JPA_DDL_AUTO=update`
- `.env.prod.example` — **zmień `DB_PASSWORD` i `AI_KEY_SECRET` przed deployem**, `JPA_DDL_AUTO=validate`

Compose używa osobnych projektów Docker: `beauty-saloon-dev` i `beauty-saloon-prod`, więc oba stacki nie kolidują ze sobą nazwami kontenerów/sieci/volumenów (ale nie mogą jednocześnie bindsować tego samego portu 8080 — zmień `APP_PORT` w `.env`).

## Struktura

- `app/` — aplikacja Spring Boot (Gradle), architektura warstwowa:
  - `domain/` — encje domenowe, wyliczenia i porty repozytoriów (bez zależności od frameworków)
  - `application/` — przypadki użycia, zapytania i porty (np. `PasswordHasher`, `UserSeeder`)
  - `infrastructure/` — adaptery JPA/JDBC, konfiguracja Spring Security, haszowanie, fixture'y
  - `userinterface/` — kontrolery web, DTO, obsługa wyjątków API oraz CLI (`cli/`)
- `admin/` — aplikacja React-admin (Vite + TypeScript)
- `app/src/main/resources/templates/` — szablony Thymeleaf
- `app/src/main/resources/static/js/` — komponenty React montowane w szablonach
- `app/src/main/resources/static/admin-static/` — zbudowany panel administratora
- `Makefile` — główne komendy (`up`, `down`, `check`, `run`, ...)
- `Dockerfile.dev` — obraz dev (mount kodu + `gradle bootRun`)
- `Dockerfile` — obraz prod (multi-stage: `bootJar` + lekki JRE)
- `docker-compose.yml` — domyślny dev stack: app + PostgreSQL (`docker compose up` działa bez `-f`)
- `docker-compose.dev.yml` — symlink do `docker-compose.yml` (dla kompatybilności)
- `docker-compose.prod.yml` — prod stack: zbudowany obraz + PostgreSQL
- `config/todoist.yaml` — konfiguracja źródła zadań Todoist
- `.claude/skills/todoist-task-runner/SKILL.md` — wspólny skill dla OpenCode i Claude (jedno źródło prawdy)
- `docs/todoist-workflow.md` — workflow/skill do brania zadań z Todoist
