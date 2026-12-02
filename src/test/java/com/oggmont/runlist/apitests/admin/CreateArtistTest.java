package com.oggmont.runlist.apitests.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.Role;
import com.oggmont.runlist.apitests.support.tags.Conflict;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.P3;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("T-ADM-01 POST /admin/artists")
@DisplayName("T-ADM-01 POST /admin/artists")
class CreateArtistTest extends AdminTest {

    @Test @Happy @P1
    @DisplayName("T-ADM-01-H1 create an artist; the slug is generated")
    void createsAnArtist() {
        String unique = unique();

        ApiResponse created = as(admin()).admin()
                .createArtist(Json.object("name", "Test Artist " + unique, "artist_type", "group", "country_code", "MX"))
                .created();

        assertThat(created.location()).isEqualTo("/api/v1/artists/test-artist-" + unique);
        anon().catalog().artist("test-artist-" + unique).ok();
    }

    @Test @Happy @P3
    @DisplayName("T-ADM-01-H2 a curator can write the catalog")
    void aCuratorCanWrite() {
        TestUser curator = fresh.user();
        as(admin()).admin().setRole(curator.username(), Role.CURATOR).ok();

        as(curator).admin().createArtist(Json.object("name", "Curated " + unique())).created();
    }

    @Test @Conflict @P2
    @DisplayName("T-ADM-01-C1 slug taken")
    void slugTaken() {
        as(admin()).admin().createArtist(Json.object("name", "Copy " + unique(), "slug", "the-beatles")).conflict("slug_taken");
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-01-I1 unknown type or country")
    void unknownTypeOrCountry() {
        assertAll(
                () -> as(admin()).admin().createArtist(Json.object("name", "X " + unique(), "artist_type", "bogus")).status(422),
                () -> as(admin()).admin().createArtist(Json.object("name", "X " + unique(), "country_code", "ZZ")).status(422));
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-01-I2 disbanded before formed")
    void disbandedBeforeFormed() {
        as(admin()).admin().createArtist(Json.object("name", "X " + unique(), "formed_year", 2000, "disbanded_year", 1990))
                .status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-01-I3 bad slug, bad URL")
    void badSlugOrUrl() {
        assertAll(
                () -> as(admin()).admin().createArtist(Json.object("name", "X " + unique(), "slug", "Not A Slug")).invalidFields("slug"),
                () -> as(admin()).admin().createArtist(Json.object("name", "X " + unique(), "image_url", "ftp://x")).invalidFields("image_url"));
    }

    @Test @Empty @P2
    @DisplayName("T-ADM-01-E1 empty object, blank name")
    void emptyName() {
        assertAll(
                () -> as(admin()).admin().createArtist(Json.object()).invalidFields("name"),
                () -> as(admin()).admin().createArtist(Json.object("name", "")).invalidFields("name"));
    }

    @Test @Empty @P2
    @DisplayName("T-ADM-01-E2 no body")
    void noBody() {
        as(admin()).admin().createArtist(Body.none()).badRequest();
    }

    @Test @Forbidden @P2
    @DisplayName("T-ADM-01-F1 a listener")
    void listenersCantWrite() {
        as(data.stranger()).admin().createArtist(Json.object("name", "X")).forbidden();
    }

    @Test @Unauth @P2
    @DisplayName("T-ADM-01-U1 no token")
    void needsAToken() {
        anon().admin().createArtist(Json.object("name", "X")).unauthorized();
    }
}
