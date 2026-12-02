package com.oggmont.runlist.apitests.support.http;

import io.restassured.specification.RequestSpecification;

/**
 * Who sends a request: the design's {@code as X} and {@code anon} (API-Test-Design.md §4.1).
 * Fixture users ({@code TestUser}) are callers too.
 */
public interface Caller {

    /** Adds this caller's credentials, if any, to the request. */
    void authenticate(RequestSpecification request);

    /** A short label for reports: {@code anon}, {@code t3fa9c1.owner}, {@code bad token}. */
    String label();

    /** No {@code Authorization} header. */
    static Caller anonymous() {
        return Anonymous.INSTANCE;
    }

    /** {@code Authorization: Bearer <token>}, with any token (valid, bad, tampered, expired). */
    static Caller bearer(String token, String label) {
        return new Bearer(token, label);
    }

    enum Anonymous implements Caller {
        INSTANCE;

        @Override
        public void authenticate(RequestSpecification request) {
            // no credentials
        }

        @Override
        public String label() {
            return "anon";
        }
    }

    record Bearer(String token, String label) implements Caller {
        @Override
        public void authenticate(RequestSpecification request) {
            request.header("Authorization", "Bearer " + token);
        }
    }
}
