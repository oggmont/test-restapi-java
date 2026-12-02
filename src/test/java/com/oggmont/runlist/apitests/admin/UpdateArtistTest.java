package com.oggmont.runlist.apitests.admin;

import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("T-ADM-02 PATCH /admin/artists/{id}")
@DisplayName("T-ADM-02 PATCH /admin/artists/{id}")
class UpdateArtistTest extends AdminTest {

    @Test @Happy @P1
    @DisplayName("T-ADM-02-H1 rename keeps the slug")
    void renameKeepsTheSlug() {
        ApiResponse artist = newArtist();

        as(admin()).admin().updateArtist(artist.intPath("artist_id"), Json.object("name", "Renamed " + unique())).ok()
                .then().body("slug", equalTo(artist.string("slug")));
    }

    @Test @Happy @P2
    @DisplayName("T-ADM-02-H2 slug: null regenerates it from the name")
    void nullSlugRegenerates() {
        int id = newArtist().intPath("artist_id");
        String unique = unique();
        as(admin()).admin().updateArtist(id, Json.object("name", "Renamed " + unique)).ok();

        as(admin()).admin().updateArtist(id, Json.object("slug", null)).ok()
                .then().body("slug", equalTo("renamed-" + unique));
    }

    @Test @NotFound @P2
    @DisplayName("T-ADM-02-N1 unknown artist")
    void unknownArtist() {
        as(admin()).admin().updateArtist(MISSING_ID, Json.object("name", "X")).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-02-I1 blank name, bad slug")
    void blankNameOrBadSlug() {
        int id = newArtist().intPath("artist_id");
        assertAll(
                () -> as(admin()).admin().updateArtist(id, Json.object("name", "")).status(422),
                () -> as(admin()).admin().updateArtist(id, Json.object("slug", "Bad Slug")).status(422));
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-02-I2 wrong type")
    void wrongType() {
        as(admin()).admin().updateArtist("abc", Json.object("name", "X")).badRequest();
    }

    @Test @Empty @P2
    @DisplayName("T-ADM-02-E1 no body")
    void noBody() {
        as(admin()).admin().updateArtist(MISSING_ID, Body.none()).badRequest();
    }

    @Test @Forbidden @P2
    @DisplayName("T-ADM-02-F1 a listener")
    void listenersCantWrite() {
        as(data.stranger()).admin().updateArtist(1, Json.object("name", "X")).forbidden();
    }

    @Test @Unauth @P2
    @DisplayName("T-ADM-02-U1 no token")
    void needsAToken() {
        anon().admin().updateArtist(1, Json.object("name", "X")).unauthorized();
    }
}
