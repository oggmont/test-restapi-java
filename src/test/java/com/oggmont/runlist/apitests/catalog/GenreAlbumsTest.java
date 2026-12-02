package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ALBUM_PAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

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
import io.qameta.allure.Feature;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-15 GET /genres/{id}/albums")
@DisplayName("T-CAT-15 GET /genres/{id}/albums")
class GenreAlbumsTest extends ApiTest {

    /** Every album ID of the genre, reading all pages. */
    private List<Integer> allAlbumIds(Query filter) {
        List<Integer> ids = new ArrayList<>();
        int total;
        do {
            ApiResponse page = anon().catalog().genreAlbums(catalog().genreId(), filter.and("limit", 100, "offset", ids.size())).ok();
            total = page.intPath("total");
            List<Integer> batch = page.ids("items.album_id");
            ids.addAll(batch);
            if (batch.isEmpty()) {
                break;
            }
        } while (ids.size() < total);
        return ids;
    }

    @Test @Happy @P1
    @DisplayName("T-CAT-15-H1 albums in a genre and its subgenres")
    void listsTheGenresAlbums() {
        anon().catalog().genreAlbums(catalog().genreId(), Query.none()).ok().matches(ALBUM_PAGE).paged();

        assertThat(allAlbumIds(Query.none())).contains(catalog().albumId());
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-15-H2 primary genre only: a subset")
    void primaryOnlyIsASubset() {
        int all = anon().catalog().genreAlbums(catalog().genreId(), Query.none()).ok().intPath("total");

        assertThat(anon().catalog().genreAlbums(catalog().genreId(), Query.of("primary_only", true)).ok().intPath("total"))
                .isLessThanOrEqualTo(all);
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-15-N1 unknown genre")
    void unknownGenre() {
        anon().catalog().genreAlbums(MISSING_ID, Query.none()).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-15-I1 wrong type")
    void wrongType() {
        assertAll(
                () -> anon().catalog().genreAlbums("abc", Query.none()).badRequest(),
                () -> anon().catalog().genreAlbums(catalog().genreId(), Query.of("primary_only", "maybe")).badRequest());
    }
}
