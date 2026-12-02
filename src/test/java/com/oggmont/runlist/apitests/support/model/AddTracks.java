package com.oggmont.runlist.apitests.support.model;

import java.util.List;

/** {@code POST /playlists/{id}/tracks}: appends, or inserts at {@code position}. */
public record AddTracks(List<Integer> trackIds, Integer position) {

    public static AddTracks append(Integer... trackIds) {
        return new AddTracks(List.of(trackIds), null);
    }

    public static AddTracks append(List<Integer> trackIds) {
        return new AddTracks(trackIds, null);
    }

    public AddTracks at(int position) {
        return new AddTracks(trackIds, position);
    }
}
