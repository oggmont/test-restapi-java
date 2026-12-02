package com.oggmont.runlist.apitests.library;

import static org.hamcrest.Matchers.equalTo;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Library
@Feature("T-LIB-07 DELETE /me/albums/{album_id}")
@DisplayName("T-LIB-07 DELETE /me/albums/{album_id}")
class RemoveSavedAlbumTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-LIB-07-H1 remove a saved album")
    void removesASavedAlbum() {
        TestUser user = fresh.user();
        as(user).library().saveAlbum(catalog().albumId()).noContent();

        as(user).library().removeAlbum(catalog().albumId()).noContent();

        as(user).catalog().album(catalog().albumId()).ok().then().body("is_saved_by_me", equalTo(false));
    }

    @Test @Happy @P2
    @DisplayName("T-LIB-07-H2 idempotent: an album that isn't saved")
    void isIdempotent() {
        as(fresh.user()).library().removeAlbum(catalog().albumId()).noContent();
    }

    @Test @NotFound @P2
    @DisplayName("T-LIB-07-N1 unknown album")
    void unknownAlbum() {
        as(data.stranger()).library().removeAlbum(MISSING_ID).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-LIB-07-I1 wrong type")
    void wrongType() {
        as(data.stranger()).library().removeAlbum("abc").badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-LIB-07-U1 no token")
    void needsAToken() {
        anon().library().removeAlbum(catalog().albumId()).unauthorized();
    }
}
