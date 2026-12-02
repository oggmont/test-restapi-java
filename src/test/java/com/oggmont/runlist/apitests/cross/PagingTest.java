package com.oggmont.runlist.apitests.cross;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.api.Api;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.fixtures.TestData;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import java.util.function.BiFunction;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** X-08: the paging rules, data-driven over every paged list. */
@Area.Cross
@Feature("X-08 paging")
@DisplayName("X-08 paging rules on every paged list")
class PagingTest extends ApiTest {

    enum PagedList {
        ARTISTS((d, q) -> Api.anon().catalog().artists(q)),
        ARTIST_ALBUMS((d, q) -> Api.anon().catalog().artistAlbums(Catalog.BAND, q)),
        GENRE_ALBUMS((d, q) -> Api.anon().catalog().genreAlbums(d.catalog().genreId(), q)),
        SONG_SEARCH((d, q) -> Api.anon().catalog().searchTracks(q.and("q", "daft"))),
        USER_PLAYLISTS((d, q) -> Api.anon().users().playlists(d.owner().username(), q)),
        USER_FOLLOWERS((d, q) -> Api.anon().users().followers(d.owner().username(), q)),
        USER_FOLLOWING((d, q) -> Api.anon().users().following(d.stranger().username(), q)),
        PLAYLIST_TRACKS((d, q) -> Api.anon().tracks().list(d.plPublic().id(), q)),
        PLAYLIST_FOLLOWERS((d, q) -> Api.anon().follows().playlistFollowers(d.plPublic().id(), q)),
        MY_PLAYLISTS((d, q) -> Api.as(d.stranger()).account().myPlaylists(q)),
        MY_FEED((d, q) -> Api.as(d.stranger()).account().feed(q)),
        MY_TRACKS((d, q) -> Api.as(d.stranger()).library().likedTracks(q)),
        MY_ALBUMS((d, q) -> Api.as(d.stranger()).library().savedAlbums(q)),
        MY_ARTISTS((d, q) -> Api.as(d.stranger()).follows().followedArtists(q)),
        MY_FAVORITES((d, q) -> Api.as(d.stranger()).follows().favorites(q));

        private final BiFunction<TestData, Query, ApiResponse> fetch;

        PagedList(BiFunction<TestData, Query, ApiResponse> fetch) {
            this.fetch = fetch;
        }
    }

    private ApiResponse fetch(PagedList list, Query query) {
        return list.fetch.apply(data, query);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(PagedList.class)
    @Happy @P2
    @DisplayName("X-08 no parameters: limit 20, offset 0")
    void defaults(PagedList list) {
        fetch(list, Query.none()).ok().paged(20, 0);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(PagedList.class)
    @Happy @P2
    @DisplayName("X-08 limit=100 is accepted")
    void acceptsTheMaximum(PagedList list) {
        fetch(list, Query.limit(100)).ok().paged(100, 0);
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(PagedList.class)
    @Invalid @P2
    @DisplayName("X-08 limit=0, limit=101, offset=-1: 422")
    void refusesOutOfRange(PagedList list) {
        org.junit.jupiter.api.Assertions.assertAll(
                () -> fetch(list, Query.limit(0)).status(422),
                () -> fetch(list, Query.limit(101)).status(422),
                () -> fetch(list, Query.of("offset", -1)).status(422));
    }

    @ParameterizedTest(name = "{0}")
    @EnumSource(PagedList.class)
    @Invalid @P2
    @DisplayName("X-08 limit=abc: 400")
    void refusesAWrongType(PagedList list) {
        fetch(list, Query.limit("abc")).badRequest();
    }
}
