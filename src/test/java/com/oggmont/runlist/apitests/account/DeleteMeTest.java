package com.oggmont.runlist.apitests.account;

import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.model.AddTracks;
import com.oggmont.runlist.apitests.support.model.Login;
import com.oggmont.runlist.apitests.support.model.RefreshToken;
import com.oggmont.runlist.apitests.support.model.Role;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Locks;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.P3;
import com.oggmont.runlist.apitests.support.tags.Serial;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

@Area.Account
@Feature("T-ACC-04 DELETE /me")
@DisplayName("T-ACC-04 DELETE /me")
class DeleteMeTest extends ApiTest {

    @Test @Happy @P1
    @ResourceLock(Locks.OWNER_FOLLOWERS)
    @DisplayName("T-ACC-04-H1 delete the account and everything it owns")
    void deletesTheAccount() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(user);
        as(user).library().like(catalog().t1()).noContent();
        as(user).follows().followUser(data.owner().username()).noContent();
        String access = user.token();
        String refresh = user.refreshToken();

        as(user).account().deleteAccount().noContent();

        anon().users().profile(user.username()).notFound();
        as(Caller.bearer(access, "deleted " + user.username())).account().me().status(401);
        anon().auth().refresh(new RefreshToken(refresh)).error(401, "invalid_grant");
        anon().auth().login(new Login(user.username(), data.password())).error(401, "invalid_credentials");
        anon().playlists().get(playlist.id()).status(404);
    }

    @Test @Happy @P2 @Serial
    @ResourceLock(Locks.OWNER_FOLLOWERS)
    @DisplayName("T-ACC-04-H2 follower counts are corrected")
    void correctsFollowerCounts() {
        TestUser user = fresh.user();
        as(user).follows().followUser(data.owner().username()).noContent();
        int before = anon().users().profile(data.owner().username()).ok().intPath("follower_count");

        as(user).account().deleteAccount().noContent();

        assertThat(anon().users().profile(data.owner().username()).ok().intPath("follower_count")).isEqualTo(before - 1);
    }

    @Test @Happy @P3
    @DisplayName("T-ACC-04-H3 entries added to someone else's playlist stay, with added_by null (ACC-16)")
    void entriesInOtherPlaylistsStay() {
        TestUser user = fresh.user();
        PlaylistRef playlist = fresh.playlist(data.owner());
        fresh.addCollaborator(playlist, user, Role.EDITOR);
        as(user).tracks().add(playlist.id(), AddTracks.append(catalog().t4()), IfMatch.of(Playlists.etag(playlist))).created();

        as(user).account().deleteAccount().noContent();

        ApiResponse entries = Playlists.entries(playlist);
        assertThat(entries.ids("items.track.track_id")).containsExactly(catalog().t1(), catalog().t2(), catalog().t3(), catalog().t4());
        assertThat((Object) entries.path("items[3].added_by")).isNull();
    }

    @Test @Unauth @P2
    @DisplayName("T-ACC-04-U1 no token")
    void needsAToken() {
        anon().account().deleteAccount().unauthorized();
    }
}
