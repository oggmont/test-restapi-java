package com.oggmont.runlist.apitests.support.model;

/** The body of {@code POST /auth/refresh} and {@code /auth/logout}. */
public record RefreshToken(String refreshToken) {
}
