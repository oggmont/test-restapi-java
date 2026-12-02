package com.oggmont.runlist.apitests.support.fixtures;

import com.oggmont.runlist.apitests.support.api.Api;
import com.oggmont.runlist.apitests.support.config.TestConfig;
import com.oggmont.runlist.apitests.support.model.NewPlaylist;
import com.oggmont.runlist.apitests.support.model.Role;
import io.qameta.allure.Allure;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicInteger;
import org.opentest4j.TestAbortedException;

/**
 * The run's shared, read-only fixtures (API-Test-Design.md §4): four users, three playlists and the
 * catalog lookups, created once by {@link ApiTestExtension} before the first test and deleted after
 * the last one ({@code DELETE /me} for every user the run created, §3 rule 7).
 *
 * <p>Tests may read these, never change them. Anything a test changes comes from {@link Fresh}.
 */
public final class TestData implements AutoCloseable {

    private static final System.Logger LOG = System.getLogger(TestData.class.getName());

    private final String run;
    private final String password;
    private final Catalog catalog;
    private final TestUser owner;
    private final TestUser editor;
    private final TestUser viewer;
    private final TestUser stranger;
    private final PlaylistRef plPrivate;
    private final PlaylistRef plPublic;
    private final PlaylistRef plShared;
    private final Queue<TestUser> createdUsers;
    private final AtomicInteger freshCounter;
    private volatile Optional<TestUser> admin;

    private TestData(Builder b) {
        this.run = b.run;
        this.password = b.password;
        this.catalog = b.catalog;
        this.owner = b.owner;
        this.editor = b.editor;
        this.viewer = b.viewer;
        this.stranger = b.stranger;
        this.plPrivate = b.plPrivate;
        this.plPublic = b.plPublic;
        this.plShared = b.plShared;
        this.createdUsers = b.createdUsers;
        this.freshCounter = b.freshCounter;
    }

    /** Runs the setup of §4.5. On any failure, deletes whatever it already created. */
    static TestData create() {
        TestConfig config = TestConfig.get();
        Builder b = new Builder();
        b.run = RunId.next();
        b.password = "Test-pass-" + b.run;
        LOG.log(System.Logger.Level.INFO, "API test run {0} against {1}", b.run, config.baseUrl());
        try {
            Allure.step("Check the dev API is up", () -> {
                int status;
                try {
                    status = Api.anon().search().reference("playlist-roles").status();
                } catch (Exception e) { // REST Assured throws ConnectException unchecked
                    if (!(e instanceof RuntimeException) && !(e instanceof java.io.IOException)) {
                        throw e;
                    }
                    throw new IllegalStateException("The dev API at %s doesn't answer (%s). Start it: make stack-up"
                            .formatted(config.baseUrl(), e.getMessage()), e);
                }
                if (status != 200) {
                    throw new IllegalStateException("The dev API at %s answered %d. Start it: make stack-up"
                            .formatted(config.baseUrl(), status));
                }
            });
            Allure.step("Sign up the fixture users", () -> {
                b.owner = b.signUp("owner");
                b.editor = b.signUp("editor");
                b.viewer = b.signUp("viewer");
                b.stranger = b.signUp("stranger");
            });
            b.catalog = Catalog.resolve();
            Allure.step("Create the fixture playlists", () -> {
                List<Integer> tracks = b.catalog.firstThree();
                b.plPrivate = b.playlist("Hidden " + b.run, tracks);
                b.plPublic = b.playlist("Shown " + b.run, tracks);
                b.plShared = b.playlist("Shared " + b.run, tracks);
                Api.as(b.owner).follows().favorite(b.plPublic.id()).ok();
                b.owner.reserveFavorites(1);
                Api.as(b.owner).collaborators().put(b.plShared.id(), b.editor.username(), Role.EDITOR).created();
                Api.as(b.owner).collaborators().put(b.plShared.id(), b.viewer.username(), Role.VIEWER).created();
            });
            Allure.step("editor, then stranger, follow owner", () -> {
                Api.as(b.editor).follows().followUser(b.owner.username()).noContent();
                Api.as(b.stranger).follows().followUser(b.owner.username()).noContent();
            });
        } catch (Exception | AssertionError e) {
            b.createdUsers.forEach(Cleanup::deleteUser);
            throw e;
        }
        TestData data = new TestData(b);
        data.writeAllureEnvironment(config);
        return data;
    }

