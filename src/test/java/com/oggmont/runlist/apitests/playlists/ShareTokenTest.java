package com.oggmont.runlist.apitests.playlists;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.SHARE_TOKEN;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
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

@Area.Playlists
@Feature("T-PL-07 POST /playlists/{id}/share-token")
@DisplayName("T-PL-07 POST /playlists/{id}/share-token (new link)")
class ShareTokenTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PL-07-H1 rotate the link: the old one stops working")
    void rotatesTheLink() {
        PlaylistRef playlist = fresh.sharedPlaylist();
        fresh.favorite(data.owner(), playlist);

        String rotated = as(data.owner()).playlists().newShareToken(playlist.id()).ok().matches(SHARE_TOKEN)
                .string("share_token");

        assertThat(rotated).isNotEqualTo(playlist.shareToken());
        anon().playlists().shared(playlist.shareToken()).status(404);
        anon().playlists().shared(rotated).ok();
    }

    @Test @Forbidden @P2
    @DisplayName("T-PL-07-F1 an editor can't rotate")
    void editorsCantRotate() {
        PlaylistRef playlist = fresh.sharedPlaylist();

        as(data.editor()).playlists().newShareToken(playlist.id()).forbidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-07-N2 stranger, private playlist")
    void hiddenFromAStranger() {
        as(data.stranger()).playlists().newShareToken(data.plPrivate().id()).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-PL-07-N1 unknown ID")
    void unknownId() {
        as(data.owner()).playlists().newShareToken(MISSING_ID).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-07-I1 wrong type")
    void wrongType() {
        as(data.owner()).playlists().newShareToken("abc").badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-PL-07-U1 no token")
    void needsAToken() {
        anon().playlists().newShareToken(data.plPublic().id()).unauthorized();
    }
}
