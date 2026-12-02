package com.oggmont.runlist.apitests.cross;

import io.restassured.http.Method;
import java.util.Arrays;
import java.util.stream.Stream;

/**
 * The endpoint inventory of API-Test-Design.md §8: 74 endpoints with their auth. The data-driven
 * cross-cutting tests (X-01, X-02) run over it. Path parameters hold sample values: these tests
 * are about the token, which is checked before the path is resolved.
 */
enum Endpoint {
    AUTH_01("T-AUTH-01", Method.POST, "/auth/login", Auth.PUBLIC),
    AUTH_02("T-AUTH-02", Method.POST, "/auth/refresh", Auth.PUBLIC),
    AUTH_03("T-AUTH-03", Method.POST, "/auth/logout", Auth.PUBLIC),
    ACC_01("T-ACC-01", Method.POST, "/users", Auth.PUBLIC),
    ACC_02("T-ACC-02", Method.GET, "/me", Auth.TOKEN),
    ACC_03("T-ACC-03", Method.PATCH, "/me", Auth.TOKEN),
    ACC_04("T-ACC-04", Method.DELETE, "/me", Auth.TOKEN),
    ACC_05("T-ACC-05", Method.PUT, "/me/password", Auth.TOKEN),
    ACC_06("T-ACC-06", Method.GET, "/me/playlists", Auth.TOKEN),
    ACC_07("T-ACC-07", Method.GET, "/me/feed", Auth.TOKEN),
    USR_01("T-USR-01", Method.GET, "/users/oscargm", Auth.PUBLIC),
    USR_02("T-USR-02", Method.GET, "/users/oscargm/playlists", Auth.PUBLIC),
    USR_03("T-USR-03", Method.GET, "/users/oscargm/favorites", Auth.PUBLIC),
    USR_04("T-USR-04", Method.GET, "/users/oscargm/followers", Auth.PUBLIC),
    USR_05("T-USR-05", Method.GET, "/users/oscargm/following", Auth.PUBLIC),
    PL_01("T-PL-01", Method.POST, "/playlists", Auth.TOKEN),
    PL_02("T-PL-02", Method.GET, "/playlists/1", Auth.MIXED),
    PL_03("T-PL-03", Method.PATCH, "/playlists/1", Auth.TOKEN),
    PL_04("T-PL-04", Method.DELETE, "/playlists/1", Auth.TOKEN),
    PL_05("T-PL-05", Method.GET, "/playlists/random", Auth.MIXED),
    PL_06("T-PL-06", Method.GET, "/playlists/shared/00000000-0000-0000-0000-000000000000", Auth.PUBLIC),
    PL_07("T-PL-07", Method.POST, "/playlists/1/share-token", Auth.TOKEN),
    PL_08("T-PL-08", Method.POST, "/playlists/1/copy", Auth.TOKEN),
    PLT_01("T-PLT-01", Method.GET, "/playlists/1/tracks", Auth.MIXED),
    PLT_02("T-PLT-02", Method.GET, "/playlists/shared/00000000-0000-0000-0000-000000000000/tracks", Auth.PUBLIC),
    PLT_03("T-PLT-03", Method.POST, "/playlists/1/tracks", Auth.TOKEN),
    PLT_04("T-PLT-04", Method.POST, "/playlists/1/tracks/move", Auth.TOKEN),
    PLT_05("T-PLT-05", Method.DELETE, "/playlists/1/tracks/1", Auth.TOKEN),
    PLT_06("T-PLT-06", Method.DELETE, "/playlists/1/tracks?track_id=1", Auth.TOKEN),
    COL_01("T-COL-01", Method.GET, "/playlists/1/collaborators", Auth.TOKEN),
    COL_02("T-COL-02", Method.PUT, "/playlists/1/collaborators/oscargm", Auth.TOKEN),
    COL_03("T-COL-03", Method.DELETE, "/playlists/1/collaborators/oscargm", Auth.TOKEN),
    LIB_01("T-LIB-01", Method.GET, "/me/tracks", Auth.TOKEN),
    LIB_02("T-LIB-02", Method.PUT, "/me/tracks/1", Auth.TOKEN),
    LIB_03("T-LIB-03", Method.DELETE, "/me/tracks/1", Auth.TOKEN),
    LIB_04("T-LIB-04", Method.GET, "/me/tracks/contains?ids=1", Auth.TOKEN),
    LIB_05("T-LIB-05", Method.GET, "/me/albums", Auth.TOKEN),
    LIB_06("T-LIB-06", Method.PUT, "/me/albums/1", Auth.TOKEN),
    LIB_07("T-LIB-07", Method.DELETE, "/me/albums/1", Auth.TOKEN),
    FOL_01("T-FOL-01", Method.PUT, "/me/following/playlists/1", Auth.TOKEN),
    FOL_02("T-FOL-02", Method.DELETE, "/me/following/playlists/1", Auth.TOKEN),
    FOL_03("T-FOL-03", Method.PUT, "/me/following/artists/the-beatles", Auth.TOKEN),
    FOL_04("T-FOL-04", Method.DELETE, "/me/following/artists/the-beatles", Auth.TOKEN),
    FOL_05("T-FOL-05", Method.PUT, "/me/following/users/oscargm", Auth.TOKEN),
    FOL_06("T-FOL-06", Method.DELETE, "/me/following/users/oscargm", Auth.TOKEN),
    FOL_07("T-FOL-07", Method.GET, "/me/following/artists", Auth.TOKEN),
    FOL_08("T-FOL-08", Method.GET, "/me/following/playlists", Auth.TOKEN),
    FOL_09("T-FOL-09", Method.GET, "/playlists/1/followers", Auth.MIXED),
    CAT_01("T-CAT-01", Method.GET, "/artists", Auth.PUBLIC),
    CAT_02("T-CAT-02", Method.GET, "/artists/the-beatles", Auth.PUBLIC),
    CAT_03("T-CAT-03", Method.GET, "/artists/the-beatles/albums", Auth.PUBLIC),
    CAT_04("T-CAT-04", Method.GET, "/artists/the-beatles/members", Auth.PUBLIC),
    CAT_05("T-CAT-05", Method.GET, "/artists/the-beatles/albums/abbey-road", Auth.PUBLIC),
    CAT_06("T-CAT-06", Method.GET, "/albums/1", Auth.PUBLIC),
    CAT_07("T-CAT-07", Method.GET, "/albums/1/tracks", Auth.PUBLIC),
    CAT_08("T-CAT-08", Method.GET, "/tracks?q=daft", Auth.PUBLIC),
    CAT_09("T-CAT-09", Method.GET, "/tracks/random", Auth.PUBLIC),
    CAT_10("T-CAT-10", Method.GET, "/tracks/1", Auth.PUBLIC),
    CAT_11("T-CAT-11", Method.GET, "/songs/1", Auth.PUBLIC),
    CAT_12("T-CAT-12", Method.GET, "/songs/1/recordings", Auth.PUBLIC),
    CAT_13("T-CAT-13", Method.GET, "/people/1", Auth.PUBLIC),
    CAT_14("T-CAT-14", Method.GET, "/genres", Auth.PUBLIC),
    CAT_15("T-CAT-15", Method.GET, "/genres/1/albums", Auth.PUBLIC),
    CAT_16("T-CAT-16", Method.GET, "/labels/apple", Auth.PUBLIC),
    SRC_01("T-SRC-01", Method.GET, "/search?q=beatles", Auth.PUBLIC),
    REF_01("T-REF-01", Method.GET, "/reference/countries", Auth.PUBLIC),
    ADM_01("T-ADM-01", Method.POST, "/admin/artists", Auth.TOKEN),
    ADM_02("T-ADM-02", Method.PATCH, "/admin/artists/1", Auth.TOKEN),
    ADM_03("T-ADM-03", Method.POST, "/admin/albums", Auth.TOKEN),
    ADM_04("T-ADM-04", Method.POST, "/admin/albums/1/tracks", Auth.TOKEN),
    ADM_05("T-ADM-05", Method.PUT, "/admin/albums/1/genres", Auth.TOKEN),
    ADM_06("T-ADM-06", Method.POST, "/admin/songs/1/credits", Auth.TOKEN),
    ADMU_01("T-ADMU-01", Method.PUT, "/admin/users/oscargm/role", Auth.TOKEN),
    ADMU_02("T-ADMU-02", Method.PUT, "/admin/users/oscargm/password", Auth.TOKEN);

    /** §8's auth column: {@code –} public, {@code – / ✓} public for public playlists, anything else needs a token. */
    enum Auth { PUBLIC, MIXED, TOKEN }

    final String id;
    final Method method;
    final String path;
    final Auth auth;

    Endpoint(String id, Method method, String path, Auth auth) {
        this.id = id;
        this.method = method;
        this.path = path;
        this.auth = auth;
    }

    /** X-01: every endpoint whose auth isn't {@code –}. */
    static Stream<Endpoint> protectedOnes() {
        return Arrays.stream(values()).filter(e -> e.auth != Auth.PUBLIC);
    }

    /** X-02: every endpoint whose auth is {@code –}. */
    static Stream<Endpoint> publicOnes() {
        return Arrays.stream(values()).filter(e -> e.auth == Auth.PUBLIC);
    }

    boolean hasBody() {
        return method == Method.POST || method == Method.PUT || method == Method.PATCH;
    }

    @Override
    public String toString() {
        return "%s %s %s".formatted(id, method, path);
    }
}
