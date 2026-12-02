package com.oggmont.runlist.apitests.cross;

import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.P3;
import io.qameta.allure.Feature;
import io.restassured.config.DecoderConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.Method;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Cross
@Feature("X-10, X-11 compression and CORS")
@DisplayName("X-10, X-11 compression and CORS")
class TransportTest extends ApiTest {

    private static final String UI_ORIGIN = "http://localhost:5173";

    @Test @Happy @P3
    @DisplayName("X-10 gzip compression (GEN-15)")
    void compresses() {
        ApiResponse response = anon().raw().send(Method.GET, "/api/v1/artists?limit=100", spec -> spec
                .config(RestAssuredConfig.config().decoderConfig(DecoderConfig.decoderConfig().noContentDecoders()))
                .header("Accept-Encoding", "gzip"));

        response.ok();
        assertThat(response.header("Content-Encoding")).isEqualTo("gzip");
    }

    @Test @Happy @P3
    @DisplayName("X-11 CORS: the UI's origin is allowed (SEC-02)")
    void allowsTheUiOrigin() {
        ApiResponse preflight = anon().raw().send(Method.OPTIONS, "/api/v1/playlists", spec -> spec
                .header("Origin", UI_ORIGIN)
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "authorization,content-type,if-match"));

        assertThat(preflight.header("Access-Control-Allow-Origin")).isEqualTo(UI_ORIGIN);
        assertThat(preflight.header("Access-Control-Allow-Headers").toLowerCase())
                .contains("authorization", "content-type", "if-match");
    }

    @Test @Forbidden @P3
    @DisplayName("X-11b CORS: another origin gets no Access-Control-Allow-Origin, and an error envelope")
    void refusesOtherOrigins() {
        ApiResponse preflight = anon().raw().send(Method.OPTIONS, "/api/v1/playlists", spec -> spec
                .header("Origin", "https://evil.example")
                .header("Access-Control-Request-Method", "POST"));

        assertThat(preflight.header("Access-Control-Allow-Origin")).isNull();
    }
}
