package com.oggmont.runlist.apitests.support.fixtures;

import com.oggmont.runlist.apitests.support.api.Api;
import com.oggmont.runlist.apitests.support.api.CatalogClient;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
import io.qameta.allure.Step;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Catalog rows the tests use, resolved once per run by stable keys (API-Test-Design.md §4.4).
 * IDs change when the seed changes, so they are looked up by slug, never hard-coded.
 *
 * @param albumId   Abbey Road
 * @param labelSlug Abbey Road's label (Apple)
 * @param tracks    the first 5 tracks of Abbey Road: {t1} Come Together, {t2} Something, …
 * @param songId    the song of {t2}, Something (George Harrison)
 * @param personId  George Harrison, from The Beatles' members
 * @param genreId   Rock
 * @param many      21 distinct track IDs, for the 20-track limit
 */
public record Catalog(int albumId, String labelSlug, List<Integer> tracks, int songId, int personId, int genreId,
        List<Integer> many) {

    /** The Beatles: group, GB, formed 1960, disbanded 1970. */
    public static final String BAND = "the-beatles";
    /** Pink Floyd: Richard Wright has two stints. */
    public static final String BAND2 = "pink-floyd";
    /** José José: a solo artist linked to a person. */
    public static final String SOLO = "jose-jose";
    public static final String ALBUM_SLUG = "abbey-road";

    @Step("Resolve the catalog fixtures by slug")
    static Catalog resolve() {
        CatalogClient catalog = Api.anon().catalog();
        ApiResponse album = catalog.artistAlbum(BAND, ALBUM_SLUG).ok();
        int albumId = album.intPath("album_id");
        String labelSlug = album.string("label.slug");

        ApiResponse albumTracks = catalog.albumTracks(albumId).ok();
        List<Integer> tracks = albumTracks.ids("items.track_id").subList(0, 5);
        int songId = albumTracks.intPath("items[1].song_id");

        List<Map<String, Object>> members = catalog.members(BAND).ok().path("items");
        int personId = members.stream()
                .filter(m -> "George Harrison".equals(m.get("name")))
                .map(m -> ((Number) m.get("person_id")).intValue())
                .findFirst().orElseThrow(() -> new IllegalStateException("George Harrison isn't a member of " + BAND));

        int genreId = findGenre(catalog.genres().ok().json().getList("$"), "Rock");

        Set<Integer> many = new LinkedHashSet<>();
        while (many.size() < 21) {
            many.addAll(catalog.randomTracks(Query.limit(25)).ok().ids("items.track_id"));
        }
        return new Catalog(albumId, labelSlug, List.copyOf(tracks), songId, personId, genreId,
                List.copyOf(new ArrayList<>(many).subList(0, 21)));
    }

    @SuppressWarnings("unchecked")
    private static int findGenre(List<Map<String, Object>> nodes, String name) {
        for (Map<String, Object> node : nodes) {
            if (name.equals(node.get("name"))) {
                return ((Number) node.get("genre_id")).intValue();
            }
            List<Map<String, Object>> children = (List<Map<String, Object>>) node.get("children");
            if (children != null) {
                int found = findGenre(children, name);
                if (found > 0) {
                    return found;
                }
            }
        }
        return -1;
    }

    /** {t1}: Come Together. */
    public int t1() {
        return tracks.get(0);
    }

    /** {t2}: Something. */
    public int t2() {
        return tracks.get(1);
    }

    public int t3() {
        return tracks.get(2);
    }

    public int t4() {
        return tracks.get(3);
    }

    public int t5() {
        return tracks.get(4);
    }

    /** {t1}, {t2}, {t3}: the content of every fixture playlist. */
    public List<Integer> firstThree() {
        return tracks.subList(0, 3);
    }

    /** The first {@code n} of the 21 distinct tracks. */
    public List<Integer> many(int n) {
        return many.subList(0, n);
    }
}
