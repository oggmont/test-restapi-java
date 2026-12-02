package com.oggmont.runlist.apitests.collaborators;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.COLLABORATOR_LIST;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.hamcrest.Matchers.empty;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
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
@Feature("T-COL-01 GET /playlists/{id}/collaborators")
@DisplayName("T-COL-01 GET /playlists/{id}/collaborators")
class ListCollaboratorsTest extends ApiTest {

    private void assertEditorAndViewer(ApiResponse list) {
        List<Map<String, Object>> items = list.path("items");
        assertThat(items).extracting(i -> i.get("username"), i -> i.get("role")).containsExactlyInAnyOrder(
                tuple(data.editor().username(), "editor"),
                tuple(data.viewer().username(), "viewer"));
        assertThat(items).allSatisfy(i -> assertThat(i).containsKeys("display_name", "added_at"));
    }

    @Test @Happy @P1
    @DisplayName("T-COL-01-H1 the owner lists collaborators")
    void theOwnerLists() {
        assertEditorAndViewer(as(data.owner()).collaborators().list(data.plShared().id()).ok().matches(COLLABORATOR_LIST));
    }

    @Test @Happy @P2
    @DisplayName("T-COL-01-H2 collaborators can list them")
    void collaboratorsList() {
        assertAll(
                () -> assertEditorAndViewer(as(data.editor()).collaborators().list(data.plShared().id()).ok()),
                () -> assertEditorAndViewer(as(data.viewer()).collaborators().list(data.plShared().id()).ok()));
    }

    @Test @Forbidden @P2
    @DisplayName("T-COL-01-F1 stranger on a public playlist")
    void strangersCantListOnPublic() {
        as(data.stranger()).collaborators().list(data.plPublic().id()).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-COL-01-N2 stranger on a private playlist")
    void hiddenFromAStranger() {
        as(data.stranger()).collaborators().list(data.plShared().id()).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-COL-01-N1 unknown playlist")
    void unknownPlaylist() {
        as(data.owner()).collaborators().list(MISSING_ID).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-COL-01-I1 wrong type")
    void wrongType() {
        as(data.owner()).collaborators().list("abc").badRequest();
    }

    @Test @Empty @P2
    @DisplayName("T-COL-01-E1 no collaborators")
    void noCollaborators() {
        as(data.owner()).collaborators().list(data.plPrivate().id()).ok().then().body("items", empty());
    }

    @Test @Unauth @P2
    @DisplayName("T-COL-01-U1 no token")
    void needsAToken() {
        anon().collaborators().list(data.plShared().id()).unauthorized();
    }
}
