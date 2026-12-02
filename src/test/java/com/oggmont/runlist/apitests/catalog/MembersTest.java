package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.MEMBER_LIST;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-04 GET /artists/{slug}/members")
@DisplayName("T-CAT-04 GET /artists/{slug}/members")
class MembersTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-04-H1 a band's line-up, one row per stint")
    void listsOneRowPerStint() {
        List<Map<String, Object>> members = anon().catalog().members(Catalog.BAND2).ok().matches(MEMBER_LIST).path("items");

        assertThat(members).filteredOn(m -> "Richard Wright".equals(m.get("name")))
                .extracting(m -> m.get("joined_year"), m -> m.get("left_year"))
                .containsExactlyInAnyOrder(tuple(1965, 1979), tuple(1987, 2008));
        assertThat(members).allSatisfy(m -> assertThat(m).containsKeys("person_id", "name", "roles", "joined_year", "left_year"));
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-04-H2 a solo artist: the person")
    void soloArtist() {
        assertThat(anon().catalog().members(Catalog.SOLO).ok().list("items.name", String.class)).containsExactly("José José");
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-04-N1 unknown artist")
    void unknownArtist() {
        anon().catalog().members(data.missing()).notFound();
    }
}
