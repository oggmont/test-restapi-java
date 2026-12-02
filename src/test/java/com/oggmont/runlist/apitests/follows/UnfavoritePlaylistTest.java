package com.oggmont.runlist.apitests.follows;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.FAVORITE_STATE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Follows
@Feature("T-FOL-02 DELETE /me/following/playlists/{id}")
@DisplayName("T-FOL-02 DELETE /me/following/playlists/{id} (unfavorite)")
class UnfavoritePlaylistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-FOL-02-H1 the last favorite makes it private")
    void lastFavoriteMakesItPrivate() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(user);
        as(user).follows().favorite(playlist.id()).ok();

        as(user).follows().unfavorite(playlist.id()).ok().matches(FAVORITE_STATE).then()
                .body("is_favorite", equalTo(false))
                .body("visibility", equalTo("private"))
                .body("follower_count", equalTo(0));
        anon().playlists().get(playlist.id()).status(404);
    }

    @Test @Happy @P2
    @DisplayName("T-FOL-02-H2/H3 stays public while others keep it; private when the last one goes")
    void staysPublicWhileOthersKeepIt() {
        TestUser owner = fresh.user();
        TestUser fan = fresh.user();
        PlaylistRef playlist = fresh.playlist(owner);
        as(owner).follows().favorite(playlist.id()).ok();
        as(fan).follows().favorite(playlist.id()).ok();

        // H2: the owner unfavorites; the fan keeps it public
        as(owner).follows().unfavorite(playlist.id()).ok().then()
                .body("visibility", equalTo("public"))
                .body("follower_count", equalTo(1));
        assertThat(anon().users().favorites(fan.username(), Query.none()).ok().ids("items.playlist_id")).contains(playlist.id());

        // H3: the last non-owner favorite goes
        as(fan).follows().unfavorite(playlist.id()).ok().then().body("visibility", equalTo("private"));
        as(fan).playlists().get(playlist.id()).status(404);
    }

    @Test @Happy @P2
    @DisplayName("T-FOL-02-H4 idempotent: not a favorite")
    void isIdempotent() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(user);

        as(user).follows().unfavorite(playlist.id()).ok().then().body("is_favorite", equalTo(false));
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-02-N1 unknown playlist (Q-T-02)")
    void unknownPlaylist() {
        as(data.stranger()).follows().unfavorite(MISSING_ID).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-FOL-02-I1 wrong type")
    void wrongType() {
        as(data.stranger()).follows().unfavorite("abc").badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-FOL-02-U1 no token")
    void needsAToken() {
        anon().follows().unfavorite(data.plPublic().id()).unauthorized();
    }
}
