package com.oggmont.runlist.apitests.support.fixtures;

import com.oggmont.runlist.apitests.support.api.Api;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.model.NewPlaylist;
import com.oggmont.runlist.apitests.support.model.Role;
import com.oggmont.runlist.apitests.support.model.SignUp;
import io.qameta.allure.Allure;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Function-scoped fixtures (API-Test-Design.md §4.2 {@code fresh}, §4.3 {@code pl_fresh}): users and
 * playlists one test creates, changes and may delete. Everything it creates is deleted right after
 * the test, newest first, whether the test passed or not.
 */
public final class Fresh implements AutoCloseable {

    private final TestData data;
    private final Deque<Runnable> undo = new ArrayDeque<>();

    Fresh(TestData data) {
        this.data = data;
    }

    /** A new user ({@code t{run}.f<n>}), signed up and logged in, deleted after the test. */
    public TestUser user() {
        TestUser user = Allure.step("Sign up a fresh user", data::signUpFresh);
        undo.push(() -> Cleanup.deleteUser(user));
        return user;
    }

    /** A new, unused username: {@code t{run}.s<n>} (T-ACC-01's sign-ups). */
    public String username() {
        return "t%s.s%d".formatted(data.run(), data.nextNumber());
    }

    /** A valid sign-up body for a new username, with the run's password. */
    public SignUp signUpBody() {
        return SignUp.of(username(), data.password());
    }

    /**
     * Sends {@code POST /users} and, whatever the answer, deletes the account after the test if it
     * was created: a sign-up the API should have refused must not leave a user behind.
     */
    public ApiResponse signUp(Object body) {
        if (body instanceof SignUp signUp && signUp.username() != null && signUp.password() != null) {
            undo.push(() -> Cleanup.deleteByCredentials(signUp.username(), signUp.password()));
        }
        return Api.anon().account().signUp(body);
    }

    /** {@code pl_fresh}: a private playlist of {@code owner} holding {t1}, {t2}, {t3}. */
    public PlaylistRef playlist(TestUser owner) {
        return playlist(owner, data.catalog().firstThree());
    }

    public PlaylistRef playlist(TestUser owner, List<Integer> tracks) {
        return playlist(owner, "Fresh %s %d".formatted(data.run(), data.nextNumber()), tracks);
    }

    /** A private playlist of {@code owner}; deleted after the test (with its entries, collaborators, follows). */
    public PlaylistRef playlist(TestUser owner, String name, List<Integer> tracks) {
        return Allure.step("Create %s's playlist \"%s\"".formatted(owner.username(), name), () -> {
            owner.reservePlaylists(1);
            ApiResponse created;
            try {
                created = Api.as(owner).playlists().create(NewPlaylist.withTracks(name, tracks)).created();
            } catch (RuntimeException | AssertionError e) {
                owner.releasePlaylists(1);
                throw e;
            }
            PlaylistRef playlist = new PlaylistRef(created.intPath("playlist_id"), name, owner, created.string("share_token"));
            undo.push(() -> {
                Cleanup.deletePlaylist(playlist);
                owner.releasePlaylists(1);
            });
            return playlist;
        });
    }

    /**
     * {@code POST /playlists} as {@code owner}, through the endpoint under test: takes one of the
     * owner's playlist slots, and deletes the playlist after the test if it was created.
     */
    public ApiResponse createPlaylist(TestUser owner, Object body) {
        return adoptIfCreated(owner, () -> Api.as(owner).playlists().create(body));
    }

    /** {@code POST /playlists/{id}/copy} as {@code caller}, with or without a body; the copy is deleted after the test. */
    public ApiResponse copyPlaylist(TestUser caller, Object sourceId, Object body) {
        return adoptIfCreated(caller, () -> body == null
                ? Api.as(caller).playlists().copy(sourceId)
                : Api.as(caller).playlists().copy(sourceId, body));
    }

    private ApiResponse adoptIfCreated(TestUser owner, java.util.function.Supplier<ApiResponse> request) {
        owner.reservePlaylists(1);
        ApiResponse response;
        try {
            response = request.get();
        } catch (RuntimeException | AssertionError e) {
            owner.releasePlaylists(1);
            throw e;
        }
        if (response.status() == 201) {
            PlaylistRef playlist = new PlaylistRef(response.intPath("playlist_id"), response.string("name"), owner,
                    response.string("share_token"));
            undo.push(() -> {
                Cleanup.deletePlaylist(playlist);
                owner.releasePlaylists(1);
            });
        } else {
            owner.releasePlaylists(1);
        }
        return response;
    }

    /**
     * {@code pl_fresh} of the T-PLT tables: owned by {@code owner}, with {@code editor} as editor
     * and {@code viewer} as viewer, holding {t1}, {t2}, {t3} (§9.5).
     */
    public PlaylistRef sharedPlaylist() {
        return sharedPlaylist(data.catalog().firstThree());
    }

    public PlaylistRef sharedPlaylist(List<Integer> tracks) {
        PlaylistRef playlist = playlist(data.owner(), tracks);
        addCollaborator(playlist, data.editor(), Role.EDITOR);
        addCollaborator(playlist, data.viewer(), Role.VIEWER);
        return playlist;
    }

    public void addCollaborator(PlaylistRef playlist, TestUser user, Role role) {
        Allure.step("Add %s as %s of %s".formatted(user.username(), role.role(), playlist), () -> {
            Api.as(playlist.owner()).collaborators().put(playlist.id(), user.username(), role).created();
        });
    }

    /**
     * {@code user} favorites {@code playlist}, which makes it public. For a fixture user this takes
     * one of their 5 favorite slots until the playlist is deleted after the test.
     */
    public ApiResponse favorite(TestUser user, PlaylistRef playlist) {
        return Allure.step("%s favorites %s".formatted(user.username(), playlist), () -> {
            user.reserveFavorites(1);
            // last: the favorite only disappears once the playlist has been deleted
            undo.addLast(() -> user.releaseFavorites(1));
            return Api.as(user).follows().favorite(playlist.id()).ok();
        });
    }

    /** A public playlist: a fresh playlist its owner has as a favorite. */
    public PlaylistRef publicPlaylist(TestUser owner) {
        PlaylistRef playlist = playlist(owner);
        favorite(owner, playlist);
        return playlist;
    }

    /** Registers extra cleanup to run after the test, before the fixtures above are deleted. */
    public void onCleanup(Runnable action) {
        undo.push(action);
    }

    @Override
    public void close() {
        if (!undo.isEmpty()) {
            Allure.step("Clean up the test's data", () -> {
                while (!undo.isEmpty()) {
                    undo.pop().run();
                }
            });
        }
    }
}
