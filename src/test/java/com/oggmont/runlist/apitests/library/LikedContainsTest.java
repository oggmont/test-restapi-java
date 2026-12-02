package com.oggmont.runlist.apitests.library;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.CONTAINS_MAP;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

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
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;

@Area.Library
@Feature("T-LIB-04 GET /me/tracks/contains")
@DisplayName("T-LIB-04 GET /me/tracks/contains?ids=")
class LikedContainsTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-LIB-04-H1 liked or not, per ID")
    void answersPerId() {
        TestUser user = fresh.user();
        as(user).library().like(catalog().t1()).noContent();
        String ids = catalog().firstThree().stream().map(String::valueOf).collect(Collectors.joining(","));

        Map<String, Boolean> liked = as(user).library().contains(Query.of("ids", ids)).ok().matches(CONTAINS_MAP)
                .as(new TypeReference<Map<String, Boolean>>() { });

        assertThat(liked).containsExactlyInAnyOrderEntriesOf(Map.of(
                String.valueOf(catalog().t1()), true,
                String.valueOf(catalog().t2()), false,
                String.valueOf(catalog().t3()), false));
    }

    @Test @Happy @P2
    @DisplayName("T-LIB-04-H2 unknown IDs answer false")
    void unknownIdsAreFalse() {
        Map<String, Boolean> liked = as(data.stranger()).library().contains(Query.of("ids", MISSING_ID)).ok()
                .as(new TypeReference<Map<String, Boolean>>() { });

        assertThat(liked).containsExactlyEntriesOf(Map.of(String.valueOf(MISSING_ID), false));
    }

    @Test @Invalid @P2
    @DisplayName("T-LIB-04-I1 wrong type")
    void wrongType() {
        as(data.stranger()).library().contains(Query.of("ids", "abc")).badRequest();
    }

    @Test @Invalid @P2
    @DisplayName("T-LIB-04-I2 not positive")
    void notPositive() {
        as(data.stranger()).library().contains(Query.of("ids", 0)).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-LIB-04-I3 too many: 101 IDs")
    void tooMany() {
        String ids = IntStream.rangeClosed(1, 101).mapToObj(String::valueOf).collect(Collectors.joining(","));

        as(data.stranger()).library().contains(Query.of("ids", ids)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-LIB-04-E1 empty or missing")
    void emptyOrMissing() {
        assertAll(
                () -> as(data.stranger()).library().contains(Query.of("ids", "")).status(422),
                () -> as(data.stranger()).library().contains(Query.none()).badRequest());
    }

    @Test @Unauth @P2
    @DisplayName("T-LIB-04-U1 no token")
    void needsAToken() {
        anon().library().contains(Query.of("ids", 1)).unauthorized();
    }
}
