package com.oggmont.runlist.apitests.support.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatIllegalStateException;

import java.net.URI;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** The suite refuses to start unless BASE_URL is this machine (API-Test-Design.md §2). */
@Tag("framework")
@DisplayName("Framework: dev-only guard")
class DevOnlyGuardTest {

    @ParameterizedTest(name = "accepts {0}")
    @ValueSource(strings = {
            "http://localhost:8081/api/v1",
            "http://127.0.0.1:8081/api/v1",
            "http://[::1]:8081/api/v1",
            "https://localhost/api/v1",
            "http://host.docker.internal:8081/api/v1"})
    void acceptsTheLocalMachine(String url) {
        assertThat(DevOnlyGuard.requireDev(URI.create(url))).isEqualTo(URI.create(url));
    }

    @ParameterizedTest(name = "refuses {0}")
    @ValueSource(strings = {
            "https://runlist-api-123456789012.us-central1.run.app/api/v1",
            "https://runlist-ui-123456789012.us-central1.run.app/api/v1",
            "http://10.128.0.10:8080/api/v1",
            "http://localhost.evil.example/api/v1",
            "http://user:pw@localhost:8081/api/v1",
            "ftp://localhost/api/v1",
            "localhost:8081/api/v1"})
    void refusesEverythingElse(String url) {
        assertThatIllegalStateException().isThrownBy(() -> DevOnlyGuard.requireDev(URI.create(url)))
                .withMessageContaining("Refusing to run");
    }

    @ParameterizedTest(name = "BASE_URL={0} is refused when the config loads")
    @ValueSource(strings = {"https://runlist-api-123456789012.us-central1.run.app/api/v1"})
    void configCantBeBuiltForProd(String url) {
        assertThatIllegalStateException().isThrownBy(() -> TestConfig.load(Map.of("BASE_URL", url), Map.of()));
    }

    @org.junit.jupiter.api.Test
    @DisplayName("defaults to the local dev API")
    void defaultsToDev() {
        assertThat(TestConfig.load(Map.of(), Map.of()).baseUrl()).isEqualTo(URI.create("http://localhost:8081/api/v1"));
    }

    @org.junit.jupiter.api.Test
    @DisplayName("reads a short token TTL and ignores the default one")
    void readsShortTtl() {
        assertThat(TestConfig.load(Map.of("APP_JWT_ACCESS_TOKEN_TTL", "1m"), Map.of()).shortTokenTtl()).isPresent();
        assertThat(TestConfig.load(Map.of("APP_JWT_ACCESS_TOKEN_TTL", "15m"), Map.of()).shortTokenTtl()).isEmpty();
    }
}
