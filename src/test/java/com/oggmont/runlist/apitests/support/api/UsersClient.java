package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.Query;

/** {@code /users/{username}}: T-USR-01 to T-USR-05. */
public final class UsersClient extends Client {

    UsersClient(Caller caller) {
        super(caller);
    }

    public ApiResponse profile(Object username) {
        return get("/users/{username}", Query.none(), username);
    }

    public ApiResponse playlists(Object username, Query query) {
        return get("/users/{username}/playlists", query, username);
    }

    public ApiResponse favorites(Object username, Query query) {
        return get("/users/{username}/favorites", query, username);
    }

    public ApiResponse followers(Object username, Query query) {
        return get("/users/{username}/followers", query, username);
    }

    public ApiResponse following(Object username, Query query) {
        return get("/users/{username}/following", query, username);
    }
}
