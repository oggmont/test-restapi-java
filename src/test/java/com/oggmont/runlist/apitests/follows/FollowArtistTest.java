package com.oggmont.runlist.apitests.follows;

import static org.assertj.core.api.Assertions.assertThat;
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
import com.oggmont.runlist.apitests.support.tags.P3;
import com.oggmont.runlist.apitests.support.tags.Serial;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

@Area.Follows
@Feature("T-FOL-03 PUT /me/following/artists/{slug}")
@DisplayName("T-FOL-03 PUT /me/following/artists/{slug}")
@ResourceLock(Locks.ARTIST_FOLLOWERS)
class FollowArtistTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-FOL-03-H1 follow an artist")
    void followsAnArtist() {
        TestUser user = fresh.user();

        as(user).follows().followArtist(Catalog.BAND2).noContent();

        as(user).catalog().artist(Catalog.BAND2).ok().then().body("is_followed_by_me", equalTo(true));
    }

    @Test @Happy @P3 @Serial
    @DisplayName("T-FOL-03-H2 the counter goes up once")
    void countsOnce() {
        TestUser user = fresh.user();
        int before = anon().catalog().artist(Catalog.BAND2).ok().intPath("follower_count");

        as(user).follows().followArtist(Catalog.BAND2).noContent();
        as(user).follows().followArtist(Catalog.BAND2).noContent();

        assertThat(anon().catalog().artist(Catalog.BAND2).ok().intPath("follower_count")).isEqualTo(before + 1);
    }

    @Test @Happy @P2
    @DisplayName("T-FOL-03-H3 idempotent")
    void isIdempotent() {
        TestUser user = fresh.user();
        as(user).follows().followArtist(Catalog.BAND2).noContent();

        as(user).follows().followArtist(Catalog.BAND2).noContent();
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-03-N1 unknown artist")
    void unknownArtist() {
        as(data.stranger()).follows().followArtist(data.missing()).notFound();
    }

    @Test @Unauth @P2
    @DisplayName("T-FOL-03-U1 no token")
    void needsAToken() {
        anon().follows().followArtist(Catalog.BAND2).unauthorized();
    }
}
