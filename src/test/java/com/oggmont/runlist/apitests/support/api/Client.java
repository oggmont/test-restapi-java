package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.Http;
import com.oggmont.runlist.apitests.support.http.IfMatch;
import com.oggmont.runlist.apitests.support.http.Query;
import io.qameta.allure.Allure;
import io.restassured.http.Method;
import io.restassured.specification.RequestSpecification;

/**
 * Base of the endpoint clients: each method is one endpoint of API-Test-Design.md §8 and returns
 * the {@link ApiResponse} unchecked, so a test decides what to expect. Path parameters are
 * {@code Object} on purpose: tests also send {@code "abc"} where an ID belongs.
 */
abstract class Client {

    protected final Caller caller;

    Client(Caller caller) {
        this.caller = caller;
    }

    protected ApiResponse get(String path, Query query, Object... params) {
        return call(Method.GET, path, null, query, IfMatch.NONE, false, params);
    }

    protected ApiResponse post(String path, Object body, Object... params) {
        return call(Method.POST, path, body, Query.none(), IfMatch.NONE, true, params);
    }

    protected ApiResponse postEmpty(String path, Object... params) {
        return call(Method.POST, path, null, Query.none(), IfMatch.NONE, false, params);
    }

    protected ApiResponse put(String path, Object body, Object... params) {
        return call(Method.PUT, path, body, Query.none(), IfMatch.NONE, true, params);
    }

    protected ApiResponse putEmpty(String path, Object... params) {
        return call(Method.PUT, path, null, Query.none(), IfMatch.NONE, false, params);
    }

    protected ApiResponse patch(String path, Object body, IfMatch ifMatch, Object... params) {
        return call(Method.PATCH, path, body, Query.none(), ifMatch, true, params);
    }

    protected ApiResponse delete(String path, Query query, IfMatch ifMatch, Object... params) {
        return call(Method.DELETE, path, null, query, ifMatch, false, params);
    }

    protected ApiResponse call(Method method, String path, Object body, Query query, IfMatch ifMatch,
            boolean hasBody, Object... params) {
        String step = "%s %s as %s".formatted(method, path, caller.label());
        return Allure.step(step, () -> {
            RequestSpecification spec = Http.request(caller);
            if (hasBody) {
                Http.withBody(spec, body);
            } else {
                spec.noContentType(); // REST Assured would otherwise send a form content type
            }
            Http.withQuery(spec, query);
            Http.withIfMatch(spec, ifMatch);
            return Http.send(spec, method, path, params);
        });
    }
}
