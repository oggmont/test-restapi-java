package com.oggmont.runlist.apitests.auth;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.TOKEN_PAIR;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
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
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Auth
@Feature("T-AUTH-02 POST /auth/refresh")
@DisplayName("T-AUTH-02 POST /auth/refresh")
class RefreshTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-AUTH-02-H1 exchange a refresh token")
    void exchangesARefreshToken() {
        TestUser user = fresh.user();
        String old = user.refreshToken();

        ApiResponse refreshed = anon().auth().refresh(new RefreshToken(old)).ok().matches(TOKEN_PAIR);

        assertThat(refreshed.string("refresh_token")).isNotBlank().isNotEqualTo(old);
        assertThat(refreshed.header("Cache-Control")).contains("no-store");
    }

    @Test @Happy @P2
    @DisplayName("T-AUTH-02-H2 the new access token works")
    void theNewAccessTokenWorks() {
        TestUser user = fresh.user();
        String access = anon().auth().refresh(new RefreshToken(user.refreshToken())).ok().string("access_token");

        as(Caller.bearer(access, user.username())).account().me().ok();
    }

    @Test @Invalid @P2
    @DisplayName("T-AUTH-02-I1 reusing a used token revokes the whole family (AUTH-15)")
    void reuseRevokesTheFamily() {
        TestUser user = fresh.user();
        String old = user.refreshToken();
        String rotated = anon().auth().refresh(new RefreshToken(old)).ok().string("refresh_token");

        anon().auth().refresh(new RefreshToken(old)).error(401, "invalid_grant");
        anon().auth().refresh(new RefreshToken(rotated)).error(401, "invalid_grant");
    }

    @Test @Invalid @P2
    @DisplayName("T-AUTH-02-I2 unknown token")
    void refusesAnUnknownToken() {
        anon().auth().refresh(new RefreshToken("abc")).error(401, "invalid_grant");
    }

    @Test @Invalid @P2
    @DisplayName("T-AUTH-02-I3 an access token instead of a refresh token")
    void refusesAnAccessToken() {
        TestUser user = fresh.user();

        anon().auth().refresh(new RefreshToken(user.token())).error(401, "invalid_grant");
    }

    @Test @Invalid @P2
    @DisplayName("T-AUTH-02-I4 a token after logout")
    void refusesATokenAfterLogout() {
        TestUser user = fresh.user();
        anon().auth().logout(new RefreshToken(user.refreshToken())).noContent();

        anon().auth().refresh(new RefreshToken(user.refreshToken())).error(401, "invalid_grant");
    }

    @Test @Invalid @P2
    @DisplayName("T-AUTH-02-I5 malformed JSON")
    void refusesMalformedJson() {
        anon().auth().refresh(Body.malformed()).badRequest();
    }

    @Test @Empty @P2
    @DisplayName("T-AUTH-02-E1 empty object")
    void refusesAnEmptyObject() {
        anon().auth().refresh(Json.object()).validationFailed("refresh_token");
    }

    @Test @Empty @P2
    @DisplayName("T-AUTH-02-E2 blank token")
    void refusesABlankToken() {
        anon().auth().refresh(new RefreshToken("")).validationFailed();
    }

    @Test @Empty @P2
    @DisplayName("T-AUTH-02-E3 no body")
    void refusesNoBody() {
        anon().auth().refresh(Body.none()).badRequest();
    }
}
