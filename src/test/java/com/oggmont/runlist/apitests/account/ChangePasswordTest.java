package com.oggmont.runlist.apitests.account;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.Login;
import com.oggmont.runlist.apitests.support.model.PasswordChange;
import com.oggmont.runlist.apitests.support.model.RefreshToken;
import com.oggmont.runlist.apitests.support.model.TokenPair;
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
@Feature("T-ACC-05 PUT /me/password")
@DisplayName("T-ACC-05 PUT /me/password")
class ChangePasswordTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-ACC-05-H1 change the password")
    void changesThePassword() {
        TestUser user = fresh.user();
        String next = "New-pass-" + data.run();

        as(user).account().changePassword(new PasswordChange(data.password(), next)).noContent();

        anon().auth().login(new Login(user.username(), next)).ok();
        anon().auth().login(new Login(user.username(), data.password())).error(401, "invalid_credentials");
    }

    @Test @Happy @P2
    @DisplayName("T-ACC-05-H2 other sessions are signed out")
    void signsOutOtherSessions() {
        TestUser user = fresh.user();
        TokenPair other = user.anotherSession();

        as(user).account().changePassword(new PasswordChange(data.password(), "New-pass-" + data.run())).noContent();

        anon().auth().refresh(new RefreshToken(other.refreshToken())).error(401, "invalid_grant");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-05-I1 wrong current password")
    void refusesAWrongCurrentPassword() {
        as(fresh.user()).account().changePassword(new PasswordChange("wrong-" + data.run(), "New-pass-" + data.run()))
                .unprocessable("wrong_password");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-05-I2 new password too short")
    void refusesAShortNewPassword() {
        as(fresh.user()).account().changePassword(new PasswordChange(data.password(), "short7c"))
                .invalidFields("new_password");
    }

    @Test @Invalid @P2
    @DisplayName("T-ACC-05-I3 malformed JSON")
    void refusesMalformedJson() {
        as(data.stranger()).account().changePassword(Body.malformed()).badRequest();
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-05-E1 empty object")
    void refusesAnEmptyObject() {
        as(data.stranger()).account().changePassword(Json.object()).validationFailed("current_password", "new_password");
    }

    @Test @Empty @P2
    @DisplayName("T-ACC-05-E2 no body")
    void refusesNoBody() {
        as(data.stranger()).account().changePassword(Body.none()).badRequest();
    }

    @Test @Unauth @P2
    @DisplayName("T-ACC-05-U1 no token")
    void needsAToken() {
        anon().account().changePassword(new PasswordChange("a", "b")).unauthorized();
    }
}
