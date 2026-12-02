package com.oggmont.runlist.apitests.tracks;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.TRACKS_ADDED;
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
import com.oggmont.runlist.apitests.support.model.AddTracks;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.Limit;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.P3;
import com.oggmont.runlist.apitests.support.tags.Precondition;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Each case gets its own {@code pl_fresh}: owner's, editor as editor, viewer as viewer, {t1} {t2} {t3} (§9.5). */
@Area.Tracks
@Feature("T-PLT-03 POST /playlists/{id}/tracks")
@DisplayName("T-PLT-03 POST /playlists/{id}/tracks (add)")
class AddTracksTest extends ApiTest {

    private ApiResponse add(TestUser caller, PlaylistRef playlist, Object body) {
        return as(caller).tracks().add(playlist.id(), body, IfMatch.of(Playlists.etag(playlist)));
    }

    @Test @Happy @P1
    @DisplayName("T-PLT-03-H1 append")
    void appends() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        String etag = Playlists.etag(playlist);

        ApiResponse added = as(data.owner()).tracks().add(playlist.id(), AddTracks.append(catalog().t4()), IfMatch.of(etag))
                .created().matches(TRACKS_ADDED);

        assertThat(added.etag()).isNotEqualTo(etag);
        assertThat(added.intPath("added[0].position")).isEqualTo(4);
        assertThat(added.intPath("added[0].track_id")).isEqualTo(catalog().t4());
        assertThat(added.string("added[0].added_by")).isEqualTo(data.owner().username());
        assertThat(Playlists.trackOrder(playlist)).containsExactly(catalog().t1(), catalog().t2(), catalog().t3(), catalog().t4());
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-03-H2 insert at a position")
    void insertsAtAPosition() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        add(data.owner(), playlist, AddTracks.append(catalog().t4(), catalog().t5()).at(2)).created();

        assertThat(Playlists.trackOrder(playlist))
                .containsExactly(catalog().t1(), catalog().t4(), catalog().t5(), catalog().t2(), catalog().t3());
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-03-H3 an editor adds")
    void anEditorAdds() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        assertThat(add(data.editor(), playlist, AddTracks.append(catalog().t4())).created().string("added[0].added_by"))
                .isEqualTo(data.editor().username());
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-03-H4 the same track twice (PLT-01)")
    void addsADuplicate() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        add(data.owner(), playlist, AddTracks.append(catalog().t1())).created();

        assertThat(Playlists.trackOrder(playlist)).containsExactly(catalog().t1(), catalog().t2(), catalog().t3(), catalog().t1());
    }

    @Test @Precondition @P2
    @DisplayName("T-PLT-03-P2 no If-Match")
    void needsIfMatch() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).tracks().add(playlist.id(), AddTracks.append(catalog().t4()), IfMatch.NONE).preconditionRequired();
    }

    @Test @Precondition @P2
    @DisplayName("T-PLT-03-P1 stale version: nothing added")
    void refusesAStaleVersion() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).tracks().add(playlist.id(), AddTracks.append(catalog().t4()), IfMatch.STALE).preconditionFailed();

        assertThat(Playlists.trackOrder(playlist)).hasSize(3);
    }

    @Test @Precondition @P2
    @DisplayName("T-PLT-03-P3 weak tag")
    void refusesAWeakTag() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).tracks().add(playlist.id(), AddTracks.append(catalog().t4()), IfMatch.weak(Playlists.etag(playlist)))
                .status(412);
    }

    @Test @Forbidden @P2
    @DisplayName("T-PLT-03-F1 a viewer can't add")
    void viewersCantAdd() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        add(data.viewer(), playlist, AddTracks.append(catalog().t4())).forbidden();
    }

    @Test @Forbidden @P2
    @DisplayName("T-PLT-03-F1b stranger, public playlist")
    void strangersCantAddToAPublicPlaylist() {
        PlaylistRef playlist = fresh.publicPlaylist(data.owner());

        add(data.stranger(), playlist, AddTracks.append(catalog().t4())).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-03-N2 stranger, private playlist")
    void hiddenFromAStranger() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        add(data.stranger(), playlist, AddTracks.append(catalog().t4())).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-03-N1 unknown playlist")
    void unknownPlaylist() {
        as(data.owner()).tracks().add(MISSING_ID, AddTracks.append(catalog().t4()), IfMatch.of("\"1\"")).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-03-I1 unknown track")
    void unknownTrack() {
        add(data.owner(), fresh.sharedPlaylist(), AddTracks.append(MISSING_ID)).unprocessable("unknown_track");
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-03-I2 position past the end")
    void positionPastTheEnd() {
        add(data.owner(), fresh.sharedPlaylist(), AddTracks.append(catalog().t4()).at(5)).unprocessable("invalid_position");
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-03-I3 not positive")
    void notPositive() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        assertAll(
                () -> add(data.owner(), playlist, AddTracks.append(0)).status(422),
                () -> add(data.owner(), playlist, AddTracks.append(catalog().t4()).at(0)).status(422));
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-03-I4 wrong type")
    void wrongType() {
        add(data.owner(), fresh.sharedPlaylist(), Json.object("track_ids", "abc")).badRequest();
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-03-I5 malformed JSON")
    void malformedJson() {
        add(data.owner(), fresh.sharedPlaylist(), Body.malformed()).badRequest();
    }

    @Test @Limit @P3
    @DisplayName("T-PLT-03-L1 the playlist would pass 20: nothing changes")
    void refusesThe21stTrack() {
        PlaylistRef playlist = fresh.playlist(data.owner(), catalog().many(20));
        String etag = Playlists.etag(playlist);

        ApiResponse full = as(data.owner()).tracks().add(playlist.id(), AddTracks.append(catalog().t1()), IfMatch.of(etag))
                .unprocessable("playlist_full");

        assertThat(full.errorFields()).first().isEqualTo("track_ids");
        assertThat(Playlists.etag(playlist)).isEqualTo(etag);
    }

    @Test @Limit @P3
    @DisplayName("T-PLT-03-L2 partly fits: nothing is added")
    void addsNothingWhenOnlyPartFits() {
        PlaylistRef playlist = fresh.playlist(data.owner(), catalog().many(18));

        add(data.owner(), playlist, AddTracks.append(catalog().t1(), catalog().t2(), catalog().t3())).unprocessable("playlist_full");

        assertThat(Playlists.trackOrder(playlist)).hasSize(18);
    }

    @Test @Limit @P3
    @DisplayName("T-PLT-03-L3 more than 20 in one request")
    void refusesMoreThan20InOneRequest() {
        add(data.owner(), fresh.sharedPlaylist(), AddTracks.append(catalog().many(21))).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-PLT-03-E1 empty object")
    void emptyObject() {
        add(data.owner(), fresh.sharedPlaylist(), Json.object()).invalidFields("track_ids");
    }

    @Test @Empty @P2
    @DisplayName("T-PLT-03-E2 empty list")
    void emptyList() {
        add(data.owner(), fresh.sharedPlaylist(), AddTracks.append(List.of())).invalidFields("track_ids");
    }

    @Test @Empty @P2
    @DisplayName("T-PLT-03-E3 no body")
    void noBody() {
        add(data.owner(), fresh.sharedPlaylist(), Body.none()).badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-PLT-03-U1 no token")
    void needsAToken() {
        anon().tracks().add(data.plPublic().id(), AddTracks.append(catalog().t4()), IfMatch.of("\"1\"")).unauthorized();
    }
}
