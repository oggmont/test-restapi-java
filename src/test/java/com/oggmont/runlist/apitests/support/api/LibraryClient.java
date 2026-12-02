package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;

/** Liked tracks and saved albums: T-LIB-01 to T-LIB-07. */
public final class LibraryClient extends Client {

    LibraryClient(Caller caller) {
        super(caller);
    }

    public ApiResponse likedTracks(Query query) {
        return get("/me/tracks", query);
    }

    public ApiResponse like(Object trackId) {
        return putEmpty("/me/tracks/{id}", trackId);
    }

    public ApiResponse unlike(Object trackId) {
        return delete("/me/tracks/{id}", Query.none(), IfMatch.NONE, trackId);
    }

    public ApiResponse contains(Query query) {
        return get("/me/tracks/contains", query);
    }

    public ApiResponse savedAlbums(Query query) {
        return get("/me/albums", query);
    }

    public ApiResponse saveAlbum(Object albumId) {
        return putEmpty("/me/albums/{id}", albumId);
    }

    public ApiResponse removeAlbum(Object albumId) {
        return delete("/me/albums/{id}", Query.none(), IfMatch.NONE, albumId);
    }
}
