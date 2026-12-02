package com.oggmont.runlist.apitests.cross;

import static org.junit.jupiter.api.Assumptions.assumeTrue;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.config.TestConfig;
import com.oggmont.runlist.apitests.support.fixtures.TestUser;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.P3;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.time.Duration;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * X-09 (and U5): needs the API running with a short access-token TTL, e.g.
 * {@code APP_JWT_ACCESS_TOKEN_TTL=1m} in the API's .env and the same value here. Skipped otherwise.
 */
@Area.Cross
@Feature("X-09 expired token")
@DisplayName("X-09 expired access token")
class ExpiredTokenTest extends ApiTest {

    @Test @Unauth @P3
    @DisplayName("X-09 (U5) an expired access token")
    void refusesAnExpiredToken() throws InterruptedException {
        var ttl = TestConfig.get().shortTokenTtl();
        assumeTrue(ttl.isPresent(), "Set APP_JWT_ACCESS_TOKEN_TTL (shorter than 15m) here and in the API to run X-09");
        TestUser user = fresh.user();
        String token = user.token();

        Thread.sleep(ttl.get().plus(Duration.ofSeconds(65)).toMillis()); // past expiry and the allowed clock skew

        as(Caller.bearer(token, "expired token")).account().me().invalidToken();
    }
}
