package com.oggmont.runlist.apitests.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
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

/**
 * Needs a song the tests own (Q-T-07): a track added to a test album without {@code song_id}. When
 * the API doesn't create a song for it, the happy path would change seed data, so it's skipped.
 */
@Feature("T-ADM-06 POST /admin/songs/{id}/credits")
@DisplayName("T-ADM-06 POST /admin/songs/{id}/credits")
class AddCreditsTest extends AdminTest {

    private static Map<String, Object> credits(Object... credits) {
        return Json.object("credits", List.of(credits));
    }

    private Map<String, Object> writer() {
        return Json.object("person_id", catalog().personId(), "role", "writer");
    }

    /** A song created with a track of a test album, or the test is skipped (Q-T-07). */
    private int ownSong() {
        int albumId = newAlbum().intPath("album_id");
        ApiResponse added = as(admin()).admin().addAlbumTracks(albumId,
                Json.object("tracks", List.of(Json.object("name", "Track " + unique(), "track_number", 1, "milliseconds", 180_000))));
        Object songId = added.path("items[0].song_id");
        assumeTrue(songId instanceof Number, "Q-T-07: a new track gets no song, so there is no song the tests own");
        return ((Number) songId).intValue();
    }

    @Test @Happy @P1
    @DisplayName("T-ADM-06-H1 add a credit: the recordings' composer follows")
    void addsACredit() {
        int songId = ownSong();

        ApiResponse song = as(admin()).admin().addCredits(songId, credits(writer())).created();

        assertThat(song.list("credits.person_id", Integer.class)).contains(catalog().personId());
        assertThat(anon().catalog().recordings(songId).ok().string("items[0].name")).isNotBlank();
    }

    @Test @Conflict @P2
    @DisplayName("T-ADM-06-C1 duplicate credit: 409 or 422 duplicate_credit")
    void duplicateCredit() {
        int songId = ownSong();
        as(admin()).admin().addCredits(songId, credits(writer())).created();

        assertThat(as(admin()).admin().addCredits(songId, credits(writer())).status()).isIn(409, 422);
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-06-I1 unknown person or role")
    void unknownPersonOrRole() {
        assertAll(
                () -> as(admin()).admin().addCredits(catalog().songId(),
                        credits(Json.object("person_id", MISSING_ID, "role", "writer"))).status(422),
                () -> as(admin()).admin().addCredits(catalog().songId(),
                        credits(Json.object("person_id", catalog().personId(), "role", "bogus"))).status(422));
    }

    @Test @NotFound @P2
    @DisplayName("T-ADM-06-N1 unknown song")
    void unknownSong() {
        as(admin()).admin().addCredits(MISSING_ID, credits(writer())).status(404);
    }

    @Test @Empty @P2
    @DisplayName("T-ADM-06-E1 empty list")
    void emptyList() {
        as(admin()).admin().addCredits(catalog().songId(), credits()).status(422);
    }

    @Test @Forbidden @P2
    @DisplayName("T-ADM-06-F1 a listener")
    void listenersCantWrite() {
        as(data.stranger()).admin().addCredits(catalog().songId(), credits(writer())).forbidden();
    }

    @Test @Unauth @P2
    @DisplayName("T-ADM-06-U1 no token")
    void needsAToken() {
        anon().admin().addCredits(catalog().songId(), credits(writer())).unauthorized();
    }
}
