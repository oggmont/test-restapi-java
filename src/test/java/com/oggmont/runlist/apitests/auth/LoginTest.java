package com.oggmont.runlist.apitests.auth;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.TOKEN_PAIR;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Jwt;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.Login;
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
import tools.jackson.databind.JsonNode;

@Area.Auth
@Feature("T-AUTH-01 POST /auth/login")
@DisplayName("T-AUTH-01 POST /auth/login")
class LoginTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-AUTH-01-H1 log in with the username")
    void logsInWithTheUsername() {
        TestUser user = fresh.user();

        ApiResponse login = anon().auth().login(new Login(user.username(), data.password()))
                .ok()
                .matches(TOKEN_PAIR);

        assertThat(login.string("token_type")).isEqualTo("Bearer");
        assertThat(login.intPath("expires_in")).isEqualTo(900);
        assertThat(login.string("refresh_token")).isNotBlank();
        assertThat(login.header("Cache-Control")).contains("no-store");
        assertThat(login.header("Pragma")).isEqualTo("no-cache");
    }

    @Test @Happy @P2
    @DisplayName("T-AUTH-01-H1b the refresh token's lifetime is refresh_expires_in, 14 days")
    void tellsTheRefreshLifetime() {
        TestUser user = fresh.user();

        anon().auth().login(new Login(user.username(), data.password())).ok()
                .then().body("refresh_expires_in", org.hamcrest.Matchers.equalTo(1_209_600));
    }

    @Test @Happy @P2
    @DisplayName("T-AUTH-01-H2 log in with the email")
    void logsInWithTheEmail() {
        TestUser user = fresh.user();

        anon().auth().login(new Login(user.email(), data.password())).ok().matches(TOKEN_PAIR);
    }

    @Test @Happy @P2
    @DisplayName("T-AUTH-01-H3 the access token works")
    void theAccessTokenWorks() {
        TestUser user = fresh.user();
        String token = anon().auth().login(new Login(user.username(), data.password())).ok().string("access_token");

        as(Caller.bearer(token, user.username())).account().me().ok()
                .then().body("username", org.hamcrest.Matchers.equalTo(user.username()));
    }

    @Test @Happy @P3
    @DisplayName("T-AUTH-01-H4 the JWT has the documented header and claims")
    void hasTheDocumentedClaims() {
        TestUser user = fresh.user();
        String token = anon().auth().login(new Login(user.username(), data.password())).ok().string("access_token");

        Jwt jwt = Jwt.decode(token);
        assertThat(jwt.header().get("alg").asString()).isEqualTo("HS256");
        JsonNode claims = jwt.claims();
        assertThat(claims.propertyNames()).contains("sub", "iss", "aud", "iat", "nbf", "exp", "jti");
        assertThat(claims.get("exp").asLong() - claims.get("iat").asLong()).isEqualTo(900);
        assertThat(claims.get("preferred_username").asString()).isEqualTo(user.username());
    }

    @Test @Invalid @P2
    @DisplayName("T-AUTH-01-I1 wrong password")
    void refusesAWrongPassword() {
        TestUser user = fresh.user();

        anon().auth().login(new Login(user.username(), "wrong-" + data.run())).error(401, "invalid_credentials");
    }

    @Test @Invalid @P2
    @DisplayName("T-AUTH-01-I2 unknown user: the same answer as a wrong password")
    void refusesAnUnknownUserLikeAWrongPassword() {
        TestUser user = fresh.user();
        ApiResponse wrongPassword = anon().auth().login(new Login(user.username(), "wrong-" + data.run()));

        ApiResponse unknownUser = anon().auth().login(new Login(data.missing(), data.password()))
                .error(401, "invalid_credentials");

        assertThat(unknownUser.tree()).isEqualTo(wrongPassword.tree());
    }

    @Test @Invalid @P2
    @DisplayName("T-AUTH-01-I3 malformed JSON")
    void refusesMalformedJson() {
        anon().auth().login(Body.malformed()).badRequest();
    }

    @Test @Empty @P2
    @DisplayName("T-AUTH-01-E1 empty object")
    void refusesAnEmptyObject() {
        anon().auth().login(Json.object()).validationFailed("username", "password");
    }

    @Test @Empty @P2
    @DisplayName("T-AUTH-01-E2 blank strings")
    void refusesBlankStrings() {
        anon().auth().login(new Login("", "  ")).validationFailed();
    }

    @Test @Empty @P2
    @DisplayName("T-AUTH-01-E3 no body")
    void refusesNoBody() {
        anon().auth().login(Body.none()).badRequest();
    }
}
