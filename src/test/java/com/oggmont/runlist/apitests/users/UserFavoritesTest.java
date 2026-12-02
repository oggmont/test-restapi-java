package com.oggmont.runlist.apitests.users;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.FAVORITE_LIST;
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
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Users
@Feature("T-USR-03 GET /users/{username}/favorites")
@DisplayName("T-USR-03 GET /users/{username}/favorites")
class UserFavoritesTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-USR-03-H1 a user's favorites: at most 5, not paged")
    void listsFavorites() {
        ApiResponse favorites = anon().users().favorites(data.owner().username(), Query.none()).ok().matches(FAVORITE_LIST);

        List<Map<String, Object>> items = favorites.path("items");
        Map<String, Object> shown = items.stream()
                .filter(i -> ((Number) i.get("playlist_id")).intValue() == data.plPublic().id())
                .findFirst().orElseThrow(() -> new AssertionError("pl_public isn't among owner's favorites"));
        assertThat(shown).containsEntry("visibility", "public").containsKeys("owner", "favorited_at");
        assertThat(items).hasSizeLessThanOrEqualTo(5);
        assertThat((Object) favorites.path("limit")).as("not paged").isNull();
    }

    @Test @Happy @P2
    @DisplayName("T-USR-03-H2 sort by name")
    void sortsByName() {
        TestUser user = fresh.user();
        for (String name : List.of("c", "A", "b")) {
            fresh.favorite(user, fresh.playlist(user, name, List.of()));
        }

        assertThat(anon().users().favorites(user.username(), Query.of("sort", "name")).ok().list("items.name", String.class))
                .containsExactly("A", "b", "c");
    }

    @Test @NotFound @P2
    @DisplayName("T-USR-03-N1 unknown user")
    void unknownUser() {
        anon().users().favorites(data.missing(), Query.none()).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-USR-03-I1 unknown sort")
    void unknownSort() {
        anon().users().favorites(data.owner().username(), Query.of("sort", "bogus")).unprocessable("invalid_sort");
    }

    @Test @Empty @P2
    @DisplayName("T-USR-03-E1 no favorites")
    void noFavorites() {
        anon().users().favorites(fresh.user().username(), Query.none()).ok().then().body("items", empty());
    }
}
