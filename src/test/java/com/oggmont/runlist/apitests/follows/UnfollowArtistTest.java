package com.oggmont.runlist.apitests.follows;

import static org.hamcrest.Matchers.equalTo;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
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
@Feature("T-FOL-04 DELETE /me/following/artists/{slug}")
@DisplayName("T-FOL-04 DELETE /me/following/artists/{slug}")
@ResourceLock(Locks.ARTIST_FOLLOWERS)
class UnfollowArtistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-FOL-04-H1 unfollow")
    void unfollows() {
        TestUser user = fresh.user();
        as(user).follows().followArtist(Catalog.BAND2).noContent();

        as(user).follows().unfollowArtist(Catalog.BAND2).noContent();

        as(user).catalog().artist(Catalog.BAND2).ok().then().body("is_followed_by_me", equalTo(false));
    }

    @Test @Happy @P2
    @DisplayName("T-FOL-04-H2 idempotent: not followed")
    void isIdempotent() {
        as(fresh.user()).follows().unfollowArtist(Catalog.BAND2).noContent();
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-04-N1 unknown artist")
    void unknownArtist() {
        as(data.stranger()).follows().unfollowArtist(data.missing()).notFound();
    }

    @Test @Unauth @P2
    @DisplayName("T-FOL-04-U1 no token")
    void needsAToken() {
        anon().follows().unfollowArtist(Catalog.BAND2).unauthorized();
    }
}
