package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.TRACK_SEARCH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-08 GET /tracks?q=")
@DisplayName("T-CAT-08 GET /tracks?q= (song search)")
class TrackSearchTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-08-H1 search by artist name")
    void searchesByArtist() {
        ApiResponse result = anon().catalog().searchTracks(Query.of("q", "daft punk")).ok().matches(TRACK_SEARCH).paged();

        assertThat(result.string("query")).isEqualTo("daft punk");
        assertThat(result.intPath("total")).isPositive();
        List<Map<String, Object>> items = result.path("items");
        assertThat(items).allSatisfy(TrackSearchTest::assertMatchesDaftPunk);
    }

    @SuppressWarnings("unchecked")
    private static void assertMatchesDaftPunk(Map<String, Object> track) {
        List<String> artists = (List<String>) track.get("artists");
        Map<String, Object> album = (Map<String, Object>) track.get("album");
        boolean matches = artists.contains("Daft Punk")
                || "daft-punk".equals(album.get("artist_slug"))
                || String.valueOf(album.get("title")).toLowerCase(Locale.ROOT).contains("daft punk")
                || String.valueOf(track.get("name")).toLowerCase(Locale.ROOT).contains("daft punk");
        assertThat(matches).as("track %s matches 'daft punk'", track).isTrue();
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-08-H2 search by album title")
    void searchesByAlbum() {
        assertThat(anon().catalog().searchTracks(Query.of("q", "abbey road", "limit", 100)).ok().ids("items.track_id"))
                .contains(catalog().t1());
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-08-H3 accent-insensitive")
    void isAccentInsensitive() {
        List<Object> artists = anon().catalog().searchTracks(Query.of("q", "jose jose", "limit", 100)).ok()
                .list("items.artists", Object.class);

        assertThat(artists).anySatisfy(a -> assertThat(String.valueOf(a)).contains("José José"));
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-08-H4 paging")
    void pages() {
        ApiResponse page = anon().catalog().searchTracks(Query.of("q", "the", "limit", 2, "offset", 2)).ok().paged(2, 2);

        assertThat(page.list("items", Object.class)).hasSize(2);
        assertThat(page.intPath("total")).isGreaterThan(2);
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-08-H5 is_liked with a token")
    void tellsWhichAreLiked() {
        TestUser user = fresh.user();
        as(user).library().like(catalog().t1()).noContent();

        List<Map<String, Object>> items = as(user).catalog().searchTracks(Query.of("q", "come together", "limit", 100)).ok().path("items");

        assertThat(items).filteredOn(t -> ((Number) t.get("track_id")).intValue() == catalog().t1())
                .singleElement().satisfies(t -> assertThat(t).containsEntry("is_liked", true));
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-08-H6 no match")
    void noMatch() {
        anon().catalog().searchTracks(Query.of("q", "zzqqxx" + data.run())).ok().then()
                .body("items", empty())
                .body("total", equalTo(0));
    }

    @Test @Empty @P2
    @DisplayName("T-CAT-08-E1 one character")
    void oneCharacter() {
        anon().catalog().searchTracks(Query.of("q", "a")).unprocessable("query_too_short");
    }

    @Test @Empty @P2
    @DisplayName("T-CAT-08-E2 empty or blank")
    void emptyOrBlank() {
        assertAll(
                () -> anon().catalog().searchTracks(Query.of("q", "")).status(422),
                () -> anon().catalog().searchTracks(Query.of("q", "  ")).status(422));
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-08-I1 too long")
    void tooLong() {
        anon().catalog().searchTracks(Query.of("q", repeat('a', 101))).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-08-I2 paging out of range")
    void pagingOutOfRange() {
        anon().catalog().searchTracks(Query.of("q", "daft", "limit", 0)).status(422);
    }
}
