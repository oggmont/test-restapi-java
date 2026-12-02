package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ALBUM_DETAIL;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.notNullValue;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-05 GET /artists/{slug}/albums/{album_slug}")
@DisplayName("T-CAT-05 GET /artists/{slug}/albums/{album_slug}")
class ArtistAlbumTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-05-H1 album by URL")
    void findsTheAlbumBySlugs() {
        anon().catalog().artistAlbum(Catalog.BAND, Catalog.ALBUM_SLUG).ok().matches(ALBUM_DETAIL).then()
                .body("album_id", equalTo(catalog().albumId()))
                .body("title", equalTo("Abbey Road"))
                .body("release_date", equalTo("1969-09-26"))
                .body("album_type", equalTo("studio"))
                .body("label.name", equalTo("Apple"))
                .body("artist.slug", equalTo(Catalog.BAND))
                .body("artists", notNullValue())
                .body("genres", notNullValue())
                .body("track_count", instanceOf(Integer.class));
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-05-N1 unknown album slug")
    void unknownAlbum() {
        anon().catalog().artistAlbum(Catalog.BAND, data.missing()).status(404);
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-05-N1b an album of another artist")
    void albumOfAnotherArtist() {
        anon().catalog().artistAlbum(Catalog.BAND2, Catalog.ALBUM_SLUG).status(404);
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-05-N1c unknown artist")
    void unknownArtist() {
        anon().catalog().artistAlbum(data.missing(), Catalog.ALBUM_SLUG).status(404);
    }
}
