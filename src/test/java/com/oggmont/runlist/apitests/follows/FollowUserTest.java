package com.oggmont.runlist.apitests.follows;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.Locks;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

@Area.Follows
@Feature("T-FOL-05 PUT /me/following/users/{username}")
@DisplayName("T-FOL-05 PUT /me/following/users/{username}")
@ResourceLock(Locks.OWNER_FOLLOWERS)
class FollowUserTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-FOL-05-H1 follow a user")
    void followsAUser() {
        TestUser user = fresh.user();

        as(user).follows().followUser(data.owner().username()).noContent();

        assertThat(anon().users().followers(data.owner().username(), Query.limit(100)).ok().list("items.username", String.class))
                .contains(user.username());
        anon().users().profile(user.username()).ok().then().body("following_count", equalTo(1));
    }

    @Test @Happy @P2
    @DisplayName("T-FOL-05-H2 idempotent")
    void isIdempotent() {
        TestUser user = fresh.user();
        as(user).follows().followUser(data.owner().username()).noContent();

        as(user).follows().followUser(data.owner().username()).noContent();

        anon().users().profile(user.username()).ok().then().body("following_count", equalTo(1));
    }

    @Test @Invalid @P2
    @DisplayName("T-FOL-05-I1 follow yourself")
    void cantFollowYourself() {
        TestUser user = fresh.user();

        as(user).follows().followUser(user.username()).unprocessable("cannot_follow_self");
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-05-N1 unknown user")
    void unknownUser() {
        as(data.stranger()).follows().followUser(data.missing()).notFound();
    }

    @Test @Unauth @P2
    @DisplayName("T-FOL-05-U1 no token")
    void needsAToken() {
        anon().follows().followUser(data.owner().username()).unauthorized();
    }
}
