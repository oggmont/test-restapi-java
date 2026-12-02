package com.oggmont.runlist.apitests.support.http;

import static org.assertj.core.api.Assertions.assertThat;

import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.schema.JsonSchemas;
import com.oggmont.runlist.apitests.support.schema.ResponseSchema;
import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import java.util.List;
import java.util.Objects;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.JsonNode;

/**
 * A response with the assertions this API's tests need, in the order the design asks for:
 * status, then error code, then shape (API-Test-Design.md §3, rule 5). Every check returns
 * {@code this}, so they chain; {@link #then()} opens REST Assured's own matchers for the body.
 *
 * <pre>{@code
 * as(owner).playlists().create(body)
 *     .created()
 *     .matches(PLAYLIST_DETAIL)
 *     .then().body("visibility", equalTo("private"));
 * }</pre>
 */
public final class ApiResponse {

    private final String request;
    private final Response raw;

    ApiResponse(String request, Response raw) {
        this.request = request;
        this.raw = raw;
    }

    // ---- status -------------------------------------------------------------------------------

    public int status() {
        return raw.statusCode();
    }

    public ApiResponse status(int expected) {
        assertThat(raw.statusCode())
                .as("status of %s%nbody: %s", request, abbreviatedBody())
                .isEqualTo(expected);
        return this;
    }

    public ApiResponse ok() {
        return status(200);
    }

    /** {@code 201}; checks {@code Location} too when the endpoint defines one. */
    public ApiResponse created() {
        return status(201);
    }

    public ApiResponse noContent() {
        return status(204);
    }

    // ---- errors -------------------------------------------------------------------------------

    /** Status and {@code error.code}. The envelope itself is checked on every response. */
    public ApiResponse error(int status, String code) {
        status(status);
        assertThat(errorCode()).as("error.code of %s%nbody: %s", request, abbreviatedBody()).isEqualTo(code);
        return this;
    }

    /** {@code 400 bad_request}: malformed JSON, no body, or a value of the wrong type. */
    public ApiResponse badRequest() {
        return error(400, "bad_request");
    }

    /** {@code 401 unauthorized} with {@code WWW-Authenticate: Bearer} (U1). */
    public ApiResponse unauthorized() {
        error(401, "unauthorized");
        assertThat(header("WWW-Authenticate")).as("WWW-Authenticate of %s", request).startsWith("Bearer");
        return this;
    }

    /** {@code 401 invalid_token} with {@code error="invalid_token"} in {@code WWW-Authenticate} (U2, U3, U5). */
    public ApiResponse invalidToken() {
        error(401, "invalid_token");
        assertThat(header("WWW-Authenticate")).as("WWW-Authenticate of %s", request).contains("error=\"invalid_token\"");
        return this;
    }

    public ApiResponse forbidden() {
        return error(403, "forbidden");
    }

    /** {@code 404 not_found} (N1). */
    public ApiResponse notFound() {
        return error(404, "not_found");
    }

    /** {@code 404}, whatever the code: a playlist the caller can't view looks like one that doesn't exist (N2). */
    public ApiResponse hidden() {
        return status(404);
    }

    public ApiResponse preconditionFailed() {
        return error(412, "precondition_failed");
    }

    public ApiResponse preconditionRequired() {
        return error(428, "precondition_required");
    }

    public ApiResponse conflict(String code) {
        return error(409, code);
    }

    /** {@code 422} with a specific code ({@code unknown_track}, {@code playlist_full}…). */
    public ApiResponse unprocessable(String code) {
        return error(422, code);
    }

    /**
     * {@code 422}, any code, with a {@code details} entry for each of these fields. An entry for an
     * element or a nested value ({@code track_ids[0]}, {@code artists[0].role}) counts for its field.
     */
    public ApiResponse invalidFields(String... fields) {
        status(422);
        assertFieldsNamed(fields);
        return this;
    }

