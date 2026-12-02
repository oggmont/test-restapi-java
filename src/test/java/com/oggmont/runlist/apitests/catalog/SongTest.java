package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.SONG_DETAIL;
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
@Feature("T-CAT-11 GET /songs/{id}")
@DisplayName("T-CAT-11 GET /songs/{id}")
class SongTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-11-H1 song with credits")
    void showsTheSongWithCredits() {
        ApiResponse song = anon().catalog().song(catalog().songId()).ok().matches(SONG_DETAIL);

        assertThat(song.string("title")).isEqualTo("Something");
        List<Map<String, Object>> credits = song.path("credits");
        assertThat(credits).anySatisfy(c -> assertThat(c)
                .containsEntry("name", "George Harrison")
                .containsEntry("role", "writer"));
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-11-N1 unknown song")
    void unknownSong() {
        anon().catalog().song(MISSING_ID).status(404);
    }

    @Test @Invalid @P2
    @DisplayName("T-CAT-11-I1 wrong type")
    void wrongType() {
        anon().catalog().song("abc").badRequest();
    }
}
