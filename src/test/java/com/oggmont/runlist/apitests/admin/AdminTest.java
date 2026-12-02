package com.oggmont.runlist.apitests.admin;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.tags.AdminOnly;
import java.util.List;
import java.util.Map;

/**
 * Base of the {@code admin} tests (API-Test-Design.md §9.12). They need {@code APP_ADMIN_USERNAME}
 * and {@code APP_ADMIN_PASSWORD}, and they leave catalog rows in the dev database that the API can't
 * delete: every name carries the run ID, and {@code make reset} in db-postgresql-runlist removes them.
 */
@AdminOnly
abstract class AdminTest extends ApiTest {

    protected TestUser admin() {
        return data.admin();
    }

    /** A unique suffix for catalog rows: {@code {run}-<n>}. */
    protected String unique() {
        return data.run() + "-" + fresh.username().replaceAll("\\D+", "");
    }

    /** {@code POST /admin/artists}: a new group from MX, named {@code Test Artist {run}-<n>}. */
    protected ApiResponse newArtist() {
        return as(admin()).admin()
                .createArtist(Json.object("name", "Test Artist " + unique(), "artist_type", "group", "country_code", "MX"))
                .created();
    }

    protected Map<String, Object> albumBody(int artistId, int genreId) {
        return Json.object(
                "title", "Test Album " + unique(),
                "artist_id", artistId,
                "album_type", "studio",
                "release_date", "2003-11-17",
                "artists", List.of(Json.object("artist_id", artistId, "role", "main")),
                "genres", List.of(Json.object("genre_id", genreId, "is_primary", true)));
    }

    /** {@code POST /admin/albums} for a new artist, with Rock as primary genre. */
    protected ApiResponse newAlbum() {
        int artistId = newArtist().intPath("artist_id");
        return as(admin()).admin().createAlbum(albumBody(artistId, catalog().genreId())).created();
    }

    /** A genre that isn't {@code {genre_id}} (Rock), for two-genre cases. */
    protected int otherGenreId() {
        List<Integer> roots = anon().catalog().genres().ok().ids("genre_id");
        return roots.stream().filter(id -> id != catalog().genreId()).findFirst().orElseThrow();
    }
}
