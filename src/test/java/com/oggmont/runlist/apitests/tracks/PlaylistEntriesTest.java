package com.oggmont.runlist.apitests.tracks;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PLAYLIST_TRACKS_PAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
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

@Area.Tracks
@Feature("T-PLT-01 GET /playlists/{id}/tracks")
@DisplayName("T-PLT-01 GET /playlists/{id}/tracks")
class PlaylistEntriesTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PLT-01-H1 entries in order, anon")
    void listsEntriesInOrder() {
        ApiResponse entries = anon().tracks().list(data.plPublic().id()).ok().matches(PLAYLIST_TRACKS_PAGE).paged();

        Playlists.assertContiguous(entries);
        assertThat(entries.intPath("playlist_id")).isEqualTo(data.plPublic().id());
        assertThat(entries.ids("items.track.track_id")).containsExactlyElementsOf(catalog().firstThree());
        entries.then()
                .body("items.added_by.username", everyItem(equalTo(data.owner().username())))
                .body("items.track", everyItem(not(hasKey("is_liked"))));
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-01-H2 is_liked with a token")
    void tellsWhichTracksAreLiked() {
        TestUser user = fresh.user();
        as(user).library().like(catalog().t1()).noContent();

        List<Map<String, Object>> tracks = as(user).tracks().list(data.plPublic().id()).ok().path("items.track");

        assertThat(tracks).extracting(t -> t.get("is_liked")).containsExactly(true, false, false);
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-01-H3 paging")
    void pages() {
        anon().tracks().list(data.plPublic().id(), Query.limit(2)).ok().paged(2, 0).then()
                .body("items.size()", equalTo(2))
                .body("total", equalTo(3));
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-01-H4 keyset cursor")
    void continuesAfterAPosition() {
        anon().tracks().list(data.plPublic().id(), Query.of("after_position", 1)).ok()
                .then().body("items[0].position", equalTo(2));
    }

    @Test @Happy @P2
    @DisplayName("T-PLT-01-H5 a viewer opens private entries")
    void aViewerOpensPrivateEntries() {
        as(data.viewer()).tracks().list(data.plShared().id()).ok();
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-01-N2 private, anon or stranger")
    void hidesPrivateEntries() {
        assertAll(
                () -> anon().tracks().list(data.plPrivate().id()).hidden(),
                () -> as(data.stranger()).tracks().list(data.plPrivate().id()).hidden());
    }

    @Test @NotFound @P2
    @DisplayName("T-PLT-01-N1 unknown ID")
    void unknownId() {
        anon().tracks().list(MISSING_ID).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-01-I1 wrong type")
    void wrongType() {
        assertAll(
                () -> anon().tracks().list("abc").badRequest(),
                () -> anon().tracks().list(data.plPublic().id(), Query.of("after_position", "abc")).badRequest());
    }

    @Test @Invalid @P2
    @DisplayName("T-PLT-01-I2 out of range")
    void outOfRange() {
        assertAll(
                () -> anon().tracks().list(data.plPublic().id(), Query.of("after_position", -1)).status(422),
                () -> anon().tracks().list(data.plPublic().id(), Query.limit(0)).status(422));
    }

    @Test @Empty @P2
    @DisplayName("T-PLT-01-E1 an empty playlist")
    void anEmptyPlaylist() {
        PlaylistRef empty = fresh.playlist(data.owner(), List.of());

        as(data.owner()).tracks().list(empty.id()).ok().then()
                .body("items", empty())
                .body("total", equalTo(0));
    }
}
