package com.oggmont.runlist.apitests.follows;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.USER_CARD_PAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Follows
@Feature("T-FOL-09 GET /playlists/{id}/followers")
@DisplayName("T-FOL-09 GET /playlists/{id}/followers")
class PlaylistFollowersTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-FOL-09-H1 followers of a public playlist")
    void listsFollowers() {
        assertThat(anon().follows().playlistFollowers(data.plPublic().id(), Query.limit(100)).ok()
                .matches(USER_CARD_PAGE).paged(100, 0)
                .list("items.username", String.class))
                .contains(data.owner().username());
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-09-N2 a private playlist, anon or stranger")
    void hidesPrivatePlaylists() {
        assertAll(
                () -> anon().follows().playlistFollowers(data.plPrivate().id(), Query.none()).hidden(),
                () -> as(data.stranger()).follows().playlistFollowers(data.plPrivate().id(), Query.none()).hidden());
    }

    @Test @NotFound @P2
    @DisplayName("T-FOL-09-N1 unknown playlist")
    void unknownPlaylist() {
        anon().follows().playlistFollowers(MISSING_ID, Query.none()).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-FOL-09-I1 wrong type")
    void wrongType() {
        anon().follows().playlistFollowers("abc", Query.none()).badRequest();
    }

    @Test @Invalid @P2
    @DisplayName("T-FOL-09-I2 paging out of range")
    void pagingOutOfRange() {
        anon().follows().playlistFollowers(data.plPublic().id(), Query.limit(101)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-FOL-09-E1 no followers")
    void noFollowers() {
        as(data.owner()).follows().playlistFollowers(data.plPrivate().id(), Query.none()).ok().then().body("items", empty());
    }
}
