package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.TRACK_DETAIL;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-10 GET /tracks/{id}")
@DisplayName("T-CAT-10 GET /tracks/{id}")
class TrackTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-10-H1 track details")
    void showsTheTrack() {
        anon().catalog().track(catalog().t2()).ok().matches(TRACK_DETAIL).then()
                .body("name", equalTo("Something"))
                .body("song.song_id", equalTo(catalog().songId()))
                .body("album.title", equalTo("Abbey Road"))
                .body("artist.slug", equalTo(Catalog.BAND))
                .body("composer", containsString("George Harrison"));
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-10-N1 unknown track")
    void unknownTrack() {
        anon().catalog().track(MISSING_ID).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-10-I1 wrong type")
    void wrongType() {
        anon().catalog().track("abc").badRequest();
    }
}
