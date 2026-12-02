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
@Feature("T-LIB-03 DELETE /me/tracks/{track_id}")
@DisplayName("T-LIB-03 DELETE /me/tracks/{track_id} (unlike)")
class UnlikeTrackTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-LIB-03-H1 unlike")
    void unlikes() {
        TestUser user = fresh.user();
        as(user).library().like(catalog().t1()).noContent();

        as(user).library().unlike(catalog().t1()).noContent();

        assertThat(as(user).library().contains(Query.of("ids", catalog().t1())).ok().tree()
                .get(String.valueOf(catalog().t1())).asBoolean()).isFalse();
    }

    @Test @Happy @P2
    @DisplayName("T-LIB-03-H2 idempotent: a track that isn't liked")
    void isIdempotent() {
        as(fresh.user()).library().unlike(catalog().t1()).noContent();
    }

    @Test @NotFound @P2
    @DisplayName("T-LIB-03-N1 unknown track")
    void unknownTrack() {
        as(data.stranger()).library().unlike(MISSING_ID).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-LIB-03-I1 wrong type")
    void wrongType() {
        as(data.stranger()).library().unlike("abc").badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-LIB-03-U1 no token")
    void needsAToken() {
        anon().library().unlike(catalog().t1()).unauthorized();
    }
}
