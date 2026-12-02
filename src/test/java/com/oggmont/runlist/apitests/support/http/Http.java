package com.oggmont.runlist.apitests.support.http;

import static io.restassured.config.HttpClientConfig.httpClientConfig;
import static io.restassured.config.LogConfig.logConfig;
import static io.restassured.config.RestAssuredConfig.config;

import com.oggmont.runlist.apitests.support.config.TestConfig;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.RestAssuredConfig;
import io.restassured.filter.Filter;
import io.restassured.http.ContentType;
import io.restassured.http.Method;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * Builds and sends every request of the suite, so they all share one configuration: the dev base
 * URL (already checked by {@link com.oggmont.runlist.apitests.support.config.DevOnlyGuard}), JSON
 * in and out, timeouts, the contract invariants and the Allure request/response attachments.
 */
public final class Http {

    private static final List<Filter> FILTERS = List.of(
            // outermost: checks the response after Allure has recorded it
            new ContractInvariantsFilter(),
            new AllureRestAssured()
                    .setRequestAttachmentName("Request")
                    .setResponseAttachmentName("Response"));

    private static final RestAssuredConfig CONFIG = config()
            .logConfig(logConfig()
                    .enableLoggingOfRequestAndResponseIfValidationFails()
                    .blacklistHeader("Authorization")
                    .enablePrettyPrinting(true))
            .httpClient(httpClientConfig()
                    .setParam("http.connection.timeout", 10_000)
                    .setParam("http.socket.timeout", 30_000));

    private Http() {
    }

    /** A request to {@code BASE_URL}, with the caller's credentials. */
    public static RequestSpecification request(Caller caller) {
        return request(caller, TestConfig.get().baseUrl());
    }

    /** A request to any root on the dev server, e.g. {@code /api/v2} for the version tests. */
    public static RequestSpecification request(Caller caller, URI root) {
        RequestSpecification spec = RestAssured.given()
                .spec(new RequestSpecBuilder()
                        .setBaseUri(root.toString())
                        .setConfig(CONFIG)
                        .setAccept(ContentType.JSON)
                        .addFilters(FILTERS)
                        .build());
        caller.authenticate(spec);
        return spec;
    }

    /** Sends a request built by a client and wraps the response. */
    public static ApiResponse send(RequestSpecification spec, Method method, String path, Object... pathParams) {
        Response response = spec.request(method, path, pathParams);
        return new ApiResponse(method + " " + expand(path, pathParams), response);
    }

    /** Adds a JSON body (or none) to the request. */
    public static RequestSpecification withBody(RequestSpecification spec, Object body) {
        Body resolved = Body.of(body);
        spec.contentType(ContentType.JSON);
        if (resolved.text() != null) {
            spec.body(resolved.text());
        }
        return spec;
    }

    public static RequestSpecification withQuery(RequestSpecification spec, Query query) {
        Map<String, Object> params = query.asMap();
        if (!params.isEmpty()) {
            spec.queryParams(params);
        }
        return spec;
    }

    public static RequestSpecification withIfMatch(RequestSpecification spec, IfMatch ifMatch) {
        if (ifMatch.isPresent()) {
            spec.header("If-Match", ifMatch.value());
        }
        return spec;
    }

    private static String expand(String path, Object... params) {
        String result = path;
        for (Object param : params) {
            result = result.replaceFirst("\\{[^}]+}", java.util.regex.Matcher.quoteReplacement(String.valueOf(param)));
        }
        return result;
    }
}
