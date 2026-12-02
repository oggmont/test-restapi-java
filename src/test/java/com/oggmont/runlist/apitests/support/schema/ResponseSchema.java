package com.oggmont.runlist.apitests.support.schema;

/**
 * Every response body schema in {@code src/test/resources/schemas}. One constant per file, so a
 * typo is a compile error and an unused schema is easy to spot.
 */
public enum ResponseSchema {
    ERROR("error"),

    // auth and account
    TOKEN_PAIR("token-pair"),
    USER_PROFILE("user-profile"),
    MY_PROFILE("my-profile"),
    USER_CARD_PAGE("user-card-page"),
    MY_PLAYLIST_PAGE("my-playlist-page"),
    FEED_PAGE("feed-page"),

    // playlists
    PLAYLIST_DETAIL("playlist-detail"),
    PLAYLIST_SUMMARY_PAGE("playlist-summary-page"),
    PLAYLIST_SAMPLE("playlist-sample"),
    FAVORITE_LIST("favorite-list"),
    SHARE_TOKEN("share-token"),
    PLAYLIST_TRACKS_PAGE("playlist-tracks-page"),
    TRACKS_ADDED("tracks-added"),
    TRACK_MOVED("track-moved"),
    ENTRY_REMOVED("entry-removed"),
    TRACK_REMOVED("track-removed"),
    COLLABORATOR("collaborator"),
    COLLABORATOR_LIST("collaborator-list"),

    // library and follows
    SAVED_TRACK_PAGE("saved-track-page"),
    SAVED_ALBUM_PAGE("saved-album-page"),
    CONTAINS_MAP("contains-map"),
    FAVORITE_STATE("favorite-state"),
    FOLLOWED_ARTIST_PAGE("followed-artist-page"),
    FOLLOWED_PLAYLIST_PAGE("followed-playlist-page"),

    // catalog
    ARTIST_PAGE("artist-page"),
    ARTIST_DETAIL("artist-detail"),
    ARTIST_ALBUM_PAGE("artist-album-page"),
    MEMBER_LIST("member-list"),
    ALBUM_DETAIL("album-detail"),
    ALBUM_PAGE("album-page"),
    ALBUM_TRACK_LIST("album-track-list"),
    TRACK_SEARCH("track-search"),
    TRACK_SAMPLE("track-sample"),
    TRACK_DETAIL("track-detail"),
    SONG_DETAIL("song-detail"),
    RECORDINGS("recordings"),
    PERSON_DETAIL("person-detail"),
    GENRE_TREE("genre-tree"),
    LABEL_DETAIL("label-detail"),
    SEARCH_RESULTS("search-results"),
    REFERENCE_LIST("reference-list"),

    // administration
    ROLE_CHANGE("role-change");

    private final String file;

    ResponseSchema(String file) {
        this.file = file;
    }

    /** The schema's {@code $id}; {@link JsonSchemas} maps it to the classpath. */
    public String id() {
        return JsonSchemas.ID_PREFIX + file + ".json";
    }

    public String file() {
        return file;
    }
}
