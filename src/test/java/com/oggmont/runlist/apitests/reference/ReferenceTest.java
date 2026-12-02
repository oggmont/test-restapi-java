package com.oggmont.runlist.apitests.reference;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.REFERENCE_LIST;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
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
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Area.Reference
@Feature("T-REF-01 GET /reference/{name}")
@DisplayName("T-REF-01 GET /reference/{name}")
class ReferenceTest extends ApiTest {

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"countries", "artist-types", "album-types", "artist-roles", "credit-roles",
            "playlist-visibilities", "playlist-roles"})
    @Happy @P1
    @DisplayName("T-REF-01-H1 every list")
    void servesEveryList(String name) {
        ApiResponse list = anon().search().reference(name).ok().matches(REFERENCE_LIST);

        assertThat(list.header("Cache-Control")).contains("max-age");
    }

    @Test @Happy @P2
    @DisplayName("T-REF-01-H2 known values")
    void servesKnownValues() {
        assertThat(anon().search().reference("playlist-visibilities").ok().list("code", String.class))
                .contains("public", "unlisted", "private");
        assertThat(anon().search().reference("playlist-roles").ok().list("code", String.class))
                .contains("editor", "viewer");
    }

    @Test @NotFound @P2
    @DisplayName("T-REF-01-N1 unknown list")
    void unknownList() {
        anon().search().reference(data.missing()).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-REF-01-I1 wrong case")
    void wrongCase() {
        anon().search().reference("COUNTRIES").status(404);
    }
}
