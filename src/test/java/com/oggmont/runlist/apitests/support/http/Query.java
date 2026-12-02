package com.oggmont.runlist.apitests.support.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Query parameters, in order. Values are sent as text, so a test can send wrong types
 * ({@code limit=abc}) or empty values ({@code q=}) as easily as valid ones.
 */
public final class Query {

    private final Map<String, Object> params;

    private Query(Map<String, Object> params) {
        this.params = params;
    }

    public static Query none() {
        return new Query(Map.of());
    }

    /** {@code Query.of("limit", 5, "offset", 10)}. */
    public static Query of(Object... namesAndValues) {
        return none().and(namesAndValues);
    }

    /** {@code limit} and {@code offset}. */
    public static Query page(Object limit, Object offset) {
        return of("limit", limit, "offset", offset);
    }

    public static Query limit(Object limit) {
        return of("limit", limit);
    }

    /** A copy with more parameters. */
    public Query and(Object... namesAndValues) {
        if (namesAndValues.length % 2 != 0) {
            throw new IllegalArgumentException("Pass names and values in pairs");
        }
        Map<String, Object> copy = new LinkedHashMap<>(params);
        for (int i = 0; i < namesAndValues.length; i += 2) {
            copy.put((String) namesAndValues[i], String.valueOf(namesAndValues[i + 1]));
        }
        return new Query(copy);
    }

    public Map<String, Object> asMap() {
        return Collections.unmodifiableMap(params);
    }

    @Override
    public String toString() {
        return params.toString();
    }
}
