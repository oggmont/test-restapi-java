package com.oggmont.runlist.apitests.support.http;

import com.oggmont.runlist.apitests.support.json.Json;

/**
 * A request body. Client methods take {@code Object}: a record or map is sent as JSON, and these
 * values cover the cases that aren't valid JSON objects (API-Test-Design.md §5, I1 and E1).
 */
public sealed interface Body {

    /** The text to send, or null for no body. */
    String text();

    /** {@code {"username": } — malformed JSON (I1). */
    static Body malformed() {
        return Raw.MALFORMED;
    }

    /** No body at all, but still {@code Content-Type: application/json} (E1). */
    static Body none() {
        return None.INSTANCE;
    }

    /** Exactly this text, unchecked. */
    static Body raw(String text) {
        return new Raw(text);
    }

    /** Turns whatever a client method received into a body. */
    static Body of(Object value) {
        if (value == null) {
            return none();
        }
        if (value instanceof Body body) {
            return body;
        }
        if (value instanceof String text) {
            return new Raw(text);
        }
        return new Raw(Json.write(value));
    }

    record Raw(String text) implements Body {
        static final Raw MALFORMED = new Raw("{\"username\": ");
    }

    enum None implements Body {
        INSTANCE;

        @Override
        public String text() {
            return null;
        }
    }
}
