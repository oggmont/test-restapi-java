package com.oggmont.runlist.apitests.support.model;

/** {@code PUT /me/password}. */
public record PasswordChange(String currentPassword, String newPassword) {
}
