package com.oggmont.runlist.apitests.support.config;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Map;
import java.util.Optional;

/**
 * The suite's settings, read once per run.
 *
 * <p>Each value is looked up as a JVM system property, then an environment variable, then a line
 * in the project's {@code .env} file, then the default. The base URL always passes
 * {@link DevOnlyGuard} first, so no configuration can point the suite at prod.
 *
 * @param baseUrl          {@code BASE_URL}, the API root including {@code /api/v1}
 * @param adminUsername    {@code APP_ADMIN_USERNAME}, the seed's super user (only for {@code admin} tests)
 * @param adminPassword    {@code APP_ADMIN_PASSWORD}, the same value as the API's {@code .env}
 * @param shortTokenTtl    {@code APP_JWT_ACCESS_TOKEN_TTL} as the API runs it, when it is shorter than
 *                         the default 15 minutes; enables the expired-token cases (X-09, U5)
 * @param tokenMaxAge      how long a fixture user's access token is reused before logging in again
 */
public record TestConfig(
        URI baseUrl,
        Optional<String> adminUsername,
        Optional<String> adminPassword,
        Optional<Duration> shortTokenTtl,
        Duration tokenMaxAge) {

    public static final String DEFAULT_BASE_URL = "http://localhost:8081/api/v1";

    private static volatile TestConfig instance;

    public static TestConfig get() {
        TestConfig config = instance;
        if (config == null) {
            synchronized (TestConfig.class) {
                config = instance;
                if (config == null) {
                    config = load(System.getenv(), DotEnv.read(Path.of(".env")));
                    instance = config;
                }
            }
        }
        return config;
    }

    static TestConfig load(Map<String, String> env, Map<String, String> dotEnv) {
        Lookup lookup = new Lookup(env, dotEnv);
        String base = lookup.get("BASE_URL").orElse(DEFAULT_BASE_URL);
        URI baseUrl = DevOnlyGuard.requireDev(URI.create(base.endsWith("/") ? base.substring(0, base.length() - 1) : base));
        Optional<Duration> ttl = lookup.get("APP_JWT_ACCESS_TOKEN_TTL").map(TestConfig::parseDuration)
                .filter(d -> d.compareTo(Duration.ofMinutes(15)) < 0);
        return new TestConfig(
                baseUrl,
                lookup.get("APP_ADMIN_USERNAME"),
                lookup.get("APP_ADMIN_PASSWORD"),
                ttl,
                Duration.ofMinutes(12));
    }

    public boolean hasAdmin() {
        return adminUsername.isPresent() && adminPassword.isPresent();
    }

    /** The server root without the version prefix, e.g. {@code http://localhost:8081}. */
    public URI serverRoot() {
        return baseUrl.resolve("/");
    }

    /** Parses Spring-style durations: {@code 90s}, {@code 1m}, {@code 15m}, {@code 2h}. */
    static Duration parseDuration(String text) {
        String value = text.strip().toLowerCase();
        long amount = Long.parseLong(value.replaceAll("[^0-9]", ""));
        if (value.endsWith("ms")) {
            return Duration.ofMillis(amount);
        }
        return switch (value.charAt(value.length() - 1)) {
            case 's' -> Duration.ofSeconds(amount);
            case 'm' -> Duration.ofMinutes(amount);
            case 'h' -> Duration.ofHours(amount);
            case 'd' -> Duration.ofDays(amount);
            default -> Duration.ofMillis(amount);
        };
    }

    private record Lookup(Map<String, String> env, Map<String, String> dotEnv) {
        Optional<String> get(String key) {
            String value = System.getProperty(key);
            if (isBlank(value)) {
                value = env.get(key);
            }
            if (isBlank(value)) {
                value = dotEnv.get(key);
            }
            return isBlank(value) ? Optional.empty() : Optional.of(value.strip());
        }

        private static boolean isBlank(String value) {
            return value == null || value.isBlank();
        }
    }
}
