# Running the tests

Every run targets **dev**: the Docker stack on your machine, or the one the GitHub workflow starts inside its runner. Never prod: the suite refuses to start unless `BASE_URL`'s host is `localhost`, `127.0.0.1`, `::1` or `host.docker.internal` (the last one only so `act` can reach your machine).

- [Prerequisites](#prerequisites)
- [First run](#first-run)
- [Choosing what runs](#choosing-what-runs)
- [Reports](#reports)
- [The pipeline in GitHub Actions](#the-pipeline-in-github-actions)
- [The pipeline on your machine](#the-pipeline-on-your-machine)
- [Settings](#settings)
- [Cleaning up](#cleaning-up)
- [Troubleshooting](#troubleshooting)

## Prerequisites

| Tool | For | Check |
|---|---|---|
| JDK 21 or newer | the tests | `scripts/find-java.sh` prints one. The Makefile finds it in `$JAVA_HOME`, `/usr/libexec/java_home -v 21+` or `~/.jdks/*`. |
| Docker | the dev stack | `docker version` |
| The sibling repos | the dev stack | `../db-postgresql-runlist` and `../restapi-spring-runlist` (or set `DB_REPO` / `API_REPO`) |
| Python 3 | the summary and coverage scripts | `python3 --version` |
| `act` (optional) | running the GitHub workflow locally | `brew install act` |
| `actionlint` (optional) | checking the workflow file | `brew install actionlint`, or the release binary from [rhysd/actionlint](https://github.com/rhysd/actionlint/releases) in `~/.local/bin` (faster where Homebrew builds from source) |

Maven isn't needed: `./mvnw` downloads it. Allure isn't needed either: the Maven plugin downloads Allure 3 and a private Node.js into `.allure/` the first time you build a report.

## First run

```bash
make env          # .env with BASE_URL and the admin credentials of ../restapi-spring-runlist/.env
make stack-up     # starts the DB and the API in Docker, or reuses them if the API already answers
make test         # everything but the opt-in admin tests, ~2 minutes
make serve        # builds the Allure report and opens it
```

`make test` ends in `BUILD FAILURE` while the API still has the differences in [FINDINGS.md](FINDINGS.md); that's the suite doing its job. `make green` runs everything except those, and must pass.

## Choosing what runs

Each test carries JUnit tags (API-Test-Design.md §7). Maven selects with `-Dgroups` (include) and `-DexcludedGroups` (exclude); both take tag expressions (`|` or, `&` and, `!` not).

| Tag | Meaning |
|---|---|
| `p1`, `p2`, `p3` | Priority: every H1 (smoke) · everything else · limits and slow cases |
| `happy`, `unauth`, `invalid`, `empty`, `notfound`, `forbidden`, `precondition`, `conflict`, `limit` | Case category |
| `auth`, `account`, `users`, `playlists`, `tracks`, `collaborators`, `library`, `follows`, `catalog`, `search`, `reference`, `cross` | Area |
| `admin` | Needs the admin password and leaves catalog rows behind. **Excluded by default.** |
| `serial` | Compares a shared counter |
| `known-issue` | Fails because the API differs from the design ([FINDINGS.md](FINDINGS.md)) |
| `framework` | The suite's own self-tests; need no API |

| Make | Maven |
|---|---|
| `make smoke` | `./mvnw clean test -Dgroups=p1` |
| `make regression` | `./mvnw clean test -Dgroups='p1 \| p2'` |
| `make test` | `./mvnw clean test` (excludes `admin`) |
| `make green` | `./mvnw clean test -DexcludedGroups='admin \| known-issue'` |
| `make full` | `./mvnw clean test -DexcludedGroups=` (admin too) |
| `make admin` | `./mvnw clean test -Dgroups=admin -DexcludedGroups=` |
| `make area AREA=playlists` | `./mvnw clean test -Dgroups=playlists` |
| `make framework` | `./mvnw clean test -Dgroups=framework` |
| | `./mvnw clean test -Dtest=CreatePlaylistTest` (one class) |
| | `./mvnw clean test -Dparallelism=2` (fewer threads) |

Always `clean` before a run: Allure doesn't clear `target/allure-results`, so results of earlier runs would mix into the report.

## Reports

- `make report` builds the Allure 3 report into `target/site/allure-maven-plugin/` (open `index.html`); `make serve` builds and opens it; `make open` reopens the last one.
- Group by epic (area) → feature (endpoint) → story (category). Each test shows its steps with the request and response attached. *Categories* separates **Known API differences** from **Product errors** (unexpected failures) and **Test errors** (the test itself broke).
- History: the plugin keeps trends in `.allure/history`, so consecutive local runs show them.
- `python3 scripts/results-summary.py` prints a Markdown summary of the last run and exits non-zero on unexpected failures.
- `target/surefire-reports` has the JUnit XML, with the case IDs as test names.

## The pipeline in GitHub Actions

`.github/workflows/api-tests.yml` runs only when triggered by hand:

- GitHub → **Actions** → **API tests** → **Run workflow**, or
- `gh workflow run api-tests.yml -f groups='p1' -f excluded_groups=admin`

| Input | Default | Meaning |
|---|---|---|
| `groups` | *(all)* | Tags to run, e.g. `p1`, `p1 \| p2`, `playlists` |
| `excluded_groups` | `admin` | Tags to skip; empty runs everything, admin included |
| `fail_on_known_issues` | `false` | Also fail on the known differences |
| `api_ref`, `db_ref` | `main` | Branch, tag or SHA of restapi-spring-runlist and db-postgresql-runlist to test |

What it does:

1. Checks out this repo and the two stack repos at the chosen refs.
2. Writes throwaway `.env` files: random JWT secret, random admin password (masked), nothing from prod.
3. Builds the API image with a GitHub Actions layer cache, starts PostgreSQL (which loads the seed) and the API with `scripts/dev-stack.sh`, and waits for the API.
4. Runs the tests against `http://localhost:8081/api/v1` inside the runner.
5. Builds the Allure report and uploads it as the **allure-report** artifact (plus **test-results**: raw Allure results and JUnit XML), kept 14 days.
6. Writes the summary to the job page and applies the quality gate.
7. Stops the stack and deletes its volumes.

Download the report: `gh run download <run-id> -n allure-report`, then open `index.html` (or `npx allure open .`).

## The pipeline on your machine

Two ways, for two needs:

**`make pipeline`**: the workflow's steps as a script (`scripts/pipeline.sh`), on your machine and against your dev stack. Fast; use it before pushing.

```bash
make pipeline
TEST_GROUPS=p1 make pipeline                      # smoke only
TEST_EXCLUDED_GROUPS= make pipeline               # admin included
FAIL_ON_KNOWN_ISSUES=1 make pipeline              # strict gate
```

**`make act`**: the workflow file itself, run by [act](https://nektosact.com) in a container. Use it to test changes to `api-tests.yml`. Under act the workflow skips the steps that would start a second stack (their container names would clash with yours) and points the tests at your running stack through `host.docker.internal`; `--env-file .env` passes your admin credentials.

```bash
make stack-up
make act                       # all but admin
make act GROUPS_INPUT=p1       # smoke
make act-list                  # what act would run
actionlint                     # check the workflow file
```

The first `act` run downloads its runner image (`catthehacker/ubuntu:act-latest`, about 1.5 GB; `.actrc` picks it) and a JDK. `--bind` mounts this folder into the container, so the report and results land in your `target/` as after a normal run. The two artifact uploads are skipped under act: its built-in artifact server doesn't support `actions/upload-artifact` v7.

## Settings

Read in this order: JVM system property, environment variable, `.env`, default.

| Name | Default | Meaning |
|---|---|---|
| `BASE_URL` | `http://localhost:8081/api/v1` | The API under test. Dev hosts only. |
| `APP_ADMIN_USERNAME` | – | The seed's super user (`oscargm`), for `admin` tests |
| `APP_ADMIN_PASSWORD` | – | Its password, as in the API's `.env`. Without it, admin tests are skipped. |
| `APP_JWT_ACCESS_TOKEN_TTL` | – | Set it (e.g. `1m`) only when the API runs with the same short TTL; enables X-09 / U5 |
| `-Dparallelism` | `4` | Test classes running at once |

To run X-09: set `APP_JWT_ACCESS_TOKEN_TTL=1m` in `../restapi-spring-runlist/.env` and here, restart the API (`make restart` there), then `./mvnw clean test -Dtest=ExpiredTokenTest`. It waits about two minutes. Remove the setting afterwards.

## Cleaning up

- Each test deletes what it created, and the run deletes every user it signed up (`DELETE /me` cascades to their playlists, library and follows). A normal run leaves nothing behind.
- A run you killed can leave users named `t<6 hex>.<role>`: `make sweep` deletes them from the dev database.
- The `admin` tests create artists and albums (named `Test Artist <run>…`, `Test Album <run>…`) that the API can't delete. `make stack-reset` reloads the seed, which removes them along with everything else in the dev database.
- `make clean` deletes `target/`. `.allure/` keeps the Allure runtime and history; delete it to start fresh.

## Troubleshooting

| Symptom | Cause and fix |
|---|---|
| `Refusing to run: BASE_URL=…` | `BASE_URL` isn't a local host. That's on purpose; point it at the dev stack. |
| `The run's setup failed: The dev API at … doesn't answer` | The stack isn't up: `make stack-up`, then `make stack-status`. API logs: `docker logs music-api`. |
| `JDK 21 or newer is required` | Maven runs on Java 19. Use `make`, or `export JAVA_HOME=$(scripts/find-java.sh)`. |
| Admin tests are skipped | `APP_ADMIN_PASSWORD` isn't set: `make env` (or copy it from the API's `.env`). |
| Admin login fails with `401 invalid_credentials` | The API sets the super user's password only while it has none. After changing it in the API's `.env`, `make stack-reset`. |
| `No free owned playlists for t….owner after 3 minutes` | A test creates playlists without cleaning up; look for a test that uses `as(owner).playlists().create(...)` instead of `fresh.createPlaylist(...)`. |
| Old results in the report | Run with `clean` (the Make targets do). |
| `act`: `Cannot connect to the Docker daemon` | Start Docker Desktop. |
| `act`: tests can't reach `host.docker.internal:8081` | Start the stack first (`make stack-up`); Docker Desktop provides that host name. |
