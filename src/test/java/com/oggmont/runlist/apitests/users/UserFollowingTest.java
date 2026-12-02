package com.oggmont.runlist.apitests.users;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.USER_CARD_PAGE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Users
@Feature("T-USR-05 GET /users/{username}/following")
@DisplayName("T-USR-05 GET /users/{username}/following")
class UserFollowingTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-USR-05-H1 whom a user follows")
    void listsFollowedUsers() {
        assertThat(anon().users().following(data.stranger().username(), Query.none()).ok()
                .matches(USER_CARD_PAGE).paged()
                .list("items.username", String.class))
                .contains(data.owner().username());
    }

    @Test @NotFound @P2
    @DisplayName("T-USR-05-N1 unknown user")
    void unknownUser() {
        anon().users().following(data.missing(), Query.none()).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-USR-05-I1 paging out of range")
    void pagingOutOfRange() {
        anon().users().following(data.stranger().username(), Query.of("offset", -1)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-USR-05-E1 follows nobody")
    void followsNobody() {
        anon().users().following(fresh.user().username(), Query.none()).ok().then().body("items", empty());
    }
}
