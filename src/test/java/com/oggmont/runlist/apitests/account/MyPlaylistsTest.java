package com.oggmont.runlist.apitests.account;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.MY_PLAYLIST_PAGE;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.model.AddTracks;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Account
@Feature("T-ACC-06 GET /me/playlists")
@DisplayName("T-ACC-06 GET /me/playlists")
class MyPlaylistsTest extends ApiTest {

    private static Optional<Map<String, Object>> item(ApiResponse page, PlaylistRef playlist) {
        List<Map<String, Object>> items = page.path("items");
        return items.stream().filter(i -> ((Number) i.get("playlist_id")).intValue() == playlist.id()).findFirst();
    }

    @Test @Happy @P1
    @DisplayName("T-ACC-06-H1 owned and shared playlists")
    void listsOwnedPlaylists() {
        ApiResponse page = as(data.owner()).account().myPlaylists(Query.limit(100)).ok().matches(MY_PLAYLIST_PAGE).paged(100, 0);

        for (PlaylistRef playlist : List.of(data.plPrivate(), data.plPublic(), data.plShared())) {
            Map<String, Object> item = item(page, playlist).orElseThrow(() -> new AssertionError(playlist + " isn't listed"));
            assertThat(item).containsEntry("my_role", "owner").containsEntry("track_count", 3)
                    .containsKeys("visibility", "version");
        }
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-06-H2 a collaborator sees the shared one")
    void aCollaboratorSeesTheSharedPlaylist() {
        ApiResponse page = as(data.editor()).account().myPlaylists(Query.limit(100)).ok();

        assertThat(item(page, data.plShared())).hasValueSatisfying(i -> assertThat(i).containsEntry("my_role", "editor"));
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-06-H3 filter by role")
    void filtersByRole() {
        PlaylistRef own = fresh.playlist(data.editor(), List.of());

        ApiResponse page = as(data.editor()).account().myPlaylists(Query.of("role", "owner", "limit", 100)).ok();

        assertThat(item(page, data.plShared())).isEmpty();
        assertThat(item(page, own)).isPresent();
        assertThat(page.list("items.my_role", String.class)).containsOnly("owner");
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-06-H4 sort by name, accent- and case-insensitive")
    void sortsByName() {
        TestUser user = fresh.user();
        fresh.playlist(user, "Ébano", List.of());
        fresh.playlist(user, "alpha", List.of());
        fresh.playlist(user, "Beta", List.of());

        assertThat(as(user).account().myPlaylists(Query.of("sort", "name")).ok().list("items.name", String.class))
                .containsExactly("alpha", "Beta", "Ébano");
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-06-H5 sort by last added")
    void sortsByLastAdded() {
        TestUser user = fresh.user();
        PlaylistRef older = fresh.playlist(user, "Older " + data.run(), List.of());
        PlaylistRef newer = fresh.playlist(user, "Newer " + data.run(), List.of());
        as(user).tracks().add(older.id(), AddTracks.append(catalog().t1()), IfMatch.of(Playlists.etag(older))).created();

        ApiResponse page = as(user).account().myPlaylists(Query.of("sort", "last_added")).ok();

        assertThat(page.ids("items.playlist_id")).containsExactly(older.id(), newer.id());
        assertThat(page.string("items[0].last_added_at")).isNotBlank();
        assertThat((Object) page.path("items[1].last_added_at")).isNull();
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-06-H6 contains a track")
    void tellsWhetherItContainsATrack() {
        PlaylistRef empty = fresh.playlist(data.owner(), List.of());

        ApiResponse page = as(data.owner()).account().myPlaylists(Query.of("contains_track", catalog().t1(), "limit", 100)).ok();

        for (PlaylistRef playlist : List.of(data.plPrivate(), data.plPublic(), data.plShared())) {
            assertThat(item(page, playlist)).hasValueSatisfying(i -> assertThat(i).containsEntry("contains_track", true));
        }
        assertThat(item(page, empty)).hasValueSatisfying(i -> assertThat(i).containsEntry("contains_track", false));
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-06-H7 is_favorite")
    void tellsWhetherItIsAFavorite() {
        ApiResponse page = as(data.owner()).account().myPlaylists(Query.limit(100)).ok();

        assertThat(item(page, data.plPublic())).hasValueSatisfying(i -> assertThat(i).containsEntry("is_favorite", true));
        assertThat(item(page, data.plPrivate())).hasValueSatisfying(i -> assertThat(i).containsEntry("is_favorite", false));
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-06-I1 unknown role")
    void refusesAnUnknownRole() {
        as(data.owner()).account().myPlaylists(Query.of("role", "admin")).unprocessable("invalid_role");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-06-I2 unknown sort")
    void refusesAnUnknownSort() {
        as(data.owner()).account().myPlaylists(Query.of("sort", "random")).unprocessable("invalid_sort");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-06-I3 contains_track of the wrong type")
    void refusesAWrongType() {
        as(data.owner()).account().myPlaylists(Query.of("contains_track", "abc")).badRequest();
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-06-I4 contains_track not positive")
    void refusesANonPositiveTrack() {
        as(data.owner()).account().myPlaylists(Query.of("contains_track", 0)).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-06-I5 paging out of range")
    void refusesPagingOutOfRange() {
        as(data.owner()).account().myPlaylists(Query.limit(0)).status(422);
        as(data.owner()).account().myPlaylists(Query.limit(101)).status(422);
        as(data.owner()).account().myPlaylists(Query.of("offset", -1)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-06-E1 no playlists")
    void listsNothingForANewUser() {
        as(fresh.user()).account().myPlaylists().ok().paged().then()
                .body("items", org.hamcrest.Matchers.empty())
                .body("total", org.hamcrest.Matchers.equalTo(0));
    }

    @Test @Unauth @P2
    @DisplayName("T-ACC-06-U1 no token")
    void needsAToken() {
        anon().account().myPlaylists().unauthorized();
    }
}
