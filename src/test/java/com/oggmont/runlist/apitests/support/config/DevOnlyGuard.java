package com.oggmont.runlist.apitests.support.config;

import java.net.URI;
import java.util.Locale;
import java.util.Set;

/**
 * Refuses to run the suite against anything but the local dev stack (API-Test-Design.md §2).
 *
 * <p>The deployed environment (prod) is on a free tier and holds real data. The suite creates
 * and deletes users and playlists, so it must never reach it. There is deliberately no switch to
 * turn this off: a host that isn't the local machine is always refused.
 */
public final class DevOnlyGuard {

    /**
     * Hosts that are this machine. {@code host.docker.internal} is the Docker host as seen from
     * a container: it lets the GitHub workflow run under {@code act} reach the local dev stack.
     */
    static final Set<String> LOCAL_HOSTS = Set.of("localhost", "127.0.0.1", "[::1]", "::1", "host.docker.internal");

    private DevOnlyGuard() {
    }

    public static URI requireDev(URI baseUrl) {
        String scheme = baseUrl.getScheme();
        String host = baseUrl.getHost();
        if (scheme == null || !(scheme.equals("http") || scheme.equals("https"))) {
            throw refused(baseUrl, "the scheme must be http or https");
        }
        if (host == null || !LOCAL_HOSTS.contains(host.toLowerCase(Locale.ROOT))) {
            throw refused(baseUrl, "the host must be one of " + LOCAL_HOSTS);
        }
        if (baseUrl.getUserInfo() != null) {
            throw refused(baseUrl, "credentials in the URL are not allowed");
        }
        return baseUrl;
    }

    private static IllegalStateException refused(URI baseUrl, String why) {
        return new IllegalStateException("""
                Refusing to run: BASE_URL=%s is not the local dev stack (%s).
                These tests create and delete data. They run against dev only (docker on this machine),
                never against prod. See docs/RUNNING.md.""".formatted(baseUrl, why));
    }
}
