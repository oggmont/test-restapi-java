package com.oggmont.runlist.apitests.tracks;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ENTRY_REMOVED;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.IfMatch;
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

@Area.Tracks
@Feature("T-PLT-05 DELETE /playlists/{id}/tracks/{position}")
@DisplayName("T-PLT-05 DELETE /playlists/{id}/tracks/{position} (remove one entry)")
class RemoveEntryTest extends ApiTest {

    private ApiResponse remove(TestUser caller, PlaylistRef playlist, Object position) {
        return as(caller).tracks().removeAt(playlist.id(), position, IfMatch.of(Playlists.etag(playlist)));
    }

    @Test @Happy @P1
    @DisplayName("T-PLT-05-H1 remove the first entry: the rest move up")
    void removesTheFirstEntry() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        String etag = Playlists.etag(playlist);

        ApiResponse removed = as(data.owner()).tracks().removeAt(playlist.id(), 1, IfMatch.of(etag)).ok().matches(ENTRY_REMOVED);

        assertThat(removed.intPath("removed.position")).isEqualTo(1);
        assertThat(removed.intPath("removed.track_id")).isEqualTo(catalog().t1());
        assertThat(removed.etag()).isNotEqualTo(etag);
        assertThat(Playlists.trackOrder(playlist)).containsExactly(catalog().t2(), catalog().t3());
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-05-H2 an editor removes")
    void anEditorRemoves() {
        remove(data.editor(), fresh.sharedPlaylist(), 3).ok();
    }

    @Test @Precondition @P2
    @DisplayName("T-PLT-05-P2 no If-Match")
    void needsIfMatch() {
        as(data.owner()).tracks().removeAt(fresh.sharedPlaylist().id(), 1, IfMatch.NONE).preconditionRequired();
    }

    @Test @Precondition @P2
    @DisplayName("T-PLT-05-P1 stale version")
    void refusesAStaleVersion() {
        as(data.owner()).tracks().removeAt(fresh.sharedPlaylist().id(), 1, IfMatch.STALE).preconditionFailed();
    }

    @Test @Forbidden @P2
    @DisplayName("T-PLT-05-F1 a viewer can't remove")
    void viewersCantRemove() {
        remove(data.viewer(), fresh.sharedPlaylist(), 1).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-05-N2 stranger, private")
    void hiddenFromAStranger() {
        remove(data.stranger(), fresh.sharedPlaylist(), 1).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-05-N1 no entry at that position")
    void noEntryThere() {
        remove(data.owner(), fresh.sharedPlaylist(), 9).notFound();
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-05-N1b unknown playlist")
    void unknownPlaylist() {
        as(data.owner()).tracks().removeAt(MISSING_ID, 1, IfMatch.of("\"1\"")).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-05-I1 wrong type")
    void wrongType() {
        remove(data.owner(), fresh.sharedPlaylist(), "abc").badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-PLT-05-U1 no token")
    void needsAToken() {
        anon().tracks().removeAt(data.plPublic().id(), 1, IfMatch.of("\"1\"")).unauthorized();
    }
}
