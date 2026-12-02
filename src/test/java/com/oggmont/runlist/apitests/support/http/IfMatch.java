package com.oggmont.runlist.apitests.support.http;

/**
 * The {@code If-Match} header of a playlist write. Versions are opaque: tests send back the ETag
 * they read and never compute the next one (API-Test-Design.md §3, rule 6).
 */
public record IfMatch(String value) {

    /** {@code "999999"}: a version that doesn't match (P1). */
    public static final IfMatch STALE = new IfMatch("\"999999\"");

    /** No {@code If-Match} header (P2). */
    public static final IfMatch NONE = new IfMatch(null);

    /** The ETag exactly as the API sent it. */
    public static IfMatch of(String etag) {
        if (etag == null || etag.isBlank()) {
            throw new IllegalArgumentException("No ETag to send back");
        }
        return new IfMatch(etag);
    }

    /** {@code W/"<version>"}: a weak tag, which never matches (P3, PL-25). */
    public static IfMatch weak(String etag) {
        return new IfMatch("W/" + etag);
    }

    public boolean isPresent() {
        return value != null;
    }
}
