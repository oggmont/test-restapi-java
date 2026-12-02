package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ARTIST_DETAIL;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;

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
@Feature("T-CAT-02 GET /artists/{slug}")
@DisplayName("T-CAT-02 GET /artists/{slug}")
class ArtistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-02-H1 artist page")
    void showsTheArtist() {
        anon().catalog().artist(Catalog.BAND).ok().matches(ARTIST_DETAIL).then()
                .body("name", equalTo("The Beatles"))
                .body("artist_type", equalTo("group"))
                .body("country_code", equalTo("GB"))
                .body("formed_year", equalTo(1960))
                .body("disbanded_year", equalTo(1970))
                .body("album_count", instanceOf(Integer.class))
                .body("track_count", instanceOf(Integer.class))
                .body("follower_count", instanceOf(Integer.class))
                .body("$", not(hasKey("is_followed_by_me")));
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-02-H2 with a token")
    void withAToken() {
        as(fresh.user()).catalog().artist(Catalog.BAND).ok().then().body("is_followed_by_me", equalTo(false));
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-02-N1 unknown slug")
    void unknownSlug() {
        anon().catalog().artist(data.missing()).notFound();
    }
}
