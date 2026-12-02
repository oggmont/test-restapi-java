# test-restapi-java

Automated tests of the **Runlist REST API** ([restapi-spring-runlist](https://github.com/oggmont/restapi-spring-runlist)), built from the test design in [design-system-runlist/API-Test-Design.md](https://github.com/oggmont/design-system-runlist/blob/main/API-Test-Design.md).

- **All 74 endpoints and the cross-cutting rules**: 536 design cases, 535 automated (one is unreachable with today's seed), ~790 test runs with the data-driven ones, about 2 minutes.
- **Every response is validated**: JSON Schema (draft 2020-12) for each shape, plus the contract rules on every single response (error envelope, JSON content type, no secret fields, timestamp, duration and ETag formats).
- **Dev only.** The suite refuses to start unless the API is on this machine. It never touches prod.
- **Leaves nothing behind.** Every test deletes what it created; the run deletes every user it signed up.
- **Allure 3 report**, a **manual GitHub Actions pipeline** with its own throwaway stack, and the same pipeline **locally** (`make pipeline`, or the workflow file itself with `act`).

## Stack

Java 21+ · Maven (wrapper) · JUnit 6 · REST Assured 6 · AssertJ · networknt JSON Schema validator · Jackson 3 · Allure 3 · GitHub Actions · act

## Quick start

Needs Docker, a JDK 21+ and the two sibling repos (`../db-postgresql-runlist`, `../restapi-spring-runlist`). No Maven or Allure install needed.

```bash
make env          # .env: BASE_URL + admin credentials copied from the API's .env
make stack-up     # dev stack in Docker (reused if it's already running)
make test         # all but the opt-in admin tests
make serve        # Allure report in the browser
```

`make help` lists every command. [docs/RUNNING.md](docs/RUNNING.md) covers selection, settings, CI and troubleshooting.

| Command | Runs |
|---|---|
| `make smoke` | p1: the happy path of every endpoint |
| `make regression` | p1 + p2 |
| `make test` | everything except `admin` |
| `make green` | everything except `admin` and the known API differences |
| `make full` | everything, `admin` included |
| `make area AREA=playlists` | one area |
| `make pipeline` | the CI pipeline on this machine: stack, tests, report, summary, quality gate |
| `make act` | the GitHub workflow itself, locally, with act |

## Pipeline

**GitHub Actions**, manual only: *Actions → API tests → Run workflow*, or `gh workflow run api-tests.yml -f groups=p1`. It checks out the database and the API at the refs you choose, starts them in Docker inside the runner with throwaway secrets, runs the tests against `localhost`, and publishes the Allure report as an artifact and a summary on the run page. Unexpected failures fail the run; the known API differences are reported without failing it (unless `fail_on_known_issues`). Details: [RUNNING.md › The pipeline in GitHub Actions](docs/RUNNING.md#the-pipeline-in-github-actions).

**Locally**: `make pipeline` runs the same steps against your dev stack; `make act` runs the workflow file in a container. See [RUNNING.md › The pipeline on your machine](docs/RUNNING.md#the-pipeline-on-your-machine).

## What the tests found

The suite asserts the design, so where the API differs a test fails on purpose and is tracked as a known issue instead of being bent to the API. It found ten such differences, from a misnamed field to wrong-type paging parameters answering `422` instead of `400`, each written up in [docs/FINDINGS.md](docs/FINDINGS.md) with the request, the answer and the document it contradicts. Nine have since been fixed in the API or settled in the design; one is still open (F-04: anonymous calls to unknown routes get `401`).

## Layout

```
.
├── pom.xml, mvnw               Maven build (wrapper: no Maven install needed)
├── Makefile                    every command; make help
├── allurerc.mjs                Allure 3 report settings
├── .env.example                settings template (.env is git-ignored)
├── .github/workflows/api-tests.yml   the manual pipeline
├── scripts/
│   ├── dev-stack.sh            start/check/stop/reset the dev stack, sweep leftovers
│   ├── pipeline.sh             the pipeline's steps, locally
│   ├── results-summary.py      Markdown summary + quality gate
│   ├── coverage.py             design case IDs → tests (docs/COVERAGE.md)
│   └── find-java.sh            locates a JDK 21+
├── docs/                       ARCHITECTURE, RUNNING, WRITING-TESTS, FINDINGS, COVERAGE
└── src/test/
    ├── java/com/oggmont/runlist/apitests/
    │   ├── support/            the framework: config, http, api, model, fixtures, schema, assertions, tags
    │   ├── auth/ account/ users/ playlists/ tracks/ collaborators/
    │   ├── library/ follows/ catalog/ search/ reference/ admin/
    │   └── cross/              X-01 … X-12: bad tokens, protocol, paging, expiry, CORS, envelope
    └── resources/
        ├── schemas/            one JSON Schema per response shape + common.json
        ├── junit-platform.properties   parallel classes, method order
        └── allure.properties
```

## Documentation

| Document | For |
|---|---|
| [docs/RUNNING.md](docs/RUNNING.md) | Running locally and in CI, settings, reports, cleanup, troubleshooting |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | How the framework is built and why |
| [docs/WRITING-TESTS.md](docs/WRITING-TESTS.md) | Adding or changing a test case |
| [docs/FINDINGS.md](docs/FINDINGS.md) | Where the API differs from the design; answers to its open questions |
| [docs/COVERAGE.md](docs/COVERAGE.md) | Every design case and the test that covers it (generated) |

## Related repositories

| Repo | Role |
|---|---|
| [design-system-runlist](https://github.com/oggmont/design-system-runlist) | API-Design.md (contract), API-Test-Design.md (the cases these tests implement) |
| [restapi-spring-runlist](https://github.com/oggmont/restapi-spring-runlist) | The API under test |
| [db-postgresql-runlist](https://github.com/oggmont/db-postgresql-runlist) | Its PostgreSQL database and seed |
