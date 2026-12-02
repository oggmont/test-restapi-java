package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ARTIST_PAGE;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Sorting;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The catalog is public and read-only: "anon works" is each endpoint's H1, U2 is in X-02 (§9.9). */
@Area.Catalog
@Feature("T-CAT-01 GET /artists")
@DisplayName("T-CAT-01 GET /artists")
class ArtistsTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-01-H1 list artists, sorted by name")
    void listsArtistsByName() {
        List<String> names = anon().catalog().artists(Query.limit(100)).ok().matches(ARTIST_PAGE).paged(100, 0)
                .list("items.name", String.class);

        assertThat(names).isSortedAccordingTo(Sorting.ACCENT_INSENSITIVE);
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-01-H2 filter by type and country")
    void filtersByTypeAndCountry() {
        ApiResponse page = anon().catalog().artists(Query.of("type", "group", "country", "GB", "limit", 100)).ok();

        assertThat(page.list("items.slug", String.class)).contains(Catalog.BAND);
        assertThat(page.list("items.artist_type", String.class)).containsOnly("group");
        assertThat(page.list("items.country_code", String.class)).containsOnly("GB");
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-01-H3 sort by followers")
    void sortsByFollowers() {
        assertThat(anon().catalog().artists(Query.of("sort", "followers", "limit", 100)).ok().ids("items.follower_count"))
                .isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-01-I1 country not two letters")
    void refusesALongCountry() {
        anon().catalog().artists(Query.of("country", "GBR")).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-01-I2 unknown sort")
    void refusesAnUnknownSort() {
        anon().catalog().artists(Query.of("sort", "bogus")).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-01-I3 unknown type: 422 or an empty list (Q-T-05)")
    void unknownType() {
        ApiResponse response = anon().catalog().artists(Query.of("type", "bogus"));

        Allure.parameter("Q-T-05 answer", response.status());
        if (response.status() == 200) {
            assertThat(response.list("items", Object.class)).isEmpty();
        } else {
            response.status(422);
        }
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-01-I4 paging out of range")
    void pagingOutOfRange() {
        anon().catalog().artists(Query.limit(101)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-CAT-01-E1 empty filter")
    void emptyFilter() {
        anon().catalog().artists(Query.of("country", "")).status(422);
    }
}
