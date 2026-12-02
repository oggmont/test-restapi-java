package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;

/** {@code /auth}: T-AUTH-01 to T-AUTH-03. */
public final class AuthClient extends Client {

    AuthClient(Caller caller) {
        super(caller);
    }

    public ApiResponse login(Object body) {
        return post("/auth/login", body);
    }

    public ApiResponse refresh(Object body) {
        return post("/auth/refresh", body);
    }

    public ApiResponse logout(Object body) {
        return post("/auth/logout", body);
    }
}
