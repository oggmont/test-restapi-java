package com.oggmont.runlist.apitests.support.model;

import java.util.List;

/** {@code POST /playlists}. */
public record NewPlaylist(String name, String description, String coverUrl, List<Integer> trackIds) {

    public static NewPlaylist named(String name) {
        return new NewPlaylist(name, null, null, null);
    }

    public static NewPlaylist withTracks(String name, List<Integer> trackIds) {
        return new NewPlaylist(name, null, null, trackIds);
    }

    public NewPlaylist describedAs(String description) {
        return new NewPlaylist(name, description, coverUrl, trackIds);
    }
}
