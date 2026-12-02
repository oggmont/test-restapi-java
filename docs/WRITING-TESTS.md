# Writing tests

Every test is a row of [API-Test-Design.md](https://github.com/oggmont/design-system-runlist/blob/main/API-Test-Design.md). Start there: find the endpoint's table, its case ID, and what it expects. If the case isn't in the design yet, add it to the design first (IDs are stable: add, never renumber).

## A test class

One class per endpoint, in the area's package, named after what the endpoint does. One method per case.

```java
@Area.Playlists                                         // tag "playlists" + Allure epic
@Feature("T-PL-01 POST /playlists")                     // Allure feature: the endpoint
@DisplayName("T-PL-01 POST /playlists (create)")
class CreatePlaylistTest extends ApiTest {

    @Test @Happy @P1                                    // category + priority (tag, story, severity)
    @DisplayName("T-PL-01-H1 create a private playlist with tracks")   // starts with the case ID
    void createsAPrivatePlaylistWithTracks() {
        ApiResponse created = fresh.createPlaylist(data.owner(),
                        NewPlaylist.withTracks("Sunday " + data.run(), catalog().firstThree()))
                .created()
                .matches(PLAYLIST_DETAIL);

        created.then().body("visibility", equalTo("private"));
    }

    @Test @Unauth @P2
    @DisplayName("T-PL-01-U1 no token")
    void needsAToken() {
        anon().playlists().create(NewPlaylist.named("x")).unauthorized();
    }
}
```

Checklist for each case:

- `@DisplayName` starts with the exact case ID (`T-PL-01-H1`, `X-08`). Reports, the JUnit XML and `scripts/coverage.py` rely on it.
- One category annotation: `@Happy`, `@Unauth`, `@Invalid`, `@Empty`, `@NotFound`, `@Forbidden`, `@Precondition`, `@Conflict` or `@Limit` (the letter of the ID).
- One priority: `@P1` for every H1, `@P3` for limits and cases the design marks (P3), `@P2` for the rest.
- Status first, then error code, then shape, then values. Never assert `error.message`.
- After adding cases: `python3 scripts/coverage.py --write docs/COVERAGE.md`.

## What a test has

`ApiTest` gives each test:

| | What | Example |
|---|---|---|
| `anon()` | No `Authorization` header | `anon().catalog().artist(Catalog.BAND)` |
| `as(caller)` | `Authorization: Bearer …` of a user or any token | `as(data.editor())`, `as(Caller.bearer(BAD_TOKEN, "bad token"))` |
| `data` | The run's fixtures, **read-only** | `data.owner()`, `data.plShared()`, `data.run()`, `data.missing()`, `data.admin()` |
| `fresh` | Things this test may change; deleted after it | `fresh.user()`, `fresh.playlist(owner)`, `fresh.sharedPlaylist()` |
| `catalog()` | Catalog rows resolved by slug | `catalog().t1()`, `catalog().albumId()`, `catalog().many(21)` |
| `MISSING_ID`, `BAD_TOKEN` | `{missing_id}`, `{bad_token}` | |

The fixtures are API-Test-Design.md §4:

| Fixture | |
|---|---|
| `data.owner()` | Owns `pl_private`, `pl_public` (its favorite) and `pl_shared` |
| `data.editor()` / `data.viewer()` | Editor / viewer on `pl_shared`; editor follows owner |
| `data.stranger()` | No relation to the playlists; follows owner (after editor) |
| `data.admin()` | The super user; skips the test when the password isn't configured |
| `fresh.user()` | A new user `t{run}.f<n>`, logged in |
| `fresh.playlist(owner[, tracks])` | `pl_fresh`: private, {t1} {t2} {t3} unless given |
| `fresh.sharedPlaylist([tracks])` | owner's `pl_fresh` with editor as editor and viewer as viewer (§9.5) |
| `fresh.publicPlaylist(owner)` | `pl_fresh` its owner has favorited |
| `fresh.favorite(user, playlist)` | A favorite that respects the 5-favorite quota of fixture users |
| `fresh.addCollaborator(playlist, user, role)` | |
| `fresh.signUp(body)` · `fresh.createPlaylist(owner, body)` · `fresh.copyPlaylist(caller, id, body)` | The endpoint under test, with cleanup registered first |

## Rules

1. **Create what you change.** Never write to `data.*` playlists or change fixture users (password, profile, follows). Use `fresh`.
2. **Go through `fresh` when the endpoint under test creates something.** `as(owner).playlists().create(...)` directly leaves a playlist behind when the test fails, and uses up one of owner's 20 slots for the rest of the run.
3. **No absolute counts on shared data.** Assert relations: "contains", "doesn't contain", "in this order", "`total` ≥ items", before/after on your own data.
4. **IDs by key.** Catalog rows through `catalog()`, users by username. Never a literal ID except `MISSING_ID`.
5. **Versions are opaque.** `IfMatch.of(Playlists.etag(playlist))`; compare ETags, don't compute them.
6. **Several values in one case:** `assertAll(() -> …, () -> …)`, so every failing value is reported.
7. **Shared counters:** a test that follows/unfollows `pink-floyd` or `owner` takes `@ResourceLock(Locks.ARTIST_FOLLOWERS)` / `@ResourceLock(Locks.OWNER_FOLLOWERS)` on its class; a before/after comparison is also `@Serial`.

## Assertions

```java
response.ok() / created() / noContent() / status(404)
response.badRequest()                     // 400 bad_request
response.unauthorized()                   // 401 unauthorized + WWW-Authenticate: Bearer   (U1)
response.invalidToken()                   // 401 invalid_token + error="invalid_token"     (U2, U3, U5)
response.forbidden()                      // 403 forbidden                                  (F1)
response.notFound()                       // 404 not_found                                  (N1)
response.hidden()                         // 404, any code: can't view                      (N2)
response.preconditionFailed()             // 412                                            (P1, P3)
response.preconditionRequired()           // 428                                            (P2)
response.conflict("username_taken")       // 409 + code                                     (C1)
response.unprocessable("playlist_full")   // 422 + code
response.validationFailed("name")         // 422 validation_failed + details for the fields (E2)
response.invalidFields("name")            // 422, any code, details for the fields          (I3)
response.matches(ResponseSchema.X)        // JSON Schema
response.paged(limit, offset)             // §6 paged list
response.then().body("a.b", equalTo(1))   // REST Assured / Hamcrest on the body
response.intPath("x") / string("x") / ids("items.id") / list("items.name", String.class) / tree()
Playlists.trackOrder(p) / Playlists.etag(p) / Playlists.assertContiguous(entries)
```

You don't need to check the content type, the error envelope, secret fields or timestamp formats: `ContractInvariantsFilter` does it on every response.

## Schemas

A new response shape gets a schema in `src/test/resources/schemas/<name>.json` and a constant in `ResponseSchema`:

```json
{
  "$schema": "https://json-schema.org/draft/2020-12/schema",
  "$id": "https://runlist.test/schemas/<name>.json",
  "title": "GET /what/it/answers",
  "type": "object",
  "required": ["…"],
  "properties": { "owner": { "$ref": "common.json#/$defs/user-ref" } }
}
```

Require what the design guarantees; don't forbid extra fields (the API may add some), except where the design says a field must not be there (`no-email`, `no-share-token`, `no-secrets` in `common.json`). `make framework` checks every schema compiles.

## When the API differs from the design

Keep asserting the design. Then:

1. Add `@KnownIssue @Issue("F-nn")` to the case (next free number).
2. Describe it in [FINDINGS.md](FINDINGS.md): the request, the answer, and which document says otherwise.
3. If it would fail many unrelated tests (a shared schema, the invariants filter), narrow it to the one case the design names, as F-01 does.

When it's fixed, remove the annotations and the row. If the design changed instead, update the test to the new design.

## Data-driven cases

```java
@ParameterizedTest(name = "T-REF-01-H1 {0}")              // the ID in every invocation's name
@ValueSource(strings = {"countries", "artist-types", …})
@Happy @P1
@DisplayName("T-REF-01-H1 every list")
void servesEveryList(String name) { … }
```

The §8 inventory is `cross/Endpoint.java`; X-01 and X-02 run over it. A new endpoint goes there too, with its auth.
