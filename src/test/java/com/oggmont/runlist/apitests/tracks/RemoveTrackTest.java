package com.oggmont.runlist.apitests.tracks;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.TRACK_REMOVED;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Precondition;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Each case gets its own {@code pl_fresh} holding {t1}, {t2}, {t1}, {t3}. */
@Area.Tracks
@Feature("T-PLT-06 DELETE /playlists/{id}/tracks?track_id=")
@DisplayName("T-PLT-06 DELETE /playlists/{id}/tracks?track_id= (remove every occurrence)")
class RemoveTrackTest extends ApiTest {

    private PlaylistRef withDuplicate() {
        return fresh.sharedPlaylist(List.of(catalog().t1(), catalog().t2(), catalog().t1(), catalog().t3()));
    }

    private ApiResponse remove(TestUser caller, PlaylistRef playlist, Object trackId) {
        return as(caller).tracks().removeTrack(playlist.id(), Query.of("track_id", trackId), IfMatch.of(Playlists.etag(playlist)));
    }

    @Test @Happy @P1
    @DisplayName("T-PLT-06-H1 remove both occurrences")
    void removesEveryOccurrence() {
        PlaylistRef playlist = withDuplicate();

        ApiResponse removed = remove(data.owner(), playlist, catalog().t1()).ok().matches(TRACK_REMOVED);

        assertThat(removed.intPath("removed")).isEqualTo(2);
        assertThat(Playlists.trackOrder(playlist)).containsExactly(catalog().t2(), catalog().t3());
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-06-H2 a track that isn't in the playlist (Q-T-03)")
    void removesNothing() {
        assertThat(remove(data.owner(), withDuplicate(), catalog().t5()).ok().intPath("removed")).isZero();
    }

    @Test @Precondition @P2
    @DisplayName("T-PLT-06-P2 no If-Match")
    void needsIfMatch() {
        as(data.owner()).tracks().removeTrack(withDuplicate().id(), Query.of("track_id", catalog().t1()), IfMatch.NONE)
                .preconditionRequired();
    }

    @Test @Precondition @P2
    @DisplayName("T-PLT-06-P1 stale version")
    void refusesAStaleVersion() {
        as(data.owner()).tracks().removeTrack(withDuplicate().id(), Query.of("track_id", catalog().t1()), IfMatch.STALE)
                .preconditionFailed();
    }

    @Test @Forbidden @P2
    @DisplayName("T-PLT-06-F1 a viewer can't remove")
    void viewersCantRemove() {
        remove(data.viewer(), withDuplicate(), catalog().t1()).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-06-N2 stranger, private")
    void hiddenFromAStranger() {
        remove(data.stranger(), withDuplicate(), catalog().t1()).hidden();
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-06-I1 wrong type")
    void wrongType() {
        remove(data.owner(), withDuplicate(), "abc").badRequest();
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-06-I2 not positive")
    void notPositive() {
        remove(data.owner(), withDuplicate(), 0).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-PLT-06-E1 empty parameter")
    void emptyParameter() {
        remove(data.owner(), withDuplicate(), "").badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-PLT-06-U1 no token")
    void needsAToken() {
        anon().tracks().removeTrack(data.plPublic().id(), Query.of("track_id", 1), IfMatch.of("\"1\"")).unauthorized();
    }
}
