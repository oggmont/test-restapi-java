package com.oggmont.runlist.apitests.support.api;

import com.oggmont.runlist.apitests.support.http.ApiResponse;
import com.oggmont.runlist.apitests.support.http.Caller;
import com.oggmont.runlist.apitests.support.http.Query;

/** {@code /search} (T-SRC-01) and {@code /reference/{name}} (T-REF-01). */
public final class SearchClient extends Client {

    SearchClient(Caller caller) {
        super(caller);
    }

    public ApiResponse search(Query query) {
        return get("/search", query);
    }

    public ApiResponse reference(Object name) {
        return get("/reference/{name}", Query.none(), name);
    }
}
