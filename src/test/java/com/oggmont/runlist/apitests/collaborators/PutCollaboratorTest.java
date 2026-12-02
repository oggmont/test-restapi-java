package com.oggmont.runlist.apitests.collaborators;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.COLLABORATOR;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.Role;
import com.oggmont.runlist.apitests.support.tags.Area;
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

@Area.Collaborators
@Feature("T-COL-02 PUT /playlists/{id}/collaborators/{username}")
@DisplayName("T-COL-02 PUT /playlists/{id}/collaborators/{username} (add or change role)")
class PutCollaboratorTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-COL-02-H1 add a viewer: they can open the private playlist")
    void addsAViewer() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).collaborators().put(playlist.id(), data.stranger().username(), Role.VIEWER).created().matches(COLLABORATOR);

        List<Map<String, Object>> items = as(data.owner()).collaborators().list(playlist.id()).ok().path("items");
        assertThat(items).anySatisfy(i -> assertThat(i)
                .containsEntry("username", data.stranger().username())
                .containsEntry("role", "viewer"));
        as(data.stranger()).playlists().get(playlist.id()).ok();
    }

    @Test @Happy @P2
    @DisplayName("T-COL-02-H2 change the role")
    void changesTheRole() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        as(data.owner()).collaborators().put(playlist.id(), data.stranger().username(), Role.VIEWER).created();

        as(data.owner()).collaborators().put(playlist.id(), data.stranger().username(), Role.EDITOR).ok()
                .then().body("role", equalTo("editor"));
    }

    @Test @Happy @P2
    @DisplayName("T-COL-02-H3 the same role again")
    void sameRoleAgain() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).collaborators().put(playlist.id(), data.editor().username(), Role.EDITOR).ok();
    }

    @Test @Invalid @P2
    @DisplayName("T-COL-02-I1 invalid role")
    void invalidRole() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        assertAll(
                () -> as(data.owner()).collaborators().put(playlist.id(), data.stranger().username(), new Role("owner")).status(422),
                () -> as(data.owner()).collaborators().put(playlist.id(), data.stranger().username(), new Role("admin")).status(422));
    }

    @Test @Invalid @P2
    @DisplayName("T-COL-02-I2 the owner can't be a collaborator")
    void theOwnerCantCollaborate() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).collaborators().put(playlist.id(), data.owner().username(), Role.EDITOR)
                .unprocessable("owner_as_collaborator");
    }

    @Test @Invalid @P2
    @DisplayName("T-COL-02-I3 malformed JSON")
    void malformedJson() {
        as(data.owner()).collaborators().put(fresh.sharedPlaylist().id(), data.stranger().username(), Body.malformed()).badRequest();
    }

    @Test @NotFound @P2
    @DisplayName("T-COL-02-N1 unknown user")
    void unknownUser() {
        as(data.owner()).collaborators().put(fresh.sharedPlaylist().id(), data.missing(), Role.VIEWER).notFound();
    }

    @Test @NotFound @P2
    @DisplayName("T-COL-02-N1b unknown playlist")
    void unknownPlaylist() {
        as(data.owner()).collaborators().put(MISSING_ID, data.stranger().username(), Role.VIEWER).status(404);
    }

    @Test @Forbidden @P2
    @DisplayName("T-COL-02-F1 an editor can't add")
    void editorsCantAdd() {
        as(data.editor()).collaborators().put(fresh.sharedPlaylist().id(), data.stranger().username(), Role.VIEWER).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-COL-02-N2 stranger, private")
    void hiddenFromAStranger() {
        as(data.stranger()).collaborators().put(fresh.sharedPlaylist().id(), data.stranger().username(), Role.VIEWER).hidden();
    }

    @Test @Empty @P2
    @DisplayName("T-COL-02-E1 empty object, blank role")
    void emptyRole() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        assertAll(
                () -> as(data.owner()).collaborators().put(playlist.id(), data.stranger().username(), Json.object()).invalidFields("role"),
                () -> as(data.owner()).collaborators().put(playlist.id(), data.stranger().username(), new Role("")).invalidFields("role"));
    }

    @Test @Empty @P2
    @DisplayName("T-COL-02-E2 no body")
    void noBody() {
        as(data.owner()).collaborators().put(fresh.sharedPlaylist().id(), data.stranger().username(), Body.none()).badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-COL-02-U1 no token")
    void needsAToken() {
        anon().collaborators().put(data.plShared().id(), data.stranger().username(), Role.VIEWER).unauthorized();
    }
}
