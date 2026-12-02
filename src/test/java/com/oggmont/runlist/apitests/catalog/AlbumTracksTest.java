package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ALBUM_TRACK_LIST;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-07 GET /albums/{id}/tracks")
@DisplayName("T-CAT-07 GET /albums/{id}/tracks")
class AlbumTracksTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-07-H1 track listing, by disc and track number")
    void listsTracksInOrder() {
        ApiResponse tracks = anon().catalog().albumTracks(catalog().albumId()).ok().matches(ALBUM_TRACK_LIST);
        int trackCount = anon().catalog().album(catalog().albumId()).ok().intPath("track_count");

        List<Map<String, Object>> items = tracks.path("items");
        assertThat(items).isSortedAccordingTo(Comparator
                .comparing((Map<String, Object> t) -> (Integer) t.get("disc_number"))
                .thenComparing(t -> (Integer) t.get("track_number")));
        assertThat(tracks.string("items[0].name")).isEqualTo("Come Together");
        assertThat(tracks.intPath("total")).isEqualTo(trackCount);
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-07-N1 unknown album")
    void unknownAlbum() {
        anon().catalog().albumTracks(MISSING_ID).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-07-I1 wrong type")
    void wrongType() {
        anon().catalog().albumTracks("abc").badRequest();
    }
}
