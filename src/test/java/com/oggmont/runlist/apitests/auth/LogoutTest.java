package com.oggmont.runlist.apitests.auth;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.RefreshToken;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.P3;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Auth
@Feature("T-AUTH-03 POST /auth/logout")
@DisplayName("T-AUTH-03 POST /auth/logout")
class LogoutTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-AUTH-03-H1 end a session")
    void endsASession() {
        TestUser user = fresh.user();

        anon().auth().logout(new RefreshToken(user.refreshToken())).noContent();

        anon().auth().refresh(new RefreshToken(user.refreshToken())).error(401, "invalid_grant");
    }

    @Test @Happy @P2
    @DisplayName("T-AUTH-03-H2 an unknown token is ignored")
    void ignoresAnUnknownToken() {
        anon().auth().logout(new RefreshToken("abc")).noContent();
    }

    @Test @Happy @P3
    @DisplayName("T-AUTH-03-H3 the access token still works until it expires")
    void theAccessTokenOutlivesTheSession() {
        TestUser user = fresh.user();
        String access = user.token();

        anon().auth().logout(new RefreshToken(user.refreshToken())).noContent();

        as(Caller.bearer(access, user.username())).account().me().ok();
    }

    @Test @Invalid @P2
    @DisplayName("T-AUTH-03-I1 malformed JSON")
    void refusesMalformedJson() {
        anon().auth().logout(Body.malformed()).badRequest();
    }

    @Test @Empty @P2
    @DisplayName("T-AUTH-03-E1 empty object")
    void refusesAnEmptyObject() {
        anon().auth().logout(Json.object()).validationFailed("refresh_token");
    }

    @Test @Empty @P2
    @DisplayName("T-AUTH-03-E2 no body")
    void refusesNoBody() {
        anon().auth().logout(Body.none()).badRequest();
    }
}
