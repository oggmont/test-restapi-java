package com.oggmont.runlist.apitests.users;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.USER_PROFILE;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Users
@Feature("T-USR-01 GET /users/{username}")
@DisplayName("T-USR-01 GET /users/{username}")
class UserProfileTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-USR-01-H1 public profile, anon: no email, no is_followed_by_me")
    void showsThePublicProfile() {
        anon().users().profile(data.owner().username()).ok().matches(USER_PROFILE).then()
                .body("username", equalTo(data.owner().username()))
                .body("$", not(hasKey("email")))
                .body("$", not(hasKey("is_followed_by_me")));
    }

    @Test @Happy @P2
    @DisplayName("T-USR-01-H2 is_followed_by_me with a token")
    void tellsWhetherTheCallerFollows() {
        as(data.stranger()).users().profile(data.owner().username()).ok().then().body("is_followed_by_me", equalTo(true));
        as(data.viewer()).users().profile(data.owner().username()).ok().then().body("is_followed_by_me", equalTo(false));
    }

    @Test @NotFound @P2
    @DisplayName("T-USR-01-N1 unknown user")
    void unknownUser() {
        anon().users().profile(data.missing()).notFound();
    }

    @Test @Invalid @P2
    @DisplayName("T-USR-01-I1 a username that can't exist")
    void impossibleUsername() {
        anon().users().profile("BAD NAME").notFound();
    }
}
