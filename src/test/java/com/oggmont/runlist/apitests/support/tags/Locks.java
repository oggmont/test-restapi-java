package com.oggmont.runlist.apitests.support.tags;

/**
 * Names for {@code @ResourceLock}: tests that change a shared counter take it {@code READ_WRITE};
 * the {@code serial} test that compares the counter before and after can then trust it.
 */
public final class Locks {

    /** Followers of {@code pink-floyd} ({@code {band2}}), changed by the artist-follow tests. */
    public static final String ARTIST_FOLLOWERS = "artist-followers:pink-floyd";

    /** Followers of the fixture user {@code owner}, changed by the user-follow tests. */
    public static final String OWNER_FOLLOWERS = "user-followers:owner";

    private Locks() {
    }
}
