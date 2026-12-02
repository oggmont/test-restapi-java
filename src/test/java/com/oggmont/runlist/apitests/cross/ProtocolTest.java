package com.oggmont.runlist.apitests.cross;

import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.KnownIssue;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import io.qameta.allure.Issue;
import io.restassured.http.Method;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Cross
@Feature("X-03 to X-07 protocol")
@DisplayName("X-03 to X-07 routes, versions, methods and media types")
class ProtocolTest extends ApiTest {

    @Test @NotFound @P2 @KnownIssue @Issue("F-04")
    @DisplayName("X-03 unknown endpoint")
    void unknownEndpoint() {
        anon().raw().send(Method.GET, "/api/v1/nothing-here").notFound();
    }

    @Test @NotFound @P2
    @DisplayName("X-03b unknown endpoint, with a token")
    void unknownEndpointWithAToken() {
        as(data.stranger()).raw().send(Method.GET, "/api/v1/nothing-here").notFound();
    }

    @Test @Invalid @P2
    @DisplayName("X-04 API versions (GEN-02)")
    void apiVersions() {
        assertAll(
                () -> anon().raw().send(Method.GET, "/api/v2/artists").badRequest(),
                () -> anon().raw().send(Method.GET, "/api/1/artists").ok(),
                () -> anon().raw().send(Method.GET, "/api/1.0/artists").ok());
    }

    @Test @Invalid @P2 @KnownIssue @Issue("F-04")
    @DisplayName("X-05 wrong method")
    void wrongMethod() {
        anon().raw().send(Method.PUT, "/api/v1/artists").error(405, "method_not_allowed");
    }

    @Test @Invalid @P2
    @DisplayName("X-05b wrong method, with a token")
    void wrongMethodWithAToken() {
        as(data.stranger()).raw().send(Method.PUT, "/api/v1/artists").error(405, "method_not_allowed");
    }

    @Test @Invalid @P2
    @DisplayName("X-06 wrong media type")
    void wrongMediaType() {
        as(data.stranger()).raw().send(Method.POST, "/api/v1/playlists",
                        spec -> spec.contentType("text/plain").body("name=x"))
                .error(415, "unsupported_media_type");
    }

    @Test @Invalid @P2
    @DisplayName("X-07 unacceptable response type")
    void unacceptableResponseType() {
        anon().raw().send(Method.GET, "/api/v1/artists", spec -> spec.accept("application/xml")).status(406);
    }
}
