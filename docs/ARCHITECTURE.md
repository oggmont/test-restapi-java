# Architecture

How the suite is built, and why. For running it see [RUNNING.md](RUNNING.md); for adding cases see [WRITING-TESTS.md](WRITING-TESTS.md).

## Layers

```mermaid
flowchart TB
    subgraph tests["Tests: one class per endpoint (auth, account, …, admin, cross)"]
        T["CreatePlaylistTest<br/>@Happy @P1 · @DisplayName(&quot;T-PL-01-H1 …&quot;)"]
    end
    subgraph fixtures["support/fixtures"]
        TD["TestData<br/>run-scoped, read-only"]
        FR["Fresh<br/>test-scoped, auto-cleanup"]
        TU["TestUser<br/>token refresh · quotas"]
        EXT["ApiTestExtension"]
    end
    subgraph api["support/api"]
        API["Api.as(caller)"] --> CL["AuthClient · PlaylistsClient · …<br/>one method per endpoint"]
    end
    subgraph http["support/http"]
        HTTP["Http: one RequestSpecification"] --> F1["ContractInvariantsFilter"] --> F2["AllureRestAssured"]
        AR["ApiResponse<br/>status → code → schema"]
    end
    SCH["support/schema<br/>ResponseSchema + JSON Schemas"]
    CFG["support/config<br/>TestConfig + DevOnlyGuard"]

    T --> API
    T --> AR
    T --> TD & FR
    EXT --> TD & FR
    CL --> HTTP
    HTTP --> CFG
    AR --> SCH
    F1 --> SCH
    F2 --> DEV[("dev stack<br/>localhost:8081")]
```

| Package | Responsibility | Key types |
|---|---|---|
| `support/config` | Settings, and the guarantee that the suite only reaches dev | `TestConfig`, `DevOnlyGuard`, `DotEnv` |
| `support/http` | Sending requests and judging responses, the same way everywhere | `Http`, `ApiResponse`, `ContractInvariantsFilter`, `Caller`, `Body`, `Query`, `IfMatch` |
| `support/api` | The API's endpoints as methods | `Api`, `*Client`, `RawClient` |
| `support/model` | Request bodies as records (snake_case JSON) | `SignUp`, `NewPlaylist`, `AddTracks`, `Move`, `Role`, … |
| `support/fixtures` | Test data: what exists for the whole run, what one test creates, and deleting it all | `TestData`, `Fresh`, `TestUser`, `Catalog`, `ApiTestExtension`, `Cleanup` |
| `support/schema` | JSON Schema validation of response bodies | `ResponseSchema`, `JsonSchemas` |
| `support/assertions` | Domain checks that several tests share | `Playlists` (order, contiguity, ETag), `Sorting`, `Jwt` |
| `support/tags` | Tags, Allure labels and locks as annotations | `@Happy`…`@Limit`, `@P1`–`@P3`, `@Area.*`, `@AdminOnly`, `@Serial`, `@KnownIssue`, `Locks` |

## Object design

**Clients describe the API; tests decide what's right.** A client method is one endpoint and returns an `ApiResponse` without checking anything, so the same method serves the happy path and every negative case:

```java
as(data.owner()).playlists().create(NewPlaylist.withTracks(name, tracks))   // client: one endpoint
        .created()                                                         // status
        .matches(PLAYLIST_DETAIL)                                          // shape (JSON Schema)
        .then().body("visibility", equalTo("private"));                   // values (REST Assured)

anon().playlists().create(NewPlaylist.named("x")).unauthorized();         // same method, negative case
```

Path parameters are `Object` on purpose: tests send `"abc"` where an ID goes. Bodies are `Object` too: a record or map becomes JSON, and `Body.malformed()`, `Body.none()` and `Body.raw(...)` cover the cases that aren't JSON objects.

**`ApiResponse` checks in the design's order** (API-Test-Design.md §3 rule 5): status, then `error.code`, then the shape. Its vocabulary is the design's: `unauthorized()` (U1), `invalidToken()` (U2/U3), `hidden()` (N2), `notFound()` (N1), `forbidden()` (F1), `preconditionFailed()` (P1), `preconditionRequired()` (P2), `validationFailed(fields…)` (E2), `invalidFields(fields…)` (I3), `paged(limit, offset)`. Each failure message carries the request and the body.

**`Caller` is who sends.** `Caller.anonymous()` is the design's `anon`, `Caller.bearer(token, label)` is any token (bad, tampered, expired), and every `TestUser` is a caller. `Api.as(caller)` binds clients to it.

**The value types make invalid states hard to write.** `IfMatch.of(etag)` refuses a blank tag, `IfMatch.STALE` and `IfMatch.weak(...)` are the P1 and P3 cases, `IfMatch.NONE` is P2. `ResponseSchema` is an enum, so a schema that doesn't exist is a compile error. Request records drop `null` components; `Json.object(...)` keeps them when a test means to send `null`.

## The request path

1. `Client.call` opens an Allure step (`POST /playlists as t3fa9c1.owner`) and builds the request from `Http.request(caller)`: base URL from `TestConfig`, `Accept: application/json`, timeouts, and logging that hides `Authorization`.
2. `ContractInvariantsFilter` sends the request through `AllureRestAssured` (which attaches the request and the response to the report), then checks the response against the rules every response follows (§6, X-12):
   - a body is `application/json`; a `204` has none;
   - every `4xx`/`5xx` is the error envelope (`schemas/error.json`);
   - no `password`, `password_hash` or `auth_subject` anywhere in a body;
   - `*_at` fields are ISO 8601 UTC, `duration` is `m:ss`, an `ETag` is `"<integer>"`.

   A violation fails the test that made the request. So these rules are checked on several thousand responses per run, not in a handful of dedicated tests.
