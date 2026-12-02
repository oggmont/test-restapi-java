package com.oggmont.runlist.apitests.playlists;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PLAYLIST_DETAIL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;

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
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.P3;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Playlists
@Feature("T-PL-01 POST /playlists")
@DisplayName("T-PL-01 POST /playlists (create)")
class CreatePlaylistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PL-01-H1 create a private playlist with tracks")
    void createsAPrivatePlaylistWithTracks() {
        List<Integer> tracks = catalog().firstThree();

        ApiResponse created = fresh.createPlaylist(data.owner(),
                        NewPlaylist.withTracks("Sunday " + data.run(), tracks).describedAs("Coffee and vinyl."))
                .created().matches(PLAYLIST_DETAIL);

        int id = created.intPath("playlist_id");
        assertThat(created.location()).isEqualTo("/api/v1/playlists/" + id);
        created.etag();
        created.then()
                .body("visibility", equalTo("private"))
                .body("owner.username", equalTo(data.owner().username()))
                .body("track_count", equalTo(3))
                .body("follower_count", equalTo(0))
                .body("is_collaborative", equalTo(false));
        assertThat(created.string("share_token")).isNotBlank();
        assertThat(as(data.owner()).tracks().list(id).ok().ids("items.track.track_id")).containsExactlyElementsOf(tracks);
    }

    @Test @Happy @P2
    @DisplayName("T-PL-01-H2 name only")
    void createsWithANameOnly() {
        fresh.createPlaylist(data.owner(), NewPlaylist.named("Empty " + data.run())).created()
                .then().body("track_count", equalTo(0));
    }

    @Test @Happy @P2
    @DisplayName("T-PL-01-H3 an empty track list is allowed")
    void createsWithAnEmptyTrackList() {
        fresh.createPlaylist(data.owner(), NewPlaylist.withTracks("Empty " + data.run(), List.of())).created()
                .then().body("track_count", equalTo(0));
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-01-I1 visibility can't be chosen")
    void refusesVisibility() {
        fresh.createPlaylist(data.owner(), Json.object("name", "x " + data.run(), "visibility", "public"))
                .unprocessable("visibility_follows_favorites");
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-01-I2 unknown track: nothing is created")
    void refusesAnUnknownTrack() {
        TestUser user = fresh.user();

        fresh.createPlaylist(user, NewPlaylist.withTracks("x", List.of(MISSING_ID))).unprocessable("unknown_track");

        as(user).account().me().ok().then().body("owned_playlist_count", equalTo(0));
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-01-I3 track ID not positive")
    void refusesNonPositiveTrackIds() {
        assertAll(
                () -> fresh.createPlaylist(data.owner(), NewPlaylist.withTracks("x", List.of(0))).invalidFields("track_ids"),
                () -> fresh.createPlaylist(data.owner(), NewPlaylist.withTracks("x", List.of(-1))).invalidFields("track_ids"));
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-01-I4 too long or bad URL")
    void refusesTooLongValues() {
        assertAll(
                () -> fresh.createPlaylist(data.owner(), NewPlaylist.named(repeat('x', 121))).invalidFields("name"),
                () -> fresh.createPlaylist(data.owner(), Json.object("name", "x", "description", repeat('x', 2001))).invalidFields("description"),
                () -> fresh.createPlaylist(data.owner(), Json.object("name", "x", "cover_url", "ftp://x")).invalidFields("cover_url"));
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-01-I5 track_ids of the wrong type")
    void refusesAWrongType() {
        fresh.createPlaylist(data.owner(), Json.object("name", "x", "track_ids", "abc")).badRequest();
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-01-I6 malformed JSON")
    void refusesMalformedJson() {
        fresh.createPlaylist(data.owner(), Body.malformed()).badRequest();
    }

    @Test @Limit @P3
    @DisplayName("T-PL-01-L1 more than 20 tracks")
    void refusesMoreThan20Tracks() {
        fresh.createPlaylist(data.owner(), NewPlaylist.withTracks("Full " + data.run(), catalog().many(21)))
                .unprocessable("playlist_full");
    }

    @Test @Limit @P3
    @DisplayName("T-PL-01-L2 a 21st owned playlist")
    void refusesA21stPlaylist() {
        TestUser user = fresh.user();
        for (int i = 1; i <= 20; i++) {
            as(user).playlists().create(NewPlaylist.named("Mine " + i)).created();
        }

        as(user).playlists().create(NewPlaylist.named("One too many")).unprocessable("playlist_limit_reached");

        as(user).account().me().ok().then().body("owned_playlist_count", equalTo(20));
    }

    @Test @Empty @P2
    @DisplayName("T-PL-01-E1 empty object")
    void refusesAnEmptyObject() {
        fresh.createPlaylist(data.owner(), Json.object()).validationFailed("name");
    }

    @Test @Empty @P2
    @DisplayName("T-PL-01-E2 blank name")
    void refusesABlankName() {
        assertAll(
                () -> fresh.createPlaylist(data.owner(), NewPlaylist.named("")).invalidFields("name"),
                () -> fresh.createPlaylist(data.owner(), NewPlaylist.named("   ")).invalidFields("name"));
    }

    @Test @Empty @P2
    @DisplayName("T-PL-01-E3 no body")
    void refusesNoBody() {
        fresh.createPlaylist(data.owner(), Body.none()).badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-PL-01-U1 no token")
    void needsAToken() {
        anon().playlists().create(NewPlaylist.named("x")).unauthorized();
    }
}
