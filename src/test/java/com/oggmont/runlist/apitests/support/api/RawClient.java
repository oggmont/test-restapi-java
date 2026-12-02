package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.config.TestConfig;
import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.Http;
import io.qameta.allure.Allure;
import io.restassured.http.Method;
import io.restassured.specification.RequestSpecification;
import java.util.function.Consumer;

/**
 * Any request to the dev server, by full path ({@code /api/v1/...}, {@code /api/v2/...}), for the
 * cross-cutting tests: unknown routes, versions, methods, media types, headers.
 */
public final class RawClient {

    private final Caller caller;

    RawClient(Caller caller) {
        this.caller = caller;
    }

    public ApiResponse send(Method method, String fullPath) {
        return send(method, fullPath, spec -> { });
    }

    /** {@code customize} adds headers, a body or a config to the request before it's sent. */
    public ApiResponse send(Method method, String fullPath, Consumer<RequestSpecification> customize) {
        return Allure.step("%s %s as %s".formatted(method, fullPath, caller.label()), () -> {
            RequestSpecification spec = Http.request(caller, TestConfig.get().serverRoot());
            customize.accept(spec);
            return Http.send(spec, method, fullPath);
        });
    }
}
