package com.oggmont.runlist.apitests.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.tags.Conflict;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("T-ADM-04 POST /admin/albums/{id}/tracks")
@DisplayName("T-ADM-04 POST /admin/albums/{id}/tracks")
class AddAlbumTracksTest extends AdminTest {

    private static Map<String, Object> tracks(Map<String, Object> track) {
        return Json.object("tracks", List.of(track));
    }

    private Map<String, Object> track(int number) {
        return Json.object("name", "Track " + unique(), "track_number", number, "milliseconds", 180_000);
    }

    @Test @Happy @P1
    @DisplayName("T-ADM-04-H1 add tracks")
    void addsTracks() {
        int albumId = newAlbum().intPath("album_id");

        ApiResponse added = as(admin()).admin().addAlbumTracks(albumId, tracks(track(1))).created();

        int trackId = added.intPath("items[0].track_id");
        assertThat(anon().catalog().albumTracks(albumId).ok().ids("items.track_id")).contains(trackId);
    }

    @Test @Conflict @P2
    @DisplayName("T-ADM-04-C1 track number taken: 409 or 422 track_number_taken")
    void trackNumberTaken() {
        int albumId = newAlbum().intPath("album_id");
        as(admin()).admin().addAlbumTracks(albumId, tracks(track(1))).created();

        ApiResponse again = as(admin()).admin().addAlbumTracks(albumId, tracks(track(1)));

        assertThat(again.status()).isIn(409, 422);
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-04-I1 bad values")
    void badValues() {
        int albumId = newAlbum().intPath("album_id");
        Map<String, Object> zero = track(1);
        zero.put("milliseconds", 0);
        Map<String, Object> isrc = track(2);
        isrc.put("isrc", "bad");
        assertAll(
                () -> assertThat(as(admin()).admin().addAlbumTracks(albumId, tracks(zero)).status(422).errorFields())
                        .anyMatch(f -> f.contains("milliseconds")),
                () -> assertThat(as(admin()).admin().addAlbumTracks(albumId, tracks(isrc)).status(422).errorFields())
                        .anyMatch(f -> f.contains("isrc")));
    }

    @Test @NotFound @P2
    @DisplayName("T-ADM-04-N1 unknown album")
    void unknownAlbum() {
        as(admin()).admin().addAlbumTracks(MISSING_ID, tracks(track(1))).status(404);
    }

    @Test @Empty @P2
    @DisplayName("T-ADM-04-E1 empty list")
    void emptyList() {
        as(admin()).admin().addAlbumTracks(MISSING_ID, Json.object("tracks", List.of())).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-ADM-04-E2 no body")
    void noBody() {
        as(admin()).admin().addAlbumTracks(MISSING_ID, Body.none()).badRequest();
    }

    @Test @Forbidden @P2
    @DisplayName("T-ADM-04-F1 a listener")
    void listenersCantWrite() {
        as(data.stranger()).admin().addAlbumTracks(catalog().albumId(), tracks(track(99))).forbidden();
    }

    @Test @Unauth @P2
    @DisplayName("T-ADM-04-U1 no token")
    void needsAToken() {
        anon().admin().addAlbumTracks(catalog().albumId(), tracks(track(99))).unauthorized();
    }
}
