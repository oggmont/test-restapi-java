package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;

/** {@code /playlists}: T-PL-01 to T-PL-08. */
public final class PlaylistsClient extends Client {

    PlaylistsClient(Caller caller) {
        super(caller);
    }

    public ApiResponse create(Object body) {
        return post("/playlists", body);
    }

    public ApiResponse get(Object id) {
        return get("/playlists/{id}", Query.none(), id);
    }

    public ApiResponse update(Object id, Object body, IfMatch ifMatch) {
        return patch("/playlists/{id}", body, ifMatch, id);
    }

    public ApiResponse update(Object id, Object body) {
        return update(id, body, IfMatch.NONE);
    }

    public ApiResponse delete(Object id, IfMatch ifMatch) {
        return delete("/playlists/{id}", Query.none(), ifMatch, id);
    }

    public ApiResponse delete(Object id) {
        return delete(id, IfMatch.NONE);
    }

    public ApiResponse random(Query query) {
        return get("/playlists/random", query);
    }

    public ApiResponse shared(Object shareToken) {
        return get("/playlists/shared/{token}", Query.none(), shareToken);
    }

    public ApiResponse newShareToken(Object id) {
        return postEmpty("/playlists/{id}/share-token", id);
    }

    /** {@code POST /playlists/{id}/copy} with a body. */
    public ApiResponse copy(Object id, Object body) {
        return post("/playlists/{id}/copy", body, id);
    }

    /** {@code POST /playlists/{id}/copy} without a body. */
    public ApiResponse copy(Object id) {
        return postEmpty("/playlists/{id}/copy", id);
    }
}
