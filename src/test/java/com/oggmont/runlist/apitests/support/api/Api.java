package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.Caller;

/**
 * The entry point to the API for one caller: {@code Api.as(owner).playlists().create(body)}.
 * Clients are cheap, stateless and safe to use from parallel tests.
 */
public final class Api {

    private final Caller caller;

    private Api(Caller caller) {
        this.caller = caller;
    }

    public static Api as(Caller caller) {
        return new Api(caller);
    }

    public static Api anon() {
        return new Api(Caller.anonymous());
    }

    public Caller caller() {
        return caller;
    }

    public AuthClient auth() {
        return new AuthClient(caller);
    }

    public AccountClient account() {
        return new AccountClient(caller);
    }

    public UsersClient users() {
        return new UsersClient(caller);
    }

    public PlaylistsClient playlists() {
        return new PlaylistsClient(caller);
    }

    public PlaylistTracksClient tracks() {
        return new PlaylistTracksClient(caller);
    }

    public CollaboratorsClient collaborators() {
        return new CollaboratorsClient(caller);
    }

    public LibraryClient library() {
        return new LibraryClient(caller);
    }

    public FollowsClient follows() {
        return new FollowsClient(caller);
    }

    public CatalogClient catalog() {
        return new CatalogClient(caller);
    }

    public SearchClient search() {
        return new SearchClient(caller);
    }

    /** Requests by full path, outside the endpoint clients. */
    public RawClient raw() {
        return new RawClient(caller);
    }

    public AdminClient admin() {
        return new AdminClient(caller);
    }
}
