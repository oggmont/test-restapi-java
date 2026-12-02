package com.oggmont.runlist.apitests.playlists;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PLAYLIST_DETAIL;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Playlists
@Feature("T-PL-02 GET /playlists/{id}")
@DisplayName("T-PL-02 GET /playlists/{id}")
class GetPlaylistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PL-02-H1 a public playlist, anon")
    void showsAPublicPlaylist() {
        anon().playlists().get(data.plPublic().id()).ok().matches(PLAYLIST_DETAIL).then()
                .header("ETag", notNullValue())
                .body("visibility", equalTo("public"))
                .body("$", not(hasKey("my_access")))
                .body("$", not(hasKey("share_token")));
    }

    @Test @Happy @P2
    @DisplayName("T-PL-02-H2 the owner sees the share token")
    void theOwnerSeesTheShareToken() {
        as(data.owner()).playlists().get(data.plPrivate().id()).ok().then()
                .body("share_token", equalTo(data.plPrivate().shareToken()))
                .body("my_access.can_view", equalTo(true))
                .body("my_access.can_edit", equalTo(true))
                .body("my_access.is_following", equalTo(false));
    }

    @Test @Happy @P2
    @DisplayName("T-PL-02-H3 a viewer opens a private playlist")
    void aViewerOpensIt() {
        as(data.viewer()).playlists().get(data.plShared().id()).ok().then()
                .body("my_access.can_edit", equalTo(false))
                .body("$", not(hasKey("share_token")));
    }

    @Test @Happy @P2
    @DisplayName("T-PL-02-H4 an editor can edit")
    void anEditorCanEdit() {
        as(data.editor()).playlists().get(data.plShared().id()).ok().then()
                .body("my_access.can_edit", equalTo(true))
                .body("$", not(hasKey("share_token")));
    }

    @Test @Happy @P2
    @DisplayName("T-PL-02-H5 is_following")
    void tellsWhetherTheCallerFollows() {
        as(data.owner()).playlists().get(data.plPublic().id()).ok().then().body("my_access.is_following", equalTo(true));
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-02-N2 private, anon: 404, not 403")
    void hidesAPrivatePlaylistFromAnon() {
        anon().playlists().get(data.plPrivate().id()).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-02-N2b private, stranger")
    void hidesAPrivatePlaylistFromAStranger() {
        as(data.stranger()).playlists().get(data.plPrivate().id()).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-02-N1 unknown ID")
    void unknownId() {
        anon().playlists().get(MISSING_ID).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-02-I1 wrong type")
    void wrongType() {
        anon().playlists().get("abc").badRequest();
    }
}
