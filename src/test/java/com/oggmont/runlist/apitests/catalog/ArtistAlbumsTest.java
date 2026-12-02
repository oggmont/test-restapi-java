package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ARTIST_ALBUM_PAGE;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-03 GET /artists/{slug}/albums")
@DisplayName("T-CAT-03 GET /artists/{slug}/albums")
class ArtistAlbumsTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-03-H1 discography, by release date, nulls last")
    void listsTheDiscography() {
        ApiResponse page = anon().catalog().artistAlbums(Catalog.BAND, Query.limit(100)).ok().matches(ARTIST_ALBUM_PAGE);

        List<Map<String, Object>> items = page.path("items");
        assertThat(items).anySatisfy(a -> assertThat(a)
                .containsEntry("slug", Catalog.ALBUM_SLUG)
                .containsEntry("role", "main"));
        List<String> dates = page.list("items.release_date", String.class);
        assertThat(dates).isSortedAccordingTo(Comparator.nullsLast(Comparator.<String>naturalOrder()));
        assertThat(dates.stream().dropWhile(Objects::nonNull)).allMatch(Objects::isNull);
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-03-H2 filter by type")
    void filtersByType() {
        assertThat(anon().catalog().artistAlbums(Catalog.BAND, Query.of("type", "studio", "limit", 100)).ok()
                .list("items.album_type", String.class))
                .isNotEmpty().containsOnly("studio");
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-03-N1 unknown artist")
    void unknownArtist() {
        anon().catalog().artistAlbums(data.missing(), Query.none()).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-03-I1 unknown type: 422 or an empty list (Q-T-05)")
    void unknownType() {
        ApiResponse response = anon().catalog().artistAlbums(Catalog.BAND, Query.of("type", "bogus"));

        Allure.parameter("Q-T-05 answer", response.status());
        if (response.status() == 200) {
            assertThat(response.list("items", Object.class)).isEmpty();
        } else {
            response.status(422);
        }
    }
}
