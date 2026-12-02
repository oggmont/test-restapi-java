package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;

/** {@code /playlists/{id}/collaborators}: T-COL-01 to T-COL-03. */
public final class CollaboratorsClient extends Client {

    CollaboratorsClient(Caller caller) {
        super(caller);
    }

    public ApiResponse list(Object playlistId) {
        return get("/playlists/{id}/collaborators", Query.none(), playlistId);
    }

    public ApiResponse put(Object playlistId, Object username, Object body) {
        return put("/playlists/{id}/collaborators/{username}", body, playlistId, username);
    }

    public ApiResponse remove(Object playlistId, Object username) {
        return delete("/playlists/{id}/collaborators/{username}", Query.none(), IfMatch.NONE, playlistId, username);
    }
}
