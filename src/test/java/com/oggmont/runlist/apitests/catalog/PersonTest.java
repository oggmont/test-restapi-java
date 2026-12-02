package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PERSON_DETAIL;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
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
@Feature("T-CAT-13 GET /people/{id}")
@DisplayName("T-CAT-13 GET /people/{id}")
class PersonTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-13-H1 person page: bands and songwriting credits")
    void showsThePerson() {
        ApiResponse person = anon().catalog().person(catalog().personId()).ok().matches(PERSON_DETAIL);

        assertThat(person.string("name")).isEqualTo("George Harrison");
        assertThat(person.list("bands.artist.slug", String.class)).contains(Catalog.BAND);
        assertThat(person.list("credits.title", String.class)).contains("Something");
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-13-N1 unknown person")
    void unknownPerson() {
        anon().catalog().person(MISSING_ID).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-13-I1 wrong type")
    void wrongType() {
        anon().catalog().person("abc").badRequest();
    }
}
