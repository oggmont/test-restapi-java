package com.oggmont.runlist.apitests.follows;

import static org.hamcrest.Matchers.equalTo;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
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
@Feature("T-FOL-06 DELETE /me/following/users/{username}")
@DisplayName("T-FOL-06 DELETE /me/following/users/{username}")
@ResourceLock(Locks.OWNER_FOLLOWERS)
class UnfollowUserTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-FOL-06-H1 unfollow")
    void unfollows() {
        TestUser user = fresh.user();
        as(user).follows().followUser(data.owner().username()).noContent();

        as(user).follows().unfollowUser(data.owner().username()).noContent();

        anon().users().profile(user.username()).ok().then().body("following_count", equalTo(0));
    }

    @Test @Happy @P2
    @DisplayName("T-FOL-06-H2 idempotent: not followed")
    void isIdempotent() {
        as(fresh.user()).follows().unfollowUser(data.owner().username()).noContent();
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-06-N1 unknown user")
    void unknownUser() {
        as(data.stranger()).follows().unfollowUser(data.missing()).notFound();
    }

    @Test @Unauth @P2
    @DisplayName("T-FOL-06-U1 no token")
    void needsAToken() {
        anon().follows().unfollowUser(data.owner().username()).unauthorized();
    }
}
