package com.oggmont.runlist.apitests.support.fixtures;

import com.oggmont.runlist.apitests.support.api.Api;
import java.util.function.Supplier;

/**
 * Deletes what the suite created. Every call is best effort: a resource the test already deleted
 * ({@code 404}, or {@code 401} for a deleted account) counts as cleaned up, and a failure is logged
 * instead of failing a test that passed.
 */
final class Cleanup {

    private static final System.Logger LOG = System.getLogger(Cleanup.class.getName());

    private Cleanup() {
    }

    /** {@code DELETE /me}: cascades to the user's playlists, collaborations, library and follows. */
    static void deleteUser(TestUser user) {
        if (user.isDeleted()) {
            return;
        }
        quietly("delete user " + user.username(), () -> {
            int status = Api.as(user).account().deleteAccount().status();
            if (status == 204 || status == 401) {
                user.markDeleted();
                return true;
            }
            return false;
        });
    }

    /** Logs in with these credentials and deletes the account, if the account exists. */
    static void deleteByCredentials(String username, String password) {
        quietly("delete user " + username, () -> {
            var login = Api.anon().auth().login(new com.oggmont.runlist.apitests.support.model.Login(username, password));
            if (login.status() != 200) {
                return true; // never created, or already deleted
            }
            String token = login.string("access_token");
            int status = Api.as(com.oggmont.runlist.apitests.support.http.Caller.bearer(token, username))
                    .account().deleteAccount().status();
            return status == 204;
        });
    }

    static void deletePlaylist(PlaylistRef playlist) {
        if (playlist.owner().isDeleted()) {
            return;
        }
        quietly("delete " + playlist, () -> {
            int status = Api.as(playlist.owner()).playlists().delete(playlist.id()).status();
            // 401: the test deleted the owner's account, and the playlist with it (cascade)
            return status == 204 || status == 404 || status == 401;
        });
    }

    private static void quietly(String what, Supplier<Boolean> action) {
        try {
            if (!action.get()) {
                LOG.log(System.Logger.Level.WARNING, "Cleanup: couldn't " + what);
            }
        } catch (RuntimeException | AssertionError e) {
            LOG.log(System.Logger.Level.WARNING, "Cleanup: couldn't " + what + ": " + e.getMessage());
        }
    }
}
