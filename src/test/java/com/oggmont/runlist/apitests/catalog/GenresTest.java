package com.oggmont.runlist.apitests.catalog;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.GENRE_TREE;
import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Happy;
import com.oggmont.runlist.apitests.support.tags.P1;
import io.qameta.allure.Feature;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@Area.Catalog
@Feature("T-CAT-14 GET /genres")
@DisplayName("T-CAT-14 GET /genres")
class GenresTest extends ApiTest {

    @Test @Happy @P1
    @DisplayName("T-CAT-14-H1 the genre tree: Rock is a root, no genre twice")
    void returnsTheTree() {
        ApiResponse tree = anon().catalog().genres().ok().matches(GENRE_TREE);

        assertThat(tree.list("name", String.class)).contains("Rock");
        List<Integer> all = new ArrayList<>();
        collectIds(tree.json().getList("$"), all);
        assertThat(all).doesNotHaveDuplicates();
    }

    @SuppressWarnings("unchecked")
    private static void collectIds(List<Map<String, Object>> nodes, List<Integer> into) {
        for (Map<String, Object> node : nodes) {
            into.add(((Number) node.get("genre_id")).intValue());
            collectIds((List<Map<String, Object>>) node.get("children"), into);
        }
    }
}
