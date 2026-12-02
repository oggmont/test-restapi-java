package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;

/** A playlist's entries: T-PLT-01 to T-PLT-06. Every write takes the {@code If-Match} to send. */
public final class PlaylistTracksClient extends Client {

    PlaylistTracksClient(Caller caller) {
        super(caller);
    }

    public ApiResponse list(Object playlistId, Query query) {
        return get("/playlists/{id}/tracks", query, playlistId);
    }

    public ApiResponse list(Object playlistId) {
        return list(playlistId, Query.none());
    }

    public ApiResponse listShared(Object shareToken, Query query) {
        return get("/playlists/shared/{token}/tracks", query, shareToken);
    }

    public ApiResponse add(Object playlistId, Object body, IfMatch ifMatch) {
        return call(io.restassured.http.Method.POST, "/playlists/{id}/tracks", body, Query.none(), ifMatch, true, playlistId);
    }

    public ApiResponse move(Object playlistId, Object body, IfMatch ifMatch) {
        return call(io.restassured.http.Method.POST, "/playlists/{id}/tracks/move", body, Query.none(), ifMatch, true, playlistId);
    }

    public ApiResponse removeAt(Object playlistId, Object position, IfMatch ifMatch) {
        return delete("/playlists/{id}/tracks/{position}", Query.none(), ifMatch, playlistId, position);
    }

    /** {@code DELETE /playlists/{id}/tracks?track_id=}: every occurrence of a track. */
    public ApiResponse removeTrack(Object playlistId, Query query, IfMatch ifMatch) {
        return delete("/playlists/{id}/tracks", query, ifMatch, playlistId);
    }
}
