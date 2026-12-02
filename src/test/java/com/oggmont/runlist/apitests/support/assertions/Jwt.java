package com.oggmont.runlist.apitests.support.assertions;

import com.oggmont.runlist.apitests.support.json.Json;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import tools.jackson.databind.JsonNode;

/** Reads a JWT's header and claims without checking its signature (T-AUTH-01 H4). */
public record Jwt(JsonNode header, JsonNode claims, String signature) {

    public static Jwt decode(String token) {
        String[] parts = token.split("\\.");
        if (parts.length != 3) {
            throw new AssertionError("A JWT has three dot-separated parts: " + token);
        }
        return new Jwt(part(parts[0]), part(parts[1]), parts[2]);
    }

    /** The same token with its last 4 characters changed: a bad signature ({@code {tampered_token}}). */
    public static String tamper(String token) {
        String head = token.substring(0, token.length() - 4);
        String tail = token.substring(token.length() - 4);
        return head + (tail.equals("AAAA") ? "BBBB" : "AAAA");
    }

    private static JsonNode part(String base64Url) {
        return Json.tree(new String(Base64.getUrlDecoder().decode(base64Url), StandardCharsets.UTF_8));
    }
}
