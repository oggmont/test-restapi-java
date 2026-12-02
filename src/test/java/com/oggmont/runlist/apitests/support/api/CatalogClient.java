package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.Query;

/** The read-only catalog: T-CAT-01 to T-CAT-16. */
public final class CatalogClient extends Client {

    CatalogClient(Caller caller) {
        super(caller);
    }

    public ApiResponse artists(Query query) {
        return get("/artists", query);
    }

    public ApiResponse artist(Object slug) {
        return get("/artists/{slug}", Query.none(), slug);
    }

    public ApiResponse artistAlbums(Object slug, Query query) {
        return get("/artists/{slug}/albums", query, slug);
    }

    public ApiResponse members(Object slug) {
        return get("/artists/{slug}/members", Query.none(), slug);
    }

    public ApiResponse artistAlbum(Object slug, Object albumSlug) {
        return get("/artists/{slug}/albums/{album}", Query.none(), slug, albumSlug);
    }

    public ApiResponse album(Object id) {
        return get("/albums/{id}", Query.none(), id);
    }

    public ApiResponse albumTracks(Object id) {
        return get("/albums/{id}/tracks", Query.none(), id);
    }

    /** {@code GET /tracks?q=}: song search. */
    public ApiResponse searchTracks(Query query) {
        return get("/tracks", query);
    }

    public ApiResponse randomTracks(Query query) {
        return get("/tracks/random", query);
    }

    public ApiResponse track(Object id) {
        return get("/tracks/{id}", Query.none(), id);
    }

    public ApiResponse song(Object id) {
        return get("/songs/{id}", Query.none(), id);
    }

    public ApiResponse recordings(Object songId) {
        return get("/songs/{id}/recordings", Query.none(), songId);
    }

    public ApiResponse person(Object id) {
        return get("/people/{id}", Query.none(), id);
    }

    public ApiResponse genres() {
        return get("/genres", Query.none());
    }

    public ApiResponse genreAlbums(Object id, Query query) {
        return get("/genres/{id}/albums", query, id);
    }

    public ApiResponse label(Object slug, Query query) {
        return get("/labels/{slug}", query, slug);
    }
}
