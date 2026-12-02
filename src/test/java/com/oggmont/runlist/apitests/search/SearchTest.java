package com.oggmont.runlist.apitests.search;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.SEARCH_RESULTS;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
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
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Search
@Feature("T-SRC-01 GET /search")
@DisplayName("T-SRC-01 GET /search?q=")
class SearchTest extends ApiTest {

    private static List<Map<String, Object>> items(ApiResponse response) {
        return response.path("items");
    }

    @Test @Happy @P1
    @DisplayName("T-SRC-01-H1 search everything")
    void searchesEverything() {
        ApiResponse result = anon().search().search(Query.of("q", "come together")).ok().matches(SEARCH_RESULTS);

        assertThat(result.string("query")).isEqualTo("come together");
        assertThat(items(result)).anySatisfy(i -> assertThat(i).containsEntry("kind", "song").containsEntry("name", "Come Together"));
        assertThat(items(result)).anySatisfy(i -> assertThat(i).containsEntry("kind", "track").containsEntry("name", "Come Together"));
    }

    @Test @Happy @P2
    @DisplayName("T-SRC-01-H2 filter by kind")
    void filtersByKind() {
        assertThat(anon().search().search(Query.of("q", "come together", "types", "song")).ok().list("items.kind", String.class))
                .isNotEmpty().containsOnly("song");
    }

    @Test @Happy @P2
    @DisplayName("T-SRC-01-H3 accent-insensitive")
    void isAccentInsensitive() {
        assertThat(items(anon().search().search(Query.of("q", "jose")).ok()))
                .anySatisfy(i -> assertThat(i).containsEntry("kind", "artist").containsEntry("name", "José José"));
    }

    @Test @Happy @P2
    @DisplayName("T-SRC-01-H4 slug on artists")
    void includesSlugs() {
        assertThat(items(anon().search().search(Query.of("q", "beatles", "types", "artist")).ok()))
                .anySatisfy(i -> assertThat(i).containsEntry("name", "The Beatles").containsEntry("slug", Catalog.BAND));
    }

    @Test @Happy @P2
    @DisplayName("T-SRC-01-H5 public playlists only")
    void findsPublicPlaylistsOnly() {
        List<String> names = anon().search().search(Query.of("q", data.run(), "types", "playlist")).ok()
                .list("items.name", String.class);

        assertThat(names).contains(data.plPublic().name()).doesNotContain(data.plPrivate().name(), data.plShared().name());
    }

    @Test @Happy @P2
    @DisplayName("T-SRC-01-H6 limit")
    void honorsTheLimit() {
        assertThat(anon().search().search(Query.of("q", "the", "limit", 3)).ok().list("items", Object.class)).hasSizeLessThanOrEqualTo(3);
    }

    @Test @Invalid @P2
    @DisplayName("T-SRC-01-I1 unknown kind")
    void unknownKind() {
        anon().search().search(Query.of("q", "come together", "types", "bogus")).unprocessable("invalid_type");
    }

    @Test @Invalid @P2
    @DisplayName("T-SRC-01-I2 too long")
    void tooLong() {
        anon().search().search(Query.of("q", repeat('a', 101))).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-SRC-01-I3 limit out of range")
    void limitOutOfRange() {
        assertAll(
                () -> anon().search().search(Query.of("q", "the", "limit", 0)).status(422),
                () -> anon().search().search(Query.of("q", "the", "limit", 101)).status(422));
    }

    @Test @Empty @P2
    @DisplayName("T-SRC-01-E1 blank")
    void blank() {
        assertAll(
                () -> anon().search().search(Query.of("q", "")).status(422),
                () -> anon().search().search(Query.of("q", " ")).status(422));
    }

    @Test @Empty @P2
    @DisplayName("T-SRC-01-E2 missing")
    void missing() {
        anon().search().search(Query.none()).badRequest();
    }
}
