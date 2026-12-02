package com.oggmont.runlist.apitests.playlists;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PLAYLIST_DETAIL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.NewPlaylist;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.Limit;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.P3;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Playlists
@Feature("T-PL-08 POST /playlists/{id}/copy")
@DisplayName("T-PL-08 POST /playlists/{id}/copy")
class CopyPlaylistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PL-08-H1 copy a public playlist: private, same tracks in the same order")
    void copiesAPublicPlaylist() {
        ApiResponse copy = fresh.copyPlaylist(data.stranger(), data.plPublic().id(), null).created().matches(PLAYLIST_DETAIL);

        int id = copy.intPath("playlist_id");
        assertThat(id).isNotEqualTo(data.plPublic().id());
        assertThat(copy.location()).isEqualTo("/api/v1/playlists/" + id);
        copy.then()
                .body("name", equalTo(data.plPublic().name()))
                .body("owner.username", equalTo(data.stranger().username()))
                .body("visibility", equalTo("private"));
        assertThat(as(data.stranger()).tracks().list(id).ok().ids("items.track.track_id"))
                .containsExactlyElementsOf(catalog().firstThree());
    }

    @Test @Happy @P2
    @DisplayName("T-PL-08-H2 copy with a new name")
    void copiesWithANewName() {
        fresh.copyPlaylist(data.stranger(), data.plPublic().id(), Json.object("name", "My copy " + data.run()))
                .created().then().body("name", equalTo("My copy " + data.run()));
    }

    @Test @Happy @P2
    @DisplayName("T-PL-08-H3 the owner copies their own private playlist")
    void copiesOwnPrivatePlaylist() {
        fresh.copyPlaylist(data.owner(), data.plPrivate().id(), null).created();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-08-N2 someone else's private playlist")
    void hiddenFromAStranger() {
        fresh.copyPlaylist(data.stranger(), data.plPrivate().id(), null).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-08-N1 unknown ID")
    void unknownId() {
        fresh.copyPlaylist(data.stranger(), MISSING_ID, null).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-08-I1 name too long")
    void refusesALongName() {
        fresh.copyPlaylist(data.stranger(), data.plPublic().id(), Json.object("name", repeat('x', 121))).invalidFields("name");
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-08-I2 malformed JSON")
    void refusesMalformedJson() {
        fresh.copyPlaylist(data.stranger(), data.plPublic().id(), Body.malformed()).badRequest();
    }

    @Test @Limit @P3
    @DisplayName("T-PL-08-L1 the caller already owns 20")
    void refusesA21stPlaylist() {
        TestUser user = fresh.user();
        for (int i = 1; i <= 20; i++) {
            as(user).playlists().create(NewPlaylist.named("Mine " + i)).created();
        }

        as(user).playlists().copy(data.plPublic().id()).unprocessable("playlist_limit_reached");
    }

    @Test @Limit @P3
    @Disabled("Q-T-06: no public playlist over 20 tracks exists to copy; the case can't be reached")
    @DisplayName("T-PL-08-L2 a source over 20 tracks")
    void refusesASourceOver20Tracks() {
    }

    @Test @Empty @P2
    @DisplayName("T-PL-08-E1 empty name")
    void refusesAnEmptyName() {
        fresh.copyPlaylist(data.stranger(), data.plPublic().id(), Json.object("name", "")).invalidFields("name");
    }

    @Test @Unauth @P2
    @DisplayName("T-PL-08-U1 no token")
    void needsAToken() {
        anon().playlists().copy(data.plPublic().id()).unauthorized();
    }
}
