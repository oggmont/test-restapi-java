package com.oggmont.runlist.apitests.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("T-ADM-05 PUT /admin/albums/{id}/genres")
@DisplayName("T-ADM-05 PUT /admin/albums/{id}/genres")
class SetAlbumGenresTest extends AdminTest {

    private static Map<String, Object> genres(Object... genres) {
        return Json.object("genres", List.of(genres));
    }

    @Test @Happy @P1
    @DisplayName("T-ADM-05-H1 replace the genres")
    void replacesTheGenres() {
        int albumId = newAlbum().intPath("album_id");

        as(admin()).admin().setAlbumGenres(albumId, genres(Json.object("genre_id", catalog().genreId(), "is_primary", true))).ok();

        assertThat(anon().catalog().album(albumId).ok().string("primary_genre")).isEqualTo("Rock");
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-05-I1 not exactly one primary")
    void notExactlyOnePrimary() {
        int albumId = newAlbum().intPath("album_id");
        int other = otherGenreId();
        assertAll(
                () -> as(admin()).admin().setAlbumGenres(albumId,
                        genres(Json.object("genre_id", catalog().genreId(), "is_primary", false))).status(422),
                () -> as(admin()).admin().setAlbumGenres(albumId, genres(
                        Json.object("genre_id", catalog().genreId(), "is_primary", true),
                        Json.object("genre_id", other, "is_primary", true))).status(422));
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-05-I2 unknown genre")
    void unknownGenre() {
        as(admin()).admin().setAlbumGenres(newAlbum().intPath("album_id"),
                genres(Json.object("genre_id", MISSING_ID, "is_primary", true))).status(422);
    }

    @Test @NotFound @P2
    @DisplayName("T-ADM-05-N1 unknown album")
    void unknownAlbum() {
        as(admin()).admin().setAlbumGenres(MISSING_ID, genres(Json.object("genre_id", catalog().genreId(), "is_primary", true)))
                .status(404);
    }

    @Test @Empty @P2
    @DisplayName("T-ADM-05-E1 empty object")
    void emptyObject() {
        as(admin()).admin().setAlbumGenres(MISSING_ID, Json.object()).invalidFields("genres");
    }

    @Test @Forbidden @P2
    @DisplayName("T-ADM-05-F1 a listener")
    void listenersCantWrite() {
        as(data.stranger()).admin().setAlbumGenres(catalog().albumId(),
                genres(Json.object("genre_id", catalog().genreId(), "is_primary", true))).forbidden();
    }

    @Test @Unauth @P2
    @DisplayName("T-ADM-05-U1 no token")
    void needsAToken() {
        anon().admin().setAlbumGenres(catalog().albumId(), genres()).unauthorized();
    }
}
