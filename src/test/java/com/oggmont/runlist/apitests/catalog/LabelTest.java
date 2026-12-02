package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.LABEL_DETAIL;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Query;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.NotFound;
import com.oggmont.runlist.apitests.support.tags.P1;
import com.oggmont.runlist.apitests.support.tags.P2;
import io.qameta.allure.Feature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-16 GET /labels/{slug}")
@DisplayName("T-CAT-16 GET /labels/{slug}")
class LabelTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-16-H1 the label with its albums")
    void showsTheLabel() {
        ApiResponse label = anon().catalog().label(catalog().labelSlug(), Query.limit(100)).ok().matches(LABEL_DETAIL);

        assertThat(label.string("name")).isEqualTo("Apple");
        assertThat(label.ids("albums.items.album_id")).contains(catalog().albumId());
    }

    @Test @NotFound @P2
    @DisplayName("T-CAT-16-N1 unknown label")
    void unknownLabel() {
        anon().catalog().label(data.missing(), Query.none()).status(404);
    }
}
