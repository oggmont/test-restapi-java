package com.oggmont.runlist.apitests.support.fixtures;

import com.oggmont.runlist.apitests.support.api.Api;
import com.oggmont.runlist.apitests.support.config.TestConfig;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.model.Login;
import com.oggmont.runlist.apitests.support.model.SignUp;
import com.oggmont.runlist.apitests.support.model.TokenPair;
import io.restassured.specification.RequestSpecification;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * A user the suite signed up (or the configured admin), logged in, usable as a {@link Caller}.
 *
 * <p>Access tokens live 15 minutes; {@link #token()} logs in again before that, so a long run
 * never fails on an expired fixture token (API-Test-Design.md §3, rule 8).
 *
 * <p>The quotas guard the per-user limits (20 owned playlists, 5 favorites) for fixture users that
 * parallel tests share: a test takes a slot before it creates a playlist for {@code owner}, and
 * gives it back when its cleanup deletes the playlist.
 */
public final class TestUser implements Caller {

    public static final int PLAYLIST_LIMIT = 20;
    public static final int FAVORITE_LIMIT = 5;

    private final String username;
    private final String password;
    private final int userId;
    private final Semaphore playlistSlots = new Semaphore(PLAYLIST_LIMIT, true);
    private final Semaphore favoriteSlots = new Semaphore(FAVORITE_LIMIT, true);
    private TokenPair session;
    private Instant loggedInAt;
    private volatile boolean deleted;

    private TestUser(String username, String password, int userId, TokenPair session) {
        this.username = username;
        this.password = password;
        this.userId = userId;
        this.session = session;
        this.loggedInAt = Instant.now();
    }

    /** {@code POST /users}, then {@code POST /auth/login}. */
    static TestUser signUp(String username, String password) {
        Api.anon().account().signUp(SignUp.of(username, password)).created();
        return login(username, password);
    }

    /** Logs in an existing account (the admin, or a user after sign-up). */
    static TestUser login(String username, String password) {
        TokenPair session = newSession(username, password);
        int userId = Api.as(Caller.bearer(session.accessToken(), username)).account().me().ok().intPath("user_id");
        return new TestUser(username, password, userId, session);
    }

    private static TokenPair newSession(String username, String password) {
        return Api.anon().auth().login(new Login(username, password)).ok().as(TokenPair.class);
    }

    public String username() {
        return username;
    }

    public String password() {
        return password;
    }

    public String email() {
        return username + "@example.com";
    }

    public int userId() {
        return userId;
    }

    /** A valid access token, logging in again if the current one is close to expiry. */
    public synchronized String token() {
        Duration maxAge = TestConfig.get().tokenMaxAge();
        if (Duration.between(loggedInAt, Instant.now()).compareTo(maxAge) > 0) {
            session = newSession(username, password);
            loggedInAt = Instant.now();
        }
        return session.accessToken();
    }

    /** The refresh token of the current session. */
    public synchronized String refreshToken() {
        return session.refreshToken();
    }

    /** A second, independent session (another login), without changing this user's own. */
    public TokenPair anotherSession() {
        return newSession(username, password);
    }

    /** {@code Api.as(this)}. */
    public Api api() {
        return Api.as(this);
    }

    @Override
    public void authenticate(RequestSpecification request) {
        request.header("Authorization", "Bearer " + token());
    }

    @Override
    public String label() {
        return username;
    }

    boolean isDeleted() {
        return deleted;
    }

    void markDeleted() {
        deleted = true;
    }

    void reservePlaylists(int count) {
        acquire(playlistSlots, count, "owned playlists");
    }

    void releasePlaylists(int count) {
        playlistSlots.release(count);
    }

    void reserveFavorites(int count) {
        acquire(favoriteSlots, count, "favorites");
    }

    void releaseFavorites(int count) {
        favoriteSlots.release(count);
    }

    private void acquire(Semaphore slots, int count, String what) {
        try {
            if (!slots.tryAcquire(count, 3, TimeUnit.MINUTES)) {
                throw new IllegalStateException("No free %s for %s after 3 minutes: a test doesn't clean up"
                        .formatted(what, username));
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    @Override
    public String toString() {
        return username;
    }
}
