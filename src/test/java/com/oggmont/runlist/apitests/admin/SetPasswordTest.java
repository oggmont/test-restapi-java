package com.oggmont.runlist.apitests.admin;

import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.Login;
import com.oggmont.runlist.apitests.support.model.RefreshToken;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("T-ADMU-02 PUT /admin/users/{username}/password")
@DisplayName("T-ADMU-02 PUT /admin/users/{username}/password")
class SetPasswordTest extends AdminTest {

    @Test @Happy @P1
    @DisplayName("T-ADMU-02-H1 set a password: the account is signed out everywhere")
    void setsAPassword() {
        TestUser user = fresh.user();
        String next = "Reset-pass-" + data.run();

        as(admin()).admin().setPassword(user.username(), Json.object("password", next)).noContent();

        anon().auth().login(new Login(user.username(), next)).ok();
        anon().auth().refresh(new RefreshToken(user.refreshToken())).error(401, "invalid_grant");
    }

    @Test @Invalid @P2
    @DisplayName("T-ADMU-02-I1 too short")
    void tooShort() {
        as(admin()).admin().setPassword(fresh.user().username(), Json.object("password", "short7c")).invalidFields("password");
    }

    @Test @NotFound @P2
    @DisplayName("T-ADMU-02-N1 unknown user")
    void unknownUser() {
        as(admin()).admin().setPassword(data.missing(), Json.object("password", "Long-enough-1")).status(404);
    }

    @Test @Empty @P2
    @DisplayName("T-ADMU-02-E1 empty object")
    void emptyObject() {
        as(admin()).admin().setPassword(fresh.user().username(), Json.object()).status(422);
    }

    @Test @Forbidden @P2
    @DisplayName("T-ADMU-02-F1 a listener")
    void listenersCant() {
        as(data.stranger()).admin().setPassword(data.stranger().username(), Json.object("password", "Long-enough-1")).forbidden();
    }

    @Test @Unauth @P2
    @DisplayName("T-ADMU-02-U1 no token")
    void needsAToken() {
        anon().admin().setPassword(data.stranger().username(), Json.object("password", "Long-enough-1")).unauthorized();
    }
}
