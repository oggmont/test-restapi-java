package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.IfMatch;

/** {@code /admin}: T-ADM-01 to T-ADM-06 (curator) and T-ADMU-01, T-ADMU-02 (admin). */
public final class AdminClient extends Client {

    AdminClient(Caller caller) {
        super(caller);
    }

    public ApiResponse createArtist(Object body) {
        return post("/admin/artists", body);
    }

    public ApiResponse updateArtist(Object id, Object body) {
        return patch("/admin/artists/{id}", body, IfMatch.NONE, id);
    }

    public ApiResponse createAlbum(Object body) {
        return post("/admin/albums", body);
    }

    public ApiResponse addAlbumTracks(Object albumId, Object body) {
        return post("/admin/albums/{id}/tracks", body, albumId);
    }

    public ApiResponse setAlbumGenres(Object albumId, Object body) {
        return put("/admin/albums/{id}/genres", body, albumId);
    }

    public ApiResponse addCredits(Object songId, Object body) {
        return post("/admin/songs/{id}/credits", body, songId);
    }

    public ApiResponse setRole(Object username, Object body) {
        return put("/admin/users/{username}/role", body, username);
    }

    public ApiResponse setPassword(Object username, Object body) {
        return put("/admin/users/{username}/password", body, username);
    }
}
