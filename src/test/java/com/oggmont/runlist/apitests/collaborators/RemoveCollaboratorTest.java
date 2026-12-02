package com.oggmont.runlist.apitests.collaborators;

import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.model.AddTracks;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Collaborators
@Feature("T-COL-03 DELETE /playlists/{id}/collaborators/{username}")
@DisplayName("T-COL-03 DELETE /playlists/{id}/collaborators/{username}")
class RemoveCollaboratorTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-COL-03-H1 the owner removes a collaborator: they lose access")
    void theOwnerRemoves() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.owner()).collaborators().remove(playlist.id(), data.viewer().username()).noContent();

        assertThat(as(data.owner()).collaborators().list(playlist.id()).ok().list("items.username", String.class))
                .doesNotContain(data.viewer().username());
        as(data.viewer()).playlists().get(playlist.id()).hidden();
    }

    @Test @Happy @P2
    @DisplayName("T-COL-03-H2 a collaborator leaves")
    void aCollaboratorLeaves() {
        as(data.editor()).collaborators().remove(fresh.sharedPlaylist().id(), data.editor().username()).noContent();
    }

    @Test @Happy @P2
    @DisplayName("T-COL-03-H3 their entries stay (COL-07)")
    void theirEntriesStay() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        as(data.editor()).tracks().add(playlist.id(), AddTracks.append(catalog().t4()), IfMatch.of(Playlists.etag(playlist))).created();

        as(data.owner()).collaborators().remove(playlist.id(), data.editor().username()).noContent();

        ApiResponse entries = Playlists.entries(playlist);
        assertThat(entries.ids("items.track.track_id")).contains(catalog().t4());
        assertThat(entries.string("items[3].added_by.username")).isEqualTo(data.editor().username());
    }

    @Test @Forbidden @P2
    @DisplayName("T-COL-03-F1 an editor removes someone else")
    void editorsCantRemoveOthers() {
        as(data.editor()).collaborators().remove(fresh.sharedPlaylist().id(), data.viewer().username()).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-COL-03-N1 unknown user")
    void unknownUser() {
        as(data.owner()).collaborators().remove(fresh.sharedPlaylist().id(), data.missing()).notFound();
    }

    @Test @NotFound @P2
    @DisplayName("T-COL-03-N1b the user isn't a collaborator (Q-T-04)")
    void notACollaborator() {
        as(data.owner()).collaborators().remove(fresh.sharedPlaylist().id(), data.stranger().username()).status(204);
    }

    @Test @NotFound @P2
    @DisplayName("T-COL-03-N2 stranger, private")
    void hiddenFromAStranger() {
        as(data.stranger()).collaborators().remove(fresh.sharedPlaylist().id(), data.viewer().username()).hidden();
    }

    @Test @Invalid @P2
    @DisplayName("T-COL-03-I1 wrong type")
    void wrongType() {
        as(data.owner()).collaborators().remove("abc", data.viewer().username()).badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-COL-03-U1 no token")
    void needsAToken() {
        anon().collaborators().remove(data.plShared().id(), data.viewer().username()).unauthorized();
    }
}
