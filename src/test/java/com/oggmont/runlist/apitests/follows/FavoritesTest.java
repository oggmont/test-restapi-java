package com.oggmont.runlist.apitests.follows;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.FOLLOWED_PLAYLIST_PAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;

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
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Follows
@Feature("T-FOL-08 GET /me/following/playlists")
@DisplayName("T-FOL-08 GET /me/following/playlists")
class FavoritesTest extends ApiTest {

    /** A fresh user who favorited own playlists named c, A, b, in that order. */
    private TestUser withThreeFavorites() {
        TestUser user = fresh.user();
        for (String name : List.of("c", "A", "b")) {
            as(user).follows().favorite(fresh.playlist(user, name, List.of()).id()).ok();
        }
        return user;
    }

    @Test @Happy @P1
    @DisplayName("T-FOL-08-H1 favorites, oldest first by default")
    void listsFavoritesOldestFirst() {
        ApiResponse favorites = as(withThreeFavorites()).follows().favorites(Query.none()).ok().matches(FOLLOWED_PLAYLIST_PAGE);

        assertThat(favorites.list("items.playlist.name", String.class)).containsExactly("c", "A", "b");
    }

    @Test @Happy @P2
    @DisplayName("T-FOL-08-H2 sort by name")
    void sortsByName() {
        assertThat(as(withThreeFavorites()).follows().favorites(Query.of("sort", "name")).ok()
                .list("items.playlist.name", String.class))
                .containsExactly("A", "b", "c");
    }

    @Test @Invalid @P2
    @DisplayName("T-FOL-08-I1 unknown sort")
    void unknownSort() {
        as(data.stranger()).follows().favorites(Query.of("sort", "bogus")).unprocessable("invalid_sort");
    }

    @Test @Empty @P2
    @DisplayName("T-FOL-08-E1 no favorites")
    void noFavorites() {
        as(fresh.user()).follows().favorites(Query.none()).ok().then().body("items", empty());
    }

    @Test @Unauth @P2
    @DisplayName("T-FOL-08-U1 no token")
    void needsAToken() {
        anon().follows().favorites(Query.none()).unauthorized();
    }
}
