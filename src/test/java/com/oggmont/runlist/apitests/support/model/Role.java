package com.oggmont.runlist.apitests.support.model;

/** {@code {"role": …}}: a collaborator's role, or an account's role in {@code /admin/users}. */
public record Role(String role) {

    public static final Role EDITOR = new Role("editor");
    public static final Role VIEWER = new Role("viewer");
    public static final Role CURATOR = new Role("curator");
    public static final Role LISTENER = new Role("listener");
}
