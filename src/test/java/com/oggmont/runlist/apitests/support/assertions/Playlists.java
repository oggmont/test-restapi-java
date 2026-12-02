package com.oggmont.runlist.apitests.support.assertions;

import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.api.Api;
import com.oggmont.runlist.apitests.support.fixtures.PlaylistRef;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
import java.util.List;
import java.util.stream.IntStream;

/** Reads and checks a playlist's track list the way §9.5 asks after every write. */
public final class Playlists {

    private Playlists() {
    }

    /** The playlist's entries, read as its owner (all of them, up to 100). */
    public static ApiResponse entries(PlaylistRef playlist) {
        return Api.as(playlist.owner()).tracks().list(playlist.id(), Query.limit(100)).ok();
    }

    /** The track IDs in position order. */
    public static List<Integer> trackOrder(PlaylistRef playlist) {
        ApiResponse entries = entries(playlist);
        assertContiguous(entries);
        return entries.ids("items.track.track_id");
    }

    /** The current ETag, from a {@code GET} just before a write ({@code {etag}}). */
    public static String etag(PlaylistRef playlist) {
        return Api.as(playlist.owner()).playlists().get(playlist.id()).ok().etag();
    }

    /** Positions are {@code 1..n} with no gaps (PLT-12). */
    public static void assertContiguous(ApiResponse entries) {
        List<Integer> positions = entries.ids("items.position");
        assertThat(positions).as("positions of %s", entries.request())
                .containsExactlyElementsOf(IntStream.rangeClosed(1, positions.size()).boxed().toList());
    }
}
