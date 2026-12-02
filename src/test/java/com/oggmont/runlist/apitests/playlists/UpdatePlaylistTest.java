package com.oggmont.runlist.apitests.playlists;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PLAYLIST_DETAIL;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.json.Json;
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

@Area.Playlists
@Feature("T-PL-03 PATCH /playlists/{id}")
@DisplayName("T-PL-03 PATCH /playlists/{id} (edit details)")
class UpdatePlaylistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PL-03-H1 rename and describe")
    void renamesAndDescribes() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        String name = "Road Trip " + data.run();

        as(data.owner()).playlists().update(playlist.id(), Json.object("name", name, "description", "Add yours!"),
                        IfMatch.of(Playlists.etag(playlist)))
                .ok().matches(PLAYLIST_DETAIL).then()
                .body("name", equalTo(name))
                .body("description", equalTo("Add yours!"));
        as(data.owner()).playlists().get(playlist.id()).ok().then().body("name", equalTo(name));
    }

    @Test @Happy @P2
    @DisplayName("T-PL-03-H2 without If-Match (D-T-02)")
    void worksWithoutIfMatch() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).playlists().update(playlist.id(), Json.object("name", "No tag " + data.run())).ok();
    }

    @Test @Happy @P2
    @DisplayName("T-PL-03-H3 null clears the description")
    void nullClearsTheDescription() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        as(data.owner()).playlists().update(playlist.id(), Json.object("description", "Something")).ok();

        as(data.owner()).playlists().update(playlist.id(), Json.object("description", null)).ok()
                .then().body("description", nullValue());
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-03-I1 visibility can't be changed")
    void refusesVisibility() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).playlists().update(playlist.id(), Json.object("visibility", "private"))
                .unprocessable("visibility_follows_favorites");
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-03-I2 too long, bad URL")
    void refusesInvalidValues() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        assertAll(
                () -> as(data.owner()).playlists().update(playlist.id(), Json.object("name", repeat('x', 121))).invalidFields("name"),
                () -> as(data.owner()).playlists().update(playlist.id(), Json.object("cover_url", "ftp://x")).invalidFields("cover_url"));
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-03-I3 malformed JSON")
    void refusesMalformedJson() {
        as(data.owner()).playlists().update(data.plPrivate().id(), Body.malformed()).badRequest();
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-03-I4 wrong type in the path")
    void wrongTypeInPath() {
        as(data.owner()).playlists().update("abc", Json.object("name", "x")).badRequest();
    }

    @Test @Precondition @P2
    @DisplayName("T-PL-03-P1 stale version: nothing changes")
    void refusesAStaleVersion() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).playlists().update(playlist.id(), Json.object("name", "Stale"), IfMatch.STALE).preconditionFailed();

        as(data.owner()).playlists().get(playlist.id()).ok().then().body("name", equalTo(playlist.name()));
    }

    @Test @Precondition @P2
    @DisplayName("T-PL-03-P3 weak tag")
    void refusesAWeakTag() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).playlists().update(playlist.id(), Json.object("name", "Weak"), IfMatch.weak(Playlists.etag(playlist)))
                .status(412);
    }

    @Test @Forbidden @P2
    @DisplayName("T-PL-03-F1 an editor can't edit details")
    void editorsCantEditDetails() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.editor()).playlists().update(playlist.id(), Json.object("name", "Mine")).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-03-N2 stranger, private")
    void hiddenFromAStranger() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.stranger()).playlists().update(playlist.id(), Json.object("name", "Mine")).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-03-N1 unknown ID")
    void unknownId() {
        as(data.owner()).playlists().update(MISSING_ID, Json.object("name", "x")).notFound();
    }

    @Test @Empty @P2
    @DisplayName("T-PL-03-E1 blank name")
    void refusesABlankName() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).playlists().update(playlist.id(), Json.object("name", "")).invalidFields("name");
    }

    @Test @Empty @P2
    @DisplayName("T-PL-03-E2 no body")
    void refusesNoBody() {
        as(data.owner()).playlists().update(data.plPrivate().id(), Body.none()).badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-PL-03-U1 no token")
    void needsAToken() {
        anon().playlists().update(data.plPublic().id(), Json.object("name", "x")).unauthorized();
    }
}
