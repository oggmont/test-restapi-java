package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.TRACK_SAMPLE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-09 GET /tracks/random")
@DisplayName("T-CAT-09 GET /tracks/random")
class RandomTracksTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-09-H1 20 distinct random tracks, no total")
    void picks20DistinctTracks() {
        List<Integer> ids = anon().catalog().randomTracks(Query.none()).ok().matches(TRACK_SAMPLE).ids("items.track_id");

        assertThat(ids).hasSize(20).doesNotHaveDuplicates();
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-09-H2 limit")
    void honorsTheLimit() {
        assertThat(anon().catalog().randomTracks(Query.limit(5)).ok().ids("items.track_id")).hasSize(5);
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-09-H3 exclude")
    void excludesTracks() {
        assertThat(anon().catalog().randomTracks(Query.of("limit", 50, "exclude", catalog().t1() + "," + catalog().t2())).ok()
                .ids("items.track_id"))
                .doesNotContain(catalog().t1(), catalog().t2());
    }

    @Test @Happy @P2
    @DisplayName("T-CAT-09-H4 is_liked with a token")
    void tellsWhichAreLiked() {
        List<Map<String, Object>> items = as(fresh.user()).catalog().randomTracks(Query.none()).ok().path("items");

        assertThat(items).allSatisfy(t -> assertThat(t).containsKey("is_liked"));
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-09-I1 limit out of range")
    void limitOutOfRange() {
        assertAll(
                () -> anon().catalog().randomTracks(Query.limit(0)).status(422),
                () -> anon().catalog().randomTracks(Query.limit(101)).status(422));
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-09-I2 wrong type")
    void wrongType() {
        assertAll(
                () -> anon().catalog().randomTracks(Query.limit("abc")).badRequest(),
                () -> anon().catalog().randomTracks(Query.of("exclude", "abc")).badRequest());
    }

    @Test @Empty @P2
    @DisplayName("T-CAT-09-E1 empty exclude")
    void emptyExclude() {
        anon().catalog().randomTracks(Query.of("exclude", "")).ok();
    }
}
