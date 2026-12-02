package com.oggmont.runlist.apitests.follows;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.FOLLOWED_ARTIST_PAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.Locks;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

@Area.Follows
@Feature("T-FOL-07 GET /me/following/artists")
@DisplayName("T-FOL-07 GET /me/following/artists")
@ResourceLock(Locks.ARTIST_FOLLOWERS)
class FollowedArtistsTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-FOL-07-H1 followed artists")
    void listsFollowedArtists() {
        TestUser user = fresh.user();
        as(user).follows().followArtist(Catalog.BAND).noContent();
        as(user).follows().followArtist(Catalog.BAND2).noContent();

        assertThat(as(user).follows().followedArtists(Query.none()).ok().matches(FOLLOWED_ARTIST_PAGE).paged()
                .list("items.artist.slug", String.class))
                .containsExactlyInAnyOrder(Catalog.BAND, Catalog.BAND2);
    }

    @Test @Invalid @P2
    @DisplayName("T-FOL-07-I1 paging out of range")
    void pagingOutOfRange() {
        as(data.stranger()).follows().followedArtists(Query.limit(0)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-FOL-07-E1 none")
    void none() {
        as(fresh.user()).follows().followedArtists(Query.none()).ok().then().body("items", empty());
    }

    @Test @Unauth @P2
    @DisplayName("T-FOL-07-U1 no token")
    void needsAToken() {
        anon().follows().followedArtists(Query.none()).unauthorized();
    }
}
