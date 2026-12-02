package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ALBUM_DETAIL;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-06 GET /albums/{id}")
@DisplayName("T-CAT-06 GET /albums/{id}")
class AlbumTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-06-H1 album by ID: the same body as by URL")
    void findsTheAlbumById() {
        ApiResponse byId = anon().catalog().album(catalog().albumId()).ok().matches(ALBUM_DETAIL);

        byId.then().body("$", not(hasKey("is_saved_by_me")));
        assertThat(byId.tree()).isEqualTo(anon().catalog().artistAlbum(Catalog.BAND, Catalog.ALBUM_SLUG).ok().tree());
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-06-H2 with a token, after saving it")
    void tellsWhetherItIsSaved() {
        TestUser user = fresh.user();
        as(user).library().saveAlbum(catalog().albumId()).noContent();

        as(user).catalog().album(catalog().albumId()).ok().then().body("is_saved_by_me", equalTo(true));
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-06-N1 unknown ID")
    void unknownId() {
        anon().catalog().album(MISSING_ID).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-06-I1 wrong type")
    void wrongType() {
        anon().catalog().album("abc").badRequest();
    }
}
