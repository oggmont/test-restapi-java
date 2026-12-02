package com.oggmont.runlist.apitests.support.model;

/** {@code POST /auth/login}: {@code username} also accepts the email. */
public record Login(String username, String password) {
}
