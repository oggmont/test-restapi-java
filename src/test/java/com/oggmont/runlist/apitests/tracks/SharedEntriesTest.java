package com.oggmont.runlist.apitests.tracks;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PLAYLIST_TRACKS_PAGE;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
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

@Area.Tracks
@Feature("T-PLT-02 GET /playlists/shared/{share_token}/tracks")
@DisplayName("T-PLT-02 GET /playlists/shared/{share_token}/tracks")
class SharedEntriesTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PLT-02-H1 entries by share link: the same as by ID")
    void listsEntriesByShareLink() {
        ApiResponse byId = anon().tracks().list(data.plPublic().id()).ok();

        ApiResponse byLink = anon().tracks().listShared(data.plPublic().shareToken(), Query.none()).ok()
                .matches(PLAYLIST_TRACKS_PAGE);

        assertThat(byLink.ids("items.track.track_id")).isEqualTo(byId.ids("items.track.track_id"));
        assertThat(byLink.ids("items.position")).isEqualTo(byId.ids("items.position"));
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-02-N1 a private playlist's link")
    void refusesAPrivatePlaylist() {
        anon().tracks().listShared(data.plPrivate().shareToken(), Query.none()).status(404);
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-02-N1b unknown token")
    void unknownToken() {
        anon().tracks().listShared(UUID.randomUUID(), Query.none()).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-02-I1 malformed token")
    void malformedToken() {
        anon().tracks().listShared("abc", Query.none()).status(404);
    }
}
