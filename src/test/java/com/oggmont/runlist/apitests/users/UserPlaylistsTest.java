package com.oggmont.runlist.apitests.users;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PLAYLIST_SUMMARY_PAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.api.Api;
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
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Users
@Feature("T-USR-02 GET /users/{username}/playlists")
@DisplayName("T-USR-02 GET /users/{username}/playlists")
class UserPlaylistsTest extends ApiTest {

    private void assertOnlyPublic(Api api) {
        ApiResponse page = api.users().playlists(data.owner().username(), Query.limit(100)).ok()
                .matches(PLAYLIST_SUMMARY_PAGE).paged(100, 0);

        assertThat(page.ids("items.playlist_id")).contains(data.plPublic().id())
                .doesNotContain(data.plPrivate().id(), data.plShared().id());
        assertThat(page.list("items.visibility", String.class)).containsOnly("public");
    }

    @Test @Happy @P1
    @DisplayName("T-USR-02-H1 public playlists only")
    void listsPublicPlaylistsOnly() {
        assertOnlyPublic(anon());
    }

    @Test @Happy @P2
    @DisplayName("T-USR-02-H2 even for the owner")
    void evenForTheOwner() {
        assertOnlyPublic(as(data.owner()));
    }

    @Test @NotFound @P2
    @DisplayName("T-USR-02-N1 unknown user")
    void unknownUser() {
        anon().users().playlists(data.missing(), Query.none()).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-USR-02-I1 paging out of range")
    void pagingOutOfRange() {
        anon().users().playlists(data.owner().username(), Query.limit(0)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-USR-02-E1 no public playlists")
    void noPublicPlaylists() {
        anon().users().playlists(fresh.user().username(), Query.none()).ok().then().body("items", empty());
    }
}
