package com.oggmont.runlist.apitests.account;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.MY_PROFILE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.nullValue;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Account
@Feature("T-ACC-03 PATCH /me")
@DisplayName("T-ACC-03 PATCH /me")
class UpdateMeTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-ACC-03-H1 change the bio")
    void changesTheBio() {
        TestUser user = fresh.user();

        as(user).account().update(Json.object("bio", "Road trips and boleros.")).ok().matches(MY_PROFILE).then()
                .body("bio", equalTo("Road trips and boleros."))
                .body("display_name", equalTo(user.username()));
        as(user).account().me().ok().then().body("bio", equalTo("Road trips and boleros."));
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-03-H2 change several fields")
    void changesSeveralFields() {
        TestUser user = fresh.user();

        as(user).account().update(Json.object(
                        "display_name", "New Name " + data.run(),
                        "avatar_url", "https://example.com/a.png",
                        "country_code", "mx"))
                .ok().then()
                .body("display_name", equalTo("New Name " + data.run()))
                .body("avatar_url", equalTo("https://example.com/a.png"))
                .body("country_code", equalTo("MX"));
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-03-H3 null clears a nullable field")
    void nullClearsTheBio() {
        TestUser user = fresh.user();
        as(user).account().update(Json.object("bio", "Something")).ok();

        as(user).account().update(Json.object("bio", null)).ok().then().body("bio", nullValue());
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-03-I1 the username can't change")
    void refusesAUsernameChange() {
        as(fresh.user()).account().update(Json.object("username", "t" + data.run() + ".new"))
                .unprocessable("username_immutable");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-03-I2 avatar_url not http(s)")
    void refusesANonHttpAvatar() {
        as(fresh.user()).account().update(Json.object("avatar_url", "ftp://example.com/a.png")).invalidFields("avatar_url");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-03-I3 too long: display_name 81, bio 2001 characters")
    void refusesTooLongValues() {
        TestUser user = fresh.user();
        as(user).account().update(Json.object("display_name", repeat('x', 81))).invalidFields("display_name");
        as(user).account().update(Json.object("bio", repeat('x', 2001))).invalidFields("bio");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-03-I4 unknown country")
    void refusesAnUnknownCountry() {
        as(fresh.user()).account().update(Json.object("country_code", "ZZ")).unprocessable("unknown_country");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-03-I5 malformed JSON")
    void refusesMalformedJson() {
        as(data.stranger()).account().update(Body.malformed()).badRequest();
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-03-E1 blank or null display name (ACC-13)")
    void refusesABlankDisplayName() {
        TestUser user = fresh.user();
        as(user).account().update(Json.object("display_name", "  ")).invalidFields("display_name");
        as(user).account().update(Json.object("display_name", null)).invalidFields("display_name");
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-03-E2 empty object leaves the profile unchanged (Q-T-01)")
    void anEmptyObjectChangesNothing() {
        TestUser user = fresh.user();
        ApiResponse before = as(user).account().me().ok();

        ApiResponse after = as(user).account().update(Json.object()).ok();

        assertThat(after.tree()).isEqualTo(before.tree());
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-03-E3 no body")
    void refusesNoBody() {
        as(data.stranger()).account().update(Body.none()).badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-ACC-03-U1 no token")
    void needsAToken() {
        anon().account().update(Json.object("bio", "x")).unauthorized();
    }
}
