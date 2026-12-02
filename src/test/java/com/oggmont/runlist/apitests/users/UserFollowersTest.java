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
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Users
@Feature("T-USR-04 GET /users/{username}/followers")
@DisplayName("T-USR-04 GET /users/{username}/followers")
class UserFollowersTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-USR-04-H1 who follows a user, newest first")
    void listsFollowersNewestFirst() {
        List<String> followers = anon().users().followers(data.owner().username(), Query.limit(100)).ok()
                .matches(USER_CARD_PAGE).paged(100, 0)
                .list("items.username", String.class);

        assertThat(followers).contains(data.stranger().username(), data.editor().username());
        assertThat(followers.indexOf(data.stranger().username()))
                .as("stranger followed after editor, so comes first")
                .isLessThan(followers.indexOf(data.editor().username()));
    }

    @Test @NotFound @P2
    @DisplayName("T-USR-04-N1 unknown user")
    void unknownUser() {
        anon().users().followers(data.missing(), Query.none()).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-USR-04-I1 paging out of range")
    void pagingOutOfRange() {
        anon().users().followers(data.owner().username(), Query.limit(101)).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-USR-04-E1 no followers")
    void noFollowers() {
        anon().users().followers(fresh.user().username(), Query.none()).ok().then().body("items", empty());
    }
}
