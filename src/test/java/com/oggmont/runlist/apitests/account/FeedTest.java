package com.oggmont.runlist.apitests.account;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.FEED_PAGE;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.model.AddTracks;
import com.oggmont.runlist.apitests.support.model.Role;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Data note: the design runs H1 as the fixture {@code viewer}, whose feed also gets entries from
 * every parallel test that adds tracks to a {@code pl_fresh}. A fresh viewer keeps "the newest
 * item" deterministic.
 */
@Area.Account
@Feature("T-ACC-07 GET /me/feed")
@DisplayName("T-ACC-07 GET /me/feed")
class FeedTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-ACC-07-H1 entries of a playlist the caller collaborates on, newest first")
    void listsEntriesOfCollaborations() {
        TestUser viewer = fresh.user();
        PlaylistRef playlist = fresh.playlist(data.owner());
        fresh.addCollaborator(playlist, viewer, Role.VIEWER);
        fresh.addCollaborator(playlist, data.editor(), Role.EDITOR);
        as(data.editor()).tracks().add(playlist.id(), AddTracks.append(catalog().t4()), IfMatch.of(Playlists.etag(playlist))).created();

        ApiResponse feed = as(viewer).account().feed(Query.none()).ok().matches(FEED_PAGE).paged();

        assertThat(feed.intPath("items[0].track.track_id")).isEqualTo(catalog().t4());
        assertThat(feed.intPath("items[0].playlist.playlist_id")).isEqualTo(playlist.id());
        List<String> addedAt = feed.list("items.added_at", String.class);
        assertThat(addedAt).isSortedAccordingTo(Comparator.reverseOrder());
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-07-H2 entries of a followed playlist")
    void listsEntriesOfFavorites() {
        TestUser user = fresh.user();
        fresh.favorite(user, data.plPublic());

        assertThat(as(user).account().feed(Query.limit(100)).ok().ids("items.playlist.playlist_id"))
                .contains(data.plPublic().id());
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-07-I1 paging out of range")
    void refusesPagingOutOfRange() {
        as(data.viewer()).account().feed(Query.limit(101)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-07-E1 empty feed")
    void isEmptyForANewUser() {
        as(fresh.user()).account().feed(Query.none()).ok().then().body("items", org.hamcrest.Matchers.empty());
    }

    @Test @Unauth @P2
    @DisplayName("T-ACC-07-U1 no token")
    void needsAToken() {
        anon().account().feed(Query.none()).unauthorized();
    }
}
