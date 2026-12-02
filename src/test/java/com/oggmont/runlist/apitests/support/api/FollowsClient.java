package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;

/** Follows and favorites: T-FOL-01 to T-FOL-09. A favorite is a playlist follow. */
public final class FollowsClient extends Client {

    FollowsClient(Caller caller) {
        super(caller);
    }

    /** {@code PUT /me/following/playlists/{id}} without a body. */
    public ApiResponse favorite(Object playlistId) {
        return putEmpty("/me/following/playlists/{id}", playlistId);
    }

    /** {@code PUT /me/following/playlists/{id}} with a body, e.g. {@code {"replaces": 12}}. */
    public ApiResponse favorite(Object playlistId, Object body) {
        return put("/me/following/playlists/{id}", body, playlistId);
    }

    public ApiResponse unfavorite(Object playlistId) {
        return delete("/me/following/playlists/{id}", Query.none(), IfMatch.NONE, playlistId);
    }

    public ApiResponse followArtist(Object slug) {
        return putEmpty("/me/following/artists/{slug}", slug);
    }

    public ApiResponse unfollowArtist(Object slug) {
        return delete("/me/following/artists/{slug}", Query.none(), IfMatch.NONE, slug);
    }

    public ApiResponse followUser(Object username) {
        return putEmpty("/me/following/users/{username}", username);
    }

    public ApiResponse unfollowUser(Object username) {
        return delete("/me/following/users/{username}", Query.none(), IfMatch.NONE, username);
    }

    public ApiResponse followedArtists(Query query) {
        return get("/me/following/artists", query);
    }

    /** {@code GET /me/following/playlists}: the caller's favorites. */
    public ApiResponse favorites(Query query) {
        return get("/me/following/playlists", query);
    }

    public ApiResponse playlistFollowers(Object playlistId, Query query) {
        return get("/playlists/{id}/followers", query, playlistId);
    }
}