    public String run() {
        return run;
    }

    /** {@code {pw}}: every fixture and fresh user's password. */
    public String password() {
        return password;
    }

    public Catalog catalog() {
        return catalog;
    }

    /** Owns the three fixture playlists. */
    public TestUser owner() {
        return owner;
    }

    /** Editor on {@code pl_shared}; follows owner. */
    public TestUser editor() {
        return editor;
    }

    /** Viewer on {@code pl_shared}. */
    public TestUser viewer() {
        return viewer;
    }

    /** No relation to any fixture playlist; follows owner (after editor). */
    public TestUser stranger() {
        return stranger;
    }

    /** Private, no favorites, tracks {t1} {t2} {t3}. */
    public PlaylistRef plPrivate() {
        return plPrivate;
    }

    /** Public: owner has it as a favorite. Tracks {t1} {t2} {t3}. */
    public PlaylistRef plPublic() {
        return plPublic;
    }

    /** Private, with editor (editor) and viewer (viewer). Tracks {t1} {t2} {t3}. */
    public PlaylistRef plShared() {
        return plShared;
    }

    /** {@code {missing}}: a slug or username that doesn't exist. */
    public String missing() {
        return "missing-" + run;
    }

    /** The configured super user, logged in once; the test is skipped when it isn't configured. */
    public TestUser admin() {
        Optional<TestUser> current = admin;
        if (current == null) {
            synchronized (this) {
                current = admin;
                if (current == null) {
                    TestConfig config = TestConfig.get();
                    current = config.hasAdmin()
                            ? Optional.of(TestUser.login(config.adminUsername().orElseThrow(), config.adminPassword().orElseThrow()))
                            : Optional.empty();
                    admin = current;
                }
            }
        }
        return current.orElseThrow(() -> new TestAbortedException(
                "Set APP_ADMIN_USERNAME and APP_ADMIN_PASSWORD (as in the API's .env) to run the admin tests"));
    }

    /** Signs up a new user that this run deletes at the end. */
    TestUser signUpFresh() {
        TestUser user = TestUser.signUp("t%s.f%d".formatted(run, freshCounter.incrementAndGet()), password);
        createdUsers.add(user);
        return user;
    }

    int nextNumber() {
        return freshCounter.incrementAndGet();
    }

    /** Deletes every user the run created; their playlists, follows and library go with them. */
    @Override
    public void close() {
        Allure.step("Delete every user the run created", () -> createdUsers.forEach(Cleanup::deleteUser));
        LOG.log(System.Logger.Level.INFO, "API test run {0}: deleted {1} users", run, createdUsers.size());
    }

    private void writeAllureEnvironment(TestConfig config) {
        Path results = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
        String text = """
                Base.URL=%s
                Run.ID=%s
                Admin.tests=%s
                Java=%s
                """.formatted(config.baseUrl(), run, config.hasAdmin() ? "configured" : "not configured",
                System.getProperty("java.version"));
        try {
            Files.createDirectories(results);
            Files.writeString(results.resolve("environment.properties"), text, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static final class Builder {
        final Queue<TestUser> createdUsers = new ConcurrentLinkedQueue<>();
        final AtomicInteger freshCounter = new AtomicInteger();
        String run;
        String password;
        Catalog catalog;
        TestUser owner;
        TestUser editor;
        TestUser viewer;
        TestUser stranger;
        PlaylistRef plPrivate;
        PlaylistRef plPublic;
        PlaylistRef plShared;

        TestUser signUp(String role) {
            TestUser user = TestUser.signUp("t%s.%s".formatted(run, role), password);
            createdUsers.add(user);
            return user;
        }

        PlaylistRef playlist(String name, List<Integer> tracks) {
            owner.reservePlaylists(1);
            var created = Api.as(owner).playlists().create(NewPlaylist.withTracks(name, tracks)).created();
            return new PlaylistRef(created.intPath("playlist_id"), name, owner, created.string("share_token"));
        }
    }
}