3. The test asserts on the `ApiResponse`.

## Test data

```mermaid
sequenceDiagram
    participant X as ApiTestExtension
    participant D as TestData (run)
    participant F as Fresh (per test)
    participant A as API (dev)
    X->>D: first test class: create once (root store)
    D->>A: guard BASE_URL · GET /reference/playlist-roles
    D->>A: sign up + log in owner, editor, viewer, stranger
    D->>A: resolve catalog by slug (Abbey Road, t1…t5, Rock, George Harrison…)
    D->>A: pl_private, pl_public (owner's favorite), pl_shared (editor, viewer)
    D->>A: editor, then stranger, follow owner
    loop every test
        X->>F: new Fresh
        F->>A: fresh users / playlists the test changes
        Note over F,A: the test runs
        F->>A: delete them, newest first (also when the test failed)
    end
    X->>D: after the last test: close()
    D->>A: DELETE /me for every user the run created
```

- **`TestData`** lives in JUnit's root store, so it's built once even with parallel classes, and JUnit closes it after the last test. A failed setup is stored too: every class then fails at once with the same message ("The dev API at … doesn't answer. Start it: make stack-up") instead of retrying. Its users and playlists are read-only for tests.
- **`Fresh`** is created per test and closed right after it. Everything it creates is undone in reverse order. Tests that create resources through the endpoint under test use `fresh.signUp(...)`, `fresh.createPlaylist(...)` and `fresh.copyPlaylist(...)`, which register the cleanup *before* sending the request, so a resource the API should have refused is deleted too.
- **Cleanup has three layers.** `Fresh` after each test; `TestData.close()` deletes every user the run signed up (accounts cascade to their playlists, library and follows); and `make sweep` removes `t<run>.*` users left by a run that was killed. The only data that outlives a run on purpose are the catalog rows of the opt-in `admin` tests, which the API can't delete (`make stack-reset`).
- **`TestUser.token()`** logs in again after 12 minutes, so long runs never use an expired fixture token (§3 rule 8).
- **Quotas.** Parallel tests share the fixture `owner`, who may own 20 playlists and have 5 favorites. `TestUser` holds semaphores for both: `Fresh` takes a slot before it creates or favorites and gives it back after the delete, so parallel tests wait instead of hitting `playlist_limit_reached`.
- **`Catalog`** resolves every catalog ID by slug at the start of the run (§4.4): the seed's IDs change, slugs don't.

## Parallelism

`junit-platform.properties` runs test classes concurrently (4 threads by default, `-Dparallelism=N`) and the methods of one class in order on one thread. Shared counters are guarded with `@ResourceLock` (`Locks.ARTIST_FOLLOWERS`, `Locks.OWNER_FOLLOWERS`); JUnit hoists these to the class and holds them through the test's cleanup. Cases that compare such a counter before and after are also tagged `serial`.

The API is the limit, not the client: sign-up and login hash passwords with bcrypt, so more threads make each request slower. 4 threads ran the full suite in about 2 minutes; 8 took 3.

## JSON Schemas

`src/test/resources/schemas` has one draft 2020-12 schema per response shape, plus `common.json` with the shared definitions (`playlist-summary`, `track-card`, `user-ref`, `page`, `timestamp`…). Each schema has an `$id` under `https://runlist.test/schemas/`; `JsonSchemas` maps that prefix to the classpath, so `$ref`s resolve offline, and caches compiled schemas.

The schemas also encode the §6 "never" rules: a public profile `not: {required: [email]}`, a playlist summary `not: {required: [share_token]}`, `no-secrets` on user shapes. Schemas require what the design guarantees and allow extra fields, so the API can add fields without breaking the suite. Where the API deviates in a single field (F-01), the schema doesn't require it; the one test that the design names checks it, so a deviation fails one case instead of every login.

## Reporting

- **Allure 3** (Awesome report) via `allure-maven` 3.2, which provisions its own Node.js under `.allure/`. `allurerc.mjs` names the report, hides noise labels, groups by epic → feature → story, and adds the category *Known API differences* for failures tagged `known-issue`.
- Labels come from the composed annotations: `@Area.Playlists` → epic, `@Feature("T-PL-01 POST /playlists")` → feature, `@Happy` → story, `@P1` → severity critical, plus every JUnit tag. `@Issue("F-03")` links to [FINDINGS.md](FINDINGS.md).
- Every request and response is attached to its step; `environment.properties` records the base URL, run ID and Java version.
- `scripts/results-summary.py` turns `allure-results` into a Markdown summary (the GitHub job summary) and is the quality gate: unexpected failures fail the pipeline, known differences don't (unless asked). It also reads `target/surefire-reports`, because a class whose setup failed gets no Allure result.
- `scripts/coverage.py` maps every case ID of API-Test-Design.md to its test ([COVERAGE.md](COVERAGE.md)).

## Technology choices

| Need | Choice | Why |
|---|---|---|
| Runner | JUnit 6 (Jupiter) | Tags, composed annotations, parameterized tests, parallel execution with resource locks, extensions with a closing store |
| HTTP | REST Assured 6.3 | Mature, readable `then()` matchers, filters for Allure. 7.0.0 (released four days before this suite was written) changes defaults; upgrade deliberately. |
| Assertions | AssertJ + Hamcrest | AssertJ for collections and messages; Hamcrest inside REST Assured's `body(...)` |
| JSON Schema | networknt json-schema-validator 3 | Draft 2020-12, offline `$ref` resolution, Jackson 3 |
| JSON | Jackson 3 | Records, snake_case, null handling per type |
| Report | Allure 3 | Steps, attachments, categories, history; no install thanks to the Maven plugin |
| CI | GitHub Actions + act | Manual workflow with an ephemeral dev stack; the same file runs locally with act |
