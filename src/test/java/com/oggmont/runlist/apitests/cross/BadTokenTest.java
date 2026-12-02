package com.oggmont.runlist.apitests.cross;

import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Jwt;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

/** U2 and U3 for every endpoint, data-driven over the §8 inventory. */
@Area.Cross
@Feature("X-01, X-02 bad tokens")
@DisplayName("X-01, X-02 bad tokens on every endpoint")
class BadTokenTest extends ApiTest {

    static java.util.stream.Stream<Endpoint> protectedEndpoints() {
        return Endpoint.protectedOnes();
    }

    static java.util.stream.Stream<Endpoint> publicEndpoints() {
        return Endpoint.publicOnes();
    }

    private ApiResponse send(Endpoint endpoint, Caller caller) {
        return as(caller).raw().send(endpoint.method, "/api/v1" + endpoint.path, spec -> {
            if (endpoint.hasBody()) {
                spec.contentType("application/json").body("{}");
            }
        });
    }

    @Test @Unauth @P2
    @DisplayName("X-00 the inventory has the 74 endpoints of §8")
    void inventoryIsComplete() {
        assertThat(Endpoint.values()).hasSize(74);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("protectedEndpoints")
    @Unauth @P2
    @DisplayName("X-01 (U2) a bad token on every protected endpoint")
    void refusesABadToken(Endpoint endpoint) {
        send(endpoint, Caller.bearer(BAD_TOKEN, "bad token")).invalidToken();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("protectedEndpoints")
    @Unauth @P2
    @DisplayName("X-01 (U3) a tampered token on every protected endpoint")
    void refusesATamperedToken(Endpoint endpoint) {
        send(endpoint, Caller.bearer(Jwt.tamper(data.stranger().token()), "tampered token")).invalidToken();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("publicEndpoints")
    @Unauth @P2
    @DisplayName("X-02 a bad token on public endpoints is checked too (Q-T-08)")
    void checksTokensOnPublicEndpoints(Endpoint endpoint) {
        send(endpoint, Caller.bearer(BAD_TOKEN, "bad token")).invalidToken();
    }
}
