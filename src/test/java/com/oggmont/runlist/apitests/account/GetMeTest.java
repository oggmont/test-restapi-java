package com.oggmont.runlist.apitests.account;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.MY_PROFILE;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.instanceOf;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.P3;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Account
@Feature("T-ACC-02 GET /me")
@DisplayName("T-ACC-02 GET /me")
class GetMeTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-ACC-02-H1 own profile")
    void returnsTheOwnProfile() {
        as(data.owner()).account().me().ok().matches(MY_PROFILE).then()
                .body("username", equalTo(data.owner().username()))
                .body("email", equalTo(data.owner().email()))
                .body("owned_playlist_count", instanceOf(Integer.class))
                .body("favorite_count", instanceOf(Integer.class))
                .body("role", equalTo("listener"));
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-02-H2 counts of a new user")
    void aNewUserHasNoPlaylistsOrFavorites() {
        as(fresh.user()).account().me().ok().then()
                .body("owned_playlist_count", equalTo(0))
                .body("favorite_count", equalTo(0));
    }

    @Test @Happy @P3
    @DisplayName("T-ACC-02-H3 counts follow changes")
    void countsFollowChanges() {
        TestUser user = fresh.user();
        PlaylistRef first = fresh.playlist(user);
        fresh.playlist(user);
        fresh.favorite(user, first);

        as(user).account().me().ok().then()
                .body("owned_playlist_count", equalTo(2))
                .body("favorite_count", equalTo(1));
    }

    @Test @Unauth @P2
    @DisplayName("T-ACC-02-U1 no token")
    void needsAToken() {
        anon().account().me().unauthorized();
    }

    @Test @Unauth @P2
    @DisplayName("T-ACC-02-U4 the token of a deleted account")
    void refusesADeletedAccount() {
        TestUser user = fresh.user();
        String token = user.token();
        as(user).account().deleteAccount().noContent();

        as(Caller.bearer(token, "deleted " + user.username())).account().me().status(401);
    }
}
