package com.oggmont.runlist.apitests.library;

import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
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

@Area.Library
@Feature("T-LIB-02 PUT /me/tracks/{track_id}")
@DisplayName("T-LIB-02 PUT /me/tracks/{track_id} (like)")
class LikeTrackTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-LIB-02-H1 like")
    void likes() {
        TestUser user = fresh.user();

        as(user).library().like(catalog().t1()).noContent();

        assertThat(as(user).library().contains(Query.of("ids", catalog().t1())).ok().tree()
                .get(String.valueOf(catalog().t1())).asBoolean()).isTrue();
    }

    @Test @Happy @P2
    @DisplayName("T-LIB-02-H2 idempotent")
    void isIdempotent() {
        TestUser user = fresh.user();
        as(user).library().like(catalog().t1()).noContent();

        as(user).library().like(catalog().t1()).noContent();

        assertThat(as(user).library().likedTracks(Query.none()).ok().ids("items.track.track_id")).containsExactly(catalog().t1());
    }

    @Test @NotFound @P2
    @DisplayName("T-LIB-02-N1 unknown track")
    void unknownTrack() {
        as(fresh.user()).library().like(MISSING_ID).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-LIB-02-I1 wrong type")
    void wrongType() {
        as(data.stranger()).library().like("abc").badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-LIB-02-U1 no token")
    void needsAToken() {
        anon().library().like(catalog().t1()).unauthorized();
    }
}
