package com.oggmont.runlist.apitests.library;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.SAVED_TRACK_PAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Every library test runs as a fresh user, so the lists start empty (§9.7). */
@Area.Library
@Feature("T-LIB-01 GET /me/tracks")
@DisplayName("T-LIB-01 GET /me/tracks")
class LikedTracksTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-LIB-01-H1 liked tracks, newest first")
    void listsLikedTracksNewestFirst() {
        TestUser user = fresh.user();
        as(user).library().like(catalog().t1()).noContent();
        as(user).library().like(catalog().t2()).noContent();

        ApiResponse liked = as(user).library().likedTracks(Query.none()).ok().matches(SAVED_TRACK_PAGE).paged();

        assertThat(liked.ids("items.track.track_id")).containsExactly(catalog().t2(), catalog().t1());
    }

    @Test @Happy @P2
    @DisplayName("T-LIB-01-H2 keyset cursor")
    void continuesBeforeACursor() {
        TestUser user = fresh.user();
        as(user).library().like(catalog().t1()).noContent();
        as(user).library().like(catalog().t2()).noContent();
        String savedAt = as(user).library().likedTracks(Query.none()).ok().string("items[0].saved_at");

        assertThat(as(user).library().likedTracks(Query.of("before", savedAt, "before_id", catalog().t2())).ok()
                .ids("items.track.track_id"))
                .containsExactly(catalog().t1());
    }

    @Test @Invalid @P2
    @DisplayName("T-LIB-01-I1 bad cursor")
    void badCursor() {
        as(data.stranger()).library().likedTracks(Query.of("before", "yesterday")).badRequest();
    }

    @Test @Invalid @P2
    @DisplayName("T-LIB-01-I2 paging out of range")
    void pagingOutOfRange() {
        as(data.stranger()).library().likedTracks(Query.limit(0)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-LIB-01-E1 nothing liked")
    void nothingLiked() {
        as(fresh.user()).library().likedTracks(Query.none()).ok().then()
                .body("items", empty())
                .body("total", equalTo(0));
    }

    @Test @Unauth @P2
    @DisplayName("T-LIB-01-U1 no token")
    void needsAToken() {
        anon().library().likedTracks(Query.none()).unauthorized();
    }
}
