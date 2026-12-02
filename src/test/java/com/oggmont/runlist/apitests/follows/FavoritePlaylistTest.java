package com.oggmont.runlist.apitests.follows;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.FAVORITE_STATE;
import static org.hamcrest.Matchers.equalTo;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.Limit;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.P3;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Favorite tests run as fresh users with their own playlists, so the 5-favorite limit touches no fixture (§9.8). */
@Area.Follows
@Feature("T-FOL-01 PUT /me/following/playlists/{id}")
@DisplayName("T-FOL-01 PUT /me/following/playlists/{id} (favorite)")
class FavoritePlaylistTest extends ApiTest {

    /** A fresh user with 5 favorites (5 own playlists), and their 6th own playlist, still private. */
    private record AtTheLimit(TestUser user, List<PlaylistRef> favorites, PlaylistRef sixth) { }

    private AtTheLimit atTheLimit() {
        TestUser user = fresh.user();
        List<PlaylistRef> favorites = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            PlaylistRef playlist = fresh.playlist(user, List.of());
            as(user).follows().favorite(playlist.id()).ok();
            favorites.add(playlist);
        }
        return new AtTheLimit(user, favorites, fresh.playlist(user, List.of()));
    }

    @Test @Happy @P1
    @DisplayName("T-FOL-01-H1 favorite your own private playlist: it becomes public")
    void favoritesOwnPrivatePlaylist() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(user);

        as(user).follows().favorite(playlist.id()).ok().matches(FAVORITE_STATE).then()
                .body("playlist_id", equalTo(playlist.id()))
                .body("is_favorite", equalTo(true))
                .body("visibility", equalTo("public"))
                .body("follower_count", equalTo(1))
                .body("my_favorite_count", equalTo(1));
        anon().playlists().get(playlist.id()).ok();
    }

    @Test @Happy @P2
    @DisplayName("T-FOL-01-H2 idempotent")
    void isIdempotent() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(user);
        as(user).follows().favorite(playlist.id()).ok();

        as(user).follows().favorite(playlist.id()).ok().then()
                .body("follower_count", equalTo(1))
                .body("my_favorite_count", equalTo(1));
    }

    @Test @Happy @P2
    @DisplayName("T-FOL-01-H3 favorite someone else's public playlist")
    void favoritesSomeoneElsesPublicPlaylist() {
        TestUser user = fresh.user();

        as(user).follows().favorite(data.plPublic().id()).ok().then().body("is_favorite", equalTo(true));

        as(user).follows().unfavorite(data.plPublic().id()).ok();
    }

    @Test @Happy @P3
    @DisplayName("T-FOL-01-H4 replace a favorite at the limit, in one step")
    void replacesAFavorite() {
        AtTheLimit limit = atTheLimit();
        PlaylistRef replaced = limit.favorites().getFirst();

        as(limit.user()).follows().favorite(limit.sixth().id(), Json.object("replaces", replaced.id())).ok()
                .matches(FAVORITE_STATE).then()
                .body("playlist_id", equalTo(limit.sixth().id()))
                .body("my_favorite_count", equalTo(5))
                .body("replaced.playlist_id", equalTo(replaced.id()))
                .body("replaced.visibility", equalTo("private"))
                .body("replaced.follower_count", equalTo(0));
    }

    @Test @Limit @P3
    @DisplayName("T-FOL-01-L1 a sixth favorite")
    void refusesASixthFavorite() {
        AtTheLimit limit = atTheLimit();

        as(limit.user()).follows().favorite(limit.sixth().id()).unprocessable("favorite_limit_reached");

        as(limit.user()).playlists().get(limit.sixth().id()).ok().then().body("visibility", equalTo("private"));
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-01-N2 someone else's private playlist")
    void hidesPrivatePlaylists() {
        as(fresh.user()).follows().favorite(data.plPrivate().id()).hidden();
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-01-N1 unknown playlist")
    void unknownPlaylist() {
        as(fresh.user()).follows().favorite(MISSING_ID).notFound();
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-01-N1b replaces isn't a favorite: nothing changes")
    void replacesMustBeAFavorite() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(user);

        as(user).follows().favorite(playlist.id(), Json.object("replaces", data.plPrivate().id())).status(404);

        as(user).account().me().ok().then().body("favorite_count", equalTo(0));
    }

    @Test @Invalid @P2
    @DisplayName("T-FOL-01-I1 wrong type")
    void wrongType() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(user);
        assertAll(
                () -> as(user).follows().favorite("abc").badRequest(),
                () -> as(user).follows().favorite(playlist.id(), Json.object("replaces", "x")).badRequest());
    }

    @Test @Invalid @P2
    @DisplayName("T-FOL-01-I2 replaces not positive")
    void replacesNotPositive() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(user);

        as(user).follows().favorite(playlist.id(), Json.object("replaces", 0)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-FOL-01-E1 empty object: the same as no body")
    void emptyObject() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(user);

        as(user).follows().favorite(playlist.id(), Json.object()).ok().then().body("is_favorite", equalTo(true));
    }

    @Test @Unauth @P2
    @DisplayName("T-FOL-01-U1 no token")
    void needsAToken() {
        anon().follows().favorite(data.plPublic().id()).unauthorized();
    }
}
