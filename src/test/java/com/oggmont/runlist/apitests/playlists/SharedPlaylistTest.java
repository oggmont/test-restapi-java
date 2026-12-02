package com.oggmont.runlist.apitests.playlists;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PLAYLIST_DETAIL;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Playlists
@Feature("T-PL-06 GET /playlists/shared/{share_token}")
@DisplayName("T-PL-06 GET /playlists/shared/{share_token}")
class SharedPlaylistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PL-06-H1 open by share link: the playlist without share_token")
    void opensByShareLink() {
        ApiResponse byId = anon().playlists().get(data.plPublic().id()).ok();

        anon().playlists().shared(data.plPublic().shareToken()).ok().matches(PLAYLIST_DETAIL).then()
                .body("playlist_id", equalTo(data.plPublic().id()))
                .body("name", equalTo(byId.string("name")))
                .body("owner.username", equalTo(data.owner().username()))
                .body("track_count", equalTo(byId.intPath("track_count")))
                .body("$", not(hasKey("share_token")));
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-06-N1 a private playlist's link is refused (PL-17)")
    void refusesAPrivatePlaylist() {
        anon().playlists().shared(data.plPrivate().shareToken()).status(404);
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-06-N1b unknown token")
    void unknownToken() {
        anon().playlists().shared(UUID.randomUUID()).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-06-I1 malformed token (PL-16)")
    void malformedToken() {
        anon().playlists().shared("abc").status(404);
    }
}
