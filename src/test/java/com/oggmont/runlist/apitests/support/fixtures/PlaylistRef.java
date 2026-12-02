package com.oggmont.runlist.apitests.support.fixtures;

/** A playlist the suite created: its ID, name, owner and share token (as the owner saw it). */
public record PlaylistRef(int id, String name, TestUser owner, String shareToken) {

    @Override
    public String toString() {
        return "playlist %d \"%s\"".formatted(id, name);
    }
}
