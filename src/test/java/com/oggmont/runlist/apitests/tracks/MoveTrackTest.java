package com.oggmont.runlist.apitests.tracks;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.TRACK_MOVED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.Move;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Each case gets its own {@code pl_fresh} with {t1}…{t5}. */
@Area.Tracks
@Feature("T-PLT-04 POST /playlists/{id}/tracks/move")
@DisplayName("T-PLT-04 POST /playlists/{id}/tracks/move (reorder)")
class MoveTrackTest extends ApiTest {

    private PlaylistRef fiveTracks() {
        return fresh.sharedPlaylist(catalog().tracks());
    }

    private ApiResponse move(TestUser caller, PlaylistRef playlist, Object body) {
        return as(caller).tracks().move(playlist.id(), body, IfMatch.of(Playlists.etag(playlist)));
    }

    @Test @Happy @P1
    @DisplayName("T-PLT-04-H1 move up")
    void movesUp() {
        PlaylistRef playlist = fiveTracks();
        String etag = Playlists.etag(playlist);

        ApiResponse moved = as(data.owner()).tracks().move(playlist.id(), new Move(5, 2), IfMatch.of(etag))
                .ok().matches(TRACK_MOVED);

        assertThat(moved.etag()).isNotEqualTo(etag);
        assertThat(Playlists.trackOrder(playlist))
                .containsExactly(catalog().t1(), catalog().t5(), catalog().t2(), catalog().t3(), catalog().t4());
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-04-H2 move down")
    void movesDown() {
        PlaylistRef playlist = fiveTracks();

        move(data.owner(), playlist, new Move(1, 3)).ok();

        assertThat(Playlists.trackOrder(playlist))
                .containsExactly(catalog().t2(), catalog().t3(), catalog().t1(), catalog().t4(), catalog().t5());
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-04-H3 an editor moves")
    void anEditorMoves() {
        move(data.editor(), fiveTracks(), new Move(2, 4)).ok();
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-04-H4 the same position changes nothing")
    void samePosition() {
        PlaylistRef playlist = fiveTracks();

        move(data.owner(), playlist, new Move(2, 2)).ok();

        assertThat(Playlists.trackOrder(playlist)).containsExactlyElementsOf(catalog().tracks());
    }

    @Test @Precondition @P2
    @DisplayName("T-PLT-04-P2 no If-Match")
    void needsIfMatch() {
        as(data.owner()).tracks().move(fiveTracks().id(), new Move(1, 2), IfMatch.NONE).preconditionRequired();
    }

    @Test @Precondition @P2
    @DisplayName("T-PLT-04-P1 stale version")
    void refusesAStaleVersion() {
        as(data.owner()).tracks().move(fiveTracks().id(), new Move(1, 2), IfMatch.STALE).preconditionFailed();
    }

    @Test @Forbidden @P2
    @DisplayName("T-PLT-04-F1 a viewer can't move")
    void viewersCantMove() {
        move(data.viewer(), fiveTracks(), new Move(1, 2)).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-04-N2 stranger, private")
    void hiddenFromAStranger() {
        move(data.stranger(), fiveTracks(), new Move(1, 2)).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-04-N1 unknown playlist")
    void unknownPlaylist() {
        as(data.owner()).tracks().move(MISSING_ID, new Move(1, 2), IfMatch.of("\"1\"")).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-04-I1 no entry at from")
    void noEntryAtFrom() {
        assertThat(move(data.owner(), fiveTracks(), new Move(9, 1)).unprocessable("invalid_position").errorFields())
                .contains("from");
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-04-I2 to out of range")
    void toOutOfRange() {
        assertThat(move(data.owner(), fiveTracks(), new Move(1, 9)).unprocessable("invalid_position").errorFields())
                .contains("to");
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-04-I3 not positive")
    void notPositive() {
        move(data.owner(), fiveTracks(), new Move(0, 1)).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-04-I4 wrong type, malformed JSON")
    void wrongTypeOrMalformed() {
        PlaylistRef playlist = fiveTracks();
        assertAll(
                () -> move(data.owner(), playlist, Json.object("from", "x", "to", 1)).badRequest(),
                () -> move(data.owner(), playlist, Body.malformed()).badRequest());
    }

    @Test @Empty @P2
    @DisplayName("T-PLT-04-E1 empty object")
    void emptyObject() {
        move(data.owner(), fiveTracks(), Json.object()).invalidFields("from", "to");
    }

    @Test @Empty @P2
    @DisplayName("T-PLT-04-E2 no body")
    void noBody() {
        move(data.owner(), fiveTracks(), Body.none()).badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-PLT-04-U1 no token")
    void needsAToken() {
        anon().tracks().move(data.plPublic().id(), new Move(1, 2), IfMatch.of("\"1\"")).unauthorized();
    }
}
