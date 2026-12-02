package com.oggmont.runlist.apitests.support.model;

/** The answer of login and refresh. */
public record TokenPair(String accessToken, String tokenType, long expiresIn, String refreshToken) {
}