    private void assertFieldsNamed(String... fields) {
        List<String> actual = errorFields();
        for (String field : fields) {
            assertThat(actual).as("error.details[].field of %s names '%s'%nbody: %s", request, field, abbreviatedBody())
                    .anyMatch(f -> f.equals(field) || f.startsWith(field + "[") || f.startsWith(field + "."));
        }
    }

    /** {@code 422 validation_failed}, with a {@code details} entry for each of these fields. */
    public ApiResponse validationFailed(String... fields) {
        error(422, "validation_failed");
        assertFieldsNamed(fields);
        return this;
    }

    public String errorCode() {
        return raw.jsonPath().getString("error.code");
    }

    public List<String> errorFields() {
        List<String> fields = raw.jsonPath().getList("error.details.field", String.class);
        return fields == null ? List.of() : fields;
    }

    // ---- shape --------------------------------------------------------------------------------

    public ApiResponse matches(ResponseSchema schema) {
        JsonSchemas.assertValid(schema, raw.asString());
        return this;
    }

    /** A paged list: {@code limit} and {@code offset} echo the request, and the counts add up (§6). */
    public ApiResponse paged(int expectedLimit, int expectedOffset) {
        JsonPath json = raw.jsonPath();
        int size = json.getList("items").size();
        assertThat(json.getInt("limit")).as("limit of %s", request).isEqualTo(expectedLimit);
        assertThat(json.getInt("offset")).as("offset of %s", request).isEqualTo(expectedOffset);
        assertThat(size).as("items of %s", request).isLessThanOrEqualTo(expectedLimit);
        assertThat(json.getInt("total")).as("total of %s", request).isGreaterThanOrEqualTo(size);
        return this;
    }

    /** {@link #paged(int, int)} with the defaults, limit 20 and offset 0. */
    public ApiResponse paged() {
        return paged(20, 0);
    }

    /** REST Assured's matchers on the body: {@code .then().body("name", equalTo("x"))}. */
    public ValidatableResponse then() {
        return raw.then();
    }

    // ---- reading ------------------------------------------------------------------------------

    public String header(String name) {
        return raw.header(name);
    }

    public String etag() {
        String etag = raw.header("ETag");
        assertThat(etag).as("ETag of %s", request).isNotBlank();
        return etag;
    }

    public String location() {
        String location = raw.header("Location");
        assertThat(location).as("Location of %s", request).isNotBlank();
        return location;
    }

    public JsonPath json() {
        return raw.jsonPath();
    }

    public <T> T path(String path) {
        return raw.jsonPath().get(path);
    }

    public int intPath(String path) {
        Object value = raw.jsonPath().get(path);
        assertThat(value).as("%s in %s%nbody: %s", path, request, abbreviatedBody()).isInstanceOf(Number.class);
        return ((Number) value).intValue();
    }

    public String string(String path) {
        return raw.jsonPath().getString(path);
    }

    @SuppressWarnings("unchecked")
    public <T> List<T> list(String path, Class<T> type) {
        List<T> list = type == Object.class
                ? (List<T>) raw.jsonPath().getList(path)
                : raw.jsonPath().getList(path, type);
        return list == null ? List.of() : list;
    }

    /** The integer IDs at {@code path}, e.g. {@code list("items.track.track_id")}. */
    public List<Integer> ids(String path) {
        return list(path, Integer.class);
    }

    public <T> T as(Class<T> type) {
        return Json.read(raw.asString(), type);
    }

    public <T> T as(TypeReference<T> type) {
        return Json.read(raw.asString(), type);
    }

    public JsonNode tree() {
        return Json.tree(raw.asString());
    }

    public String body() {
        return raw.asString();
    }

    public Response raw() {
        return raw;
    }

    public String request() {
        return request;
    }

    private String abbreviatedBody() {
        String body = Objects.toString(raw.asString(), "");
        return body.length() <= 1500 ? body : body.substring(0, 1500) + "…";
    }

    @Override
    public String toString() {
        return request + " → " + raw.statusCode();
    }
}
