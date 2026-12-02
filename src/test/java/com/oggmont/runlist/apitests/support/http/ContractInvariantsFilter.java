package com.oggmont.runlist.apitests.support.http;

import com.oggmont.runlist.apitests.support.json.Json;
import com.oggmont.runlist.apitests.support.schema.JsonSchemas;
import com.oggmont.runlist.apitests.support.schema.ResponseSchema;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;

/**
 * Checks the rules every response must follow, on every response the suite receives, so no test
 * has to repeat them (API-Test-Design.md §6 "Common assertions" and X-12):
 *
 * <ul>
 *   <li>a body is {@code application/json} (a {@code 204} has none);</li>
 *   <li>every error ({@code 4xx}/{@code 5xx}) is the error envelope;</li>
 *   <li>no body anywhere contains {@code password}, {@code password_hash} or {@code auth_subject};</li>
 *   <li>timestamps ({@code *_at}) are ISO 8601 UTC (GEN-05) and {@code duration} is {@code m:ss} (GEN-07);</li>
 *   <li>an {@code ETag} is a strong, quoted integer version.</li>
 * </ul>
 *
 * A violation fails the test that made the request, with the rule and the request in the message.
 */
public final class ContractInvariantsFilter implements Filter {

    static final Pattern TIMESTAMP = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}(\\.\\d+)?Z$");
    static final Pattern DURATION = Pattern.compile("^(\\d+:)?\\d{1,2}:\\d{2}$");
    static final Pattern ETAG = Pattern.compile("^\"\\d+\"$");
    static final Set<String> SECRET_FIELDS = Set.of("password", "password_hash", "auth_subject");

    /**
     * Statuses whose body the API can't shape: {@code 406} means the client refused JSON, so the
     * server answers without a body.
     */
    private static final Set<Integer> NO_ENVELOPE = Set.of(406);

    @Override
    public Response filter(FilterableRequestSpecification request, FilterableResponseSpecification responseSpec,
            FilterContext ctx) {
        Response response = ctx.next(request, responseSpec);
        List<String> violations = check(response);
        if (!violations.isEmpty()) {
            throw new AssertionError("Contract invariant broken by %s %s → %d:%n  - %s%nBody: %s".formatted(
                    request.getMethod(), request.getURI(), response.statusCode(),
                    String.join("\n  - ", violations), abbreviate(response.asString())));
        }
        return response;
    }

    static List<String> check(Response response) {
        List<String> violations = new ArrayList<>();
        int status = response.statusCode();
        String body = response.asString();
        boolean hasBody = body != null && !body.isEmpty();

        String etag = response.header("ETag");
        if (etag != null && !ETAG.matcher(etag).matches()) {
            violations.add("ETag must match " + ETAG + " but was " + etag);
        }
        if (status == 204) {
            if (hasBody) {
                violations.add("204 must have no body");
            }
            return violations;
        }
        if (NO_ENVELOPE.contains(status) || !hasBody) {
            if (status >= 400 && !NO_ENVELOPE.contains(status)) {
                violations.add("an error must have the error envelope as its body, but it had no body");
            }
            return violations;
        }
        if (response.header("Content-Encoding") != null) {
            return violations; // left compressed on purpose (X-10): the body isn't readable JSON
        }
        String contentType = response.contentType();
        if (contentType == null || !contentType.startsWith("application/json")) {
            violations.add("Content-Type must be application/json but was " + contentType);
            return violations;
        }
        JsonNode tree;
        try {
            tree = Json.tree(body);
        } catch (JacksonException e) {
            violations.add("body is not valid JSON: " + e.getOriginalMessage());
            return violations;
        }
        if (status >= 400) {
            violations.addAll(JsonSchemas.errors(ResponseSchema.ERROR, body).stream()
                    .map(e -> "error envelope: " + e).toList());
        }
        walk(tree, "$", violations);
        return violations;
    }

    private static void walk(JsonNode node, String path, List<String> violations) {
        if (node.isObject()) {
            for (Map.Entry<String, JsonNode> field : node.properties()) {
                String name = field.getKey();
                JsonNode value = field.getValue();
                String childPath = path + "." + name;
                if (SECRET_FIELDS.contains(name)) {
                    violations.add("secret field must never be sent: " + childPath);
                }
                if (name.endsWith("_at") && value.isString() && !TIMESTAMP.matcher(value.asString()).matches()) {
                    violations.add("timestamp must be ISO 8601 UTC (GEN-05): %s = %s".formatted(childPath, value));
                }
                if (name.equals("duration") && value.isString() && !DURATION.matcher(value.asString()).matches()) {
                    violations.add("duration must be [h:]m:ss (GEN-07): %s = %s".formatted(childPath, value));
                }
                walk(value, childPath, violations);
            }
        } else if (node.isArray()) {
            for (int i = 0; i < node.size(); i++) {
                walk(node.get(i), path + "[" + i + "]", violations);
            }
        }
    }

    private static String abbreviate(String text) {
        return text == null || text.length() <= 1500 ? String.valueOf(text) : text.substring(0, 1500) + "…";
    }
}
