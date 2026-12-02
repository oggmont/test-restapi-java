package com.oggmont.runlist.apitests.playlists;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.PLAYLIST_SAMPLE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.assertions.Playlists;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Empty;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Playlists
@Feature("T-PL-05 GET /playlists/random")
@DisplayName("T-PL-05 GET /playlists/random")
class RandomPlaylistsTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-PL-05-H1 random public playlists, anon: no total")
    void picksPublicPlaylists() {
        ApiResponse sample = anon().playlists().random(Query.limit(5)).ok().matches(PLAYLIST_SAMPLE);

        assertThat(sample.list("items", Object.class)).hasSizeLessThanOrEqualTo(5);
        assertThat(sample.list("items.visibility", String.class)).containsOnly("public");
    }

    @Test @Happy @P2
    @DisplayName("T-PL-05-H2 excludes the caller's own playlists and favorites")
    void excludesTheCallersOwn() {
        assertThat(as(data.owner()).playlists().random(Query.limit(100)).ok().ids("items.playlist_id"))
                .doesNotContain(data.plPublic().id());
    }

    @Test @Happy @P2
    @DisplayName("T-PL-05-H3 other users' public playlists")
    void includesOtherUsersPlaylists() {
        assertThat(as(data.stranger()).playlists().random(Query.limit(100)).ok().ids("items.playlist_id"))
                .contains(data.plPublic().id());
    }

    @Test @Happy @P2
    @DisplayName("T-PL-05-H4 exclude")
    void excludesTheGivenIds() {
        assertThat(as(data.stranger()).playlists().random(Query.of("limit", 100, "exclude", data.plPublic().id())).ok()
                .ids("items.playlist_id"))
                .doesNotContain(data.plPublic().id());
    }

    @Test @Happy @P2
    @DisplayName("T-PL-05-H5 default limit is 12")
    void defaultsTo12() {
        assertThat(anon().playlists().random(Query.none()).ok().list("items", Object.class)).hasSizeLessThanOrEqualTo(12);
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-05-I1 limit out of range")
    void refusesLimitOutOfRange() {
        assertAll(
                () -> anon().playlists().random(Query.limit(0)).status(422),
                () -> anon().playlists().random(Query.limit(101)).status(422));
    }

    @Test @Invalid @P2
    @DisplayName("T-PL-05-I2 wrong type")
    void refusesWrongTypes() {
        assertAll(
                () -> anon().playlists().random(Query.limit("abc")).badRequest(),
                () -> anon().playlists().random(Query.of("exclude", "abc")).badRequest());
    }

    @Test @Empty @P2
    @DisplayName("T-PL-05-E empty exclude")
    void acceptsAnEmptyExclude() {
        anon().playlists().random(Query.of("exclude", "")).ok();
    }
}
