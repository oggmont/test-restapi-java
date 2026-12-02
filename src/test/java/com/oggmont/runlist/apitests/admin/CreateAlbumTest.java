package com.oggmont.runlist.apitests.admin;

import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Forbidden;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import com.oggmont.runlist.apitests.support.tags.Unauth;
import io.qameta.allure.Feature;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Feature("T-ADM-03 POST /admin/albums")
@DisplayName("T-ADM-03 POST /admin/albums")
class CreateAlbumTest extends AdminTest {

    @Test @Happy @P1
    @DisplayName("T-ADM-03-H1 an album with its artists and genres")
    void createsAnAlbum() {
        int artistId = newArtist().intPath("artist_id");

        ApiResponse created = as(admin()).admin().createAlbum(albumBody(artistId, catalog().genreId())).created();

        int albumId = created.intPath("album_id");
        assertThat(created.location()).isEqualTo("/api/v1/albums/" + albumId);
        ApiResponse album = anon().catalog().album(albumId).ok();
        assertThat(album.ids("artists.artist_id")).contains(artistId);
        assertThat(album.list("genres", String.class)).contains("Rock");
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-03-I1 two primary genres")
    void twoPrimaryGenres() {
        int artistId = newArtist().intPath("artist_id");
        Map<String, Object> body = albumBody(artistId, catalog().genreId());
        body.put("genres", List.of(
                Json.object("genre_id", catalog().genreId(), "is_primary", true),
                Json.object("genre_id", otherGenreId(), "is_primary", true)));

        as(admin()).admin().createAlbum(body).unprocessable("multiple_primary_genres");
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-03-I2 no primary genre (checked at commit)")
    void noPrimaryGenre() {
        int artistId = newArtist().intPath("artist_id");
        Map<String, Object> body = albumBody(artistId, catalog().genreId());
        body.put("genres", List.of(Json.object("genre_id", catalog().genreId(), "is_primary", false)));

        as(admin()).admin().createAlbum(body).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-03-I3 unknown artist")
    void unknownArtist() {
        as(admin()).admin().createAlbum(albumBody(MISSING_ID, catalog().genreId())).status(422);
    }

    @Test @Invalid @P2
    @DisplayName("T-ADM-03-I4 release_year doesn't match release_date")
    void releaseYearMismatch() {
        Map<String, Object> body = albumBody(newArtist().intPath("artist_id"), catalog().genreId());
        body.put("release_year", 1999);

        as(admin()).admin().createAlbum(body).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-ADM-03-E1 empty artists")
    void emptyArtists() {
        Map<String, Object> body = albumBody(newArtist().intPath("artist_id"), catalog().genreId());
        body.put("artists", List.of());

        as(admin()).admin().createAlbum(body).status(422);
    }

    @Test @Empty @P2
    @DisplayName("T-ADM-03-E2 empty object")
    void emptyObject() {
        as(admin()).admin().createAlbum(Json.object()).invalidFields("title", "artist_id");
    }

    @Test @Forbidden @P2
    @DisplayName("T-ADM-03-F1 a listener")
    void listenersCantWrite() {
        as(data.stranger()).admin().createAlbum(Json.object("title", "X")).forbidden();
    }

    @Test @Unauth @P2
    @DisplayName("T-ADM-03-U1 no token")
    void needsAToken() {
        anon().admin().createAlbum(Json.object("title", "X")).unauthorized();
    }
}
