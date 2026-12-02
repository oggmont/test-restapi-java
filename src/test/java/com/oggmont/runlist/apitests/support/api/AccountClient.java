package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;

/** Sign-up and {@code /me}: T-ACC-01 to T-ACC-07. */
public final class AccountClient extends Client {

    AccountClient(Caller caller) {
        super(caller);
    }

    /** {@code POST /users}. */
    public ApiResponse signUp(Object body) {
        return post("/users", body);
    }

    public ApiResponse me() {
        return get("/me", Query.none());
    }

    public ApiResponse update(Object body) {
        return patch("/me", body, IfMatch.NONE);
    }

    public ApiResponse deleteAccount() {
        return delete("/me", Query.none(), IfMatch.NONE);
    }

    public ApiResponse changePassword(Object body) {
        return put("/me/password", body);
    }

    public ApiResponse myPlaylists(Query query) {
        return get("/me/playlists", query);
    }

    public ApiResponse myPlaylists() {
        return myPlaylists(Query.none());
    }

    public ApiResponse feed(Query query) {
        return get("/me/feed", query);
    }
}
