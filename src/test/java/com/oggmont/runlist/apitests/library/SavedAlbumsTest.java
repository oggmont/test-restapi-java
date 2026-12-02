package com.oggmont.runlist.apitests.library;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.SAVED_ALBUM_PAGE;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Library
@Feature("T-LIB-05 GET /me/albums")
@DisplayName("T-LIB-05 GET /me/albums")
class SavedAlbumsTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-LIB-05-H1 saved albums")
    void listsSavedAlbums() {
        TestUser user = fresh.user();
        as(user).library().saveAlbum(catalog().albumId()).noContent();

        as(user).library().savedAlbums(Query.none()).ok().matches(SAVED_ALBUM_PAGE).paged().then()
                .body("items[0].album.album_id", equalTo(catalog().albumId()))
                .body("items[0].album.title", equalTo("Abbey Road"))
                .body("items[0].saved_at", notNullValue());
    }

    @Test @Invalid @P2
    @DisplayName("T-LIB-05-I1 paging out of range")
    void pagingOutOfRange() {
        as(data.stranger()).library().savedAlbums(Query.limit(101)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-LIB-05-E1 nothing saved")
    void nothingSaved() {
        as(fresh.user()).library().savedAlbums(Query.none()).ok().then().body("items", empty());
    }

    @Test @Unauth @P2
    @DisplayName("T-LIB-05-U1 no token")
    void needsAToken() {
        anon().library().savedAlbums(Query.none()).unauthorized();
    }
}
