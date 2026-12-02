# Findings: where the API differs from the design

Where the API differs from its design ([API-Test-Design.md](https://github.com/oggmont/design-system-runlist/blob/main/API-Test-Design.md), [API-Design.md](https://github.com/oggmont/design-system-runlist/blob/main/API-Design.md)). The IDs are shared by the four API suites ([test-restapi-java](https://github.com/oggmont/test-restapi-java), [-javascript](https://github.com/oggmont/test-restapi-javascript), [-python](https://github.com/oggmont/test-restapi-python), [-robot](https://github.com/oggmont/test-restapi-robot)), which found the same differences independently.

When one is resolved, either by fixing the API or by changing the design, remove `@KnownIssue @Issue(...)` from its test (and update the test if the design changed), then delete the row here.

**Fixed:** F-01 to F-03 and F-05 to F-10 were found by the API suites and fixed in the API (or, for F-07, settled in the design): the refresh lifetime's field name, an over-long refresh token, wrong-type paging values, the CORS refusal's body, the collaborator list without a token, the default order of favorites, a release year that contradicts the date, and the code for two primary genres. Their markers and sections are gone; the IDs aren't reused. **Open:** F-04 only.

| ID | Area | Severity | Case(s) | Summary |
|---|---|---|---|---|
| [F-04](#F-04) | Cross-cutting | low | X-03, X-05 | Without a token, unknown routes and wrong methods get `401` |

---

## F-04

<a id="F-04"></a>

**Unknown routes and wrong methods without a token.** X-03 `GET /api/v1/nothing-here` and X-05 `PUT /api/v1/artists` answer `401 unauthorized` when no token is sent. With a token they answer `404 not_found` and `405 method_not_allowed`, as designed (the suite checks that too: X-03b, X-05b). The security filter runs before routing and treats every unknown route as protected. That hides which routes exist, which may be intended; if so, write it into API-Design.md (*Errors*) and change X-03 and X-05.

## Answers to the design's open questions

The tests also record what the API does where API-Test-Design.md §12 left the behavior open.

| Question | What the API does | Test |
|---|---|---|
| Q-T-01 `PATCH /me` with `{}` | `200`, profile unchanged, as the test expects | T-ACC-03-E2 passes |
| Q-T-03 remove a track that isn't in the playlist | `200`, `removed: 0`, as the test expects | T-PLT-06-H2 passes |
| Q-T-04 remove a user who isn't a collaborator | `204`, now the design's answer too | T-COL-03-N1b expects `204` |
| Q-T-05 unknown filter values (`?type=bogus`) | `200` with an empty list, on `/artists` and `/artists/{slug}/albums` | T-CAT-01-I3, T-CAT-03-I3 record the answer as an Allure parameter |
| Q-T-06 copy a source over 20 tracks | Reachable now: the seed has public playlists over 20 tracks; the test is still a placeholder | T-PL-08-L2 is a `@Disabled` placeholder |
| Q-T-07 does `POST /admin/albums/{id}/tracks` without `song_id` create a song? | **No**: the new track's `song_id` is `null`, so there is no song the tests own | T-ADM-06-H1 and -C1 are skipped with that reason |

## Where the tests use different data than the design

| Case | Design | Tests | Why |
|---|---|---|---|
| T-ACC-07-H1 | runs as the fixture `viewer` | a fresh viewer on a fresh playlist | Parallel tests keep adding tracks to playlists the fixture viewer can see, so "the newest item" of its feed isn't stable. |
| T-FOL-02-H2, H3 | two rows | one test | H3 starts from H2's state ("after H2"). |
| T-ACC-06-H3 | as editor, `?role=owner` | the editor first gets a playlist of its own | The fixture editor owns nothing, so the filter would be checked on an empty list. |
