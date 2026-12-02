package com.oggmont.runlist.apitests.playlists;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Precondition;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Playlists
@Feature("T-PL-04 DELETE /playlists/{id}")
@DisplayName("T-PL-04 DELETE /playlists/{id}")
class DeletePlaylistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PL-04-H1 delete: gone everywhere, also from other users' favorites (D-13)")
    void deletesEverywhere() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        fresh.favorite(data.owner(), playlist);
        TestUser fan = fresh.user();
        as(fan).follows().favorite(playlist.id()).ok();

        as(data.owner()).playlists().delete(playlist.id()).noContent();

        anon().playlists().get(playlist.id()).status(404);
        assertThat(as(data.owner()).account().myPlaylists(Query.limit(100)).ok().ids("items.playlist_id"))
                .doesNotContain(playlist.id());
        assertThat(anon().users().favorites(fan.username(), Query.none()).ok().ids("items.playlist_id"))
                .doesNotContain(playlist.id());
        as(fan).account().me().ok().then().body("favorite_count", equalTo(0));
    }

    @Test @Happy @P2
    @DisplayName("T-PL-04-H2 with a current If-Match")
    void deletesWithACurrentVersion() {
        PlaylistRef playlist = fresh.playlist(data.owner());

        as(data.owner()).playlists().delete(playlist.id(), IfMatch.of(Playlists.etag(playlist))).noContent();
    }

    @Test @Precondition @P2
    @DisplayName("T-PL-04-P1 stale version: the playlist stays")
    void refusesAStaleVersion() {
        PlaylistRef playlist = fresh.playlist(data.owner());

        as(data.owner()).playlists().delete(playlist.id(), IfMatch.STALE).preconditionFailed();

        as(data.owner()).playlists().get(playlist.id()).ok();
    }

    @Test @Forbidden @P2
    @DisplayName("T-PL-04-F1 an editor can't delete")
    void editorsCantDelete() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.editor()).playlists().delete(playlist.id()).forbidden();
    }

    @Test @Forbidden @P2
    @DisplayName("T-PL-04-F1b stranger, public playlist")
    void strangersCantDeleteAPublicPlaylist() {
        PlaylistRef playlist = fresh.publicPlaylist(data.owner());

        as(data.stranger()).playlists().delete(playlist.id()).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-04-N2 stranger, private playlist")
    void hiddenFromAStranger() {
        as(data.stranger()).playlists().delete(data.plPrivate().id()).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-04-N1 unknown ID")
    void unknownId() {
        as(data.owner()).playlists().delete(MISSING_ID).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-04-I1 wrong type")
    void wrongType() {
        as(data.owner()).playlists().delete("abc").badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-PL-04-U1 no token")
    void needsAToken() {
        anon().playlists().delete(data.plPublic().id()).unauthorized();
    }
}
