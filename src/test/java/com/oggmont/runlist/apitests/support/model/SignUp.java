package com.oggmont.runlist.apitests.support.model;

/** {@code POST /users}. Null components are left out of the JSON. */
public record SignUp(String username, String displayName, String email, String password, String countryCode) {

    public static SignUp of(String username, String password) {
        return new SignUp(username, username, username + "@example.com", password, null);
    }

    public SignUp withCountry(String countryCode) {
        return new SignUp(username, displayName, email, password, countryCode);
    }

    public SignUp withDisplayName(String displayName) {
        return new SignUp(username, displayName, email, password, countryCode);
    }

    public SignUp withEmail(String email) {
        return new SignUp(username, displayName, email, password, countryCode);
    }

    public SignUp withUsername(String username) {
        return new SignUp(username, displayName, email, password, countryCode);
    }

    public SignUp withPassword(String password) {
        return new SignUp(username, displayName, email, password, countryCode);
    }
}
