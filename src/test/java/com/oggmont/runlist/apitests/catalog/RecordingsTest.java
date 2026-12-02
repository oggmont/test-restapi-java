package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.RECORDINGS;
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
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-12 GET /songs/{id}/recordings")
@DisplayName("T-CAT-12 GET /songs/{id}/recordings")
class RecordingsTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-12-H1 every recording of the song")
    void listsEveryRecording() {
        ApiResponse recordings = anon().catalog().recordings(catalog().songId()).ok().matches(RECORDINGS);

        assertThat(recordings.list("song.credits", Object.class)).isNotEmpty();
        List<Map<String, Object>> items = recordings.path("items");
        assertThat(items).anySatisfy(r -> assertThat(r)
                .containsEntry("track_id", catalog().t2())
                .containsEntry("album_title", "Abbey Road")
                .containsEntry("release_year", 1969));
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-12-N1 unknown song")
    void unknownSong() {
        anon().catalog().recordings(MISSING_ID).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-12-I1 wrong type")
    void wrongType() {
        anon().catalog().recordings("abc").badRequest();
    }
}
