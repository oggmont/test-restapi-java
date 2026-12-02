package com.oggmont.runlist.apitests.cross;

import static com.oggmont.runlist.apitests.support.schema.ResponseSchema.ERROR;
import static org.junit.jupiter.api.Assertions.assertAll;

import com.oggmont.runlist.apitests.support.ApiTest;
import com.oggmont.runlist.apitests.support.http.Body;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.model.AddTracks;
import com.oggmont.runlist.apitests.support.tags.Area;
import com.oggmont.runlist.apitests.support.tags.Invalid;
import com.oggmont.runlist.apitests.support.tags.P1;
import io.qameta.allure.Feature;
import io.restassured.http.Method;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * X-12: every error is the envelope. ContractInvariantsFilter checks this on every response of the
 * suite; this test shows it once per status, so the report has one place that names the rule.
 */
@Area.Cross
@Feature("X-12 error envelope")
@DisplayName("X-12 error envelope everywhere")
class ErrorEnvelopeTest extends ApiTest {

    @Test @Invalid @P1
    @DisplayName("X-12 every error status uses the envelope")
    void everyErrorUsesTheEnvelope() {
        assertAll(
                () -> anon().auth().login(Body.malformed()).status(400).matches(ERROR),
                () -> anon().account().me().status(401).matches(ERROR),
                () -> as(data.stranger()).collaborators().list(data.plPublic().id()).status(403).matches(ERROR),
                () -> anon().catalog().artist(data.missing()).status(404).matches(ERROR),
                () -> as(data.stranger()).raw().send(Method.PUT, "/api/v1/artists").status(405).matches(ERROR),
                () -> as(data.stranger()).playlists().update(data.plPrivate().id(), Json.object("name", "x"), IfMatch.STALE).status(404).matches(ERROR),
                () -> anon().auth().login(Json.object()).status(422).matches(ERROR),
                () -> as(data.owner()).tracks().add(data.plPrivate().id(), AddTracks.append(1), IfMatch.NONE).status(428).matches(ERROR));
    }
}
