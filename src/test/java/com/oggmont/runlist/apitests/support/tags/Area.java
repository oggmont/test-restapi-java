package com.oggmont.runlist.apitests.support.tags;

import io.qameta.allure.Epic;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * The area tags of API-Test-Design.md §7, one per test class: {@code @Area.Playlists} is the JUnit
 * tag {@code playlists} (run one area with {@code -Dgroups=playlists}) and the Allure epic.
 */
public final class Area {

    private Area() {
    }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("auth") @Epic("Authentication")
    public @interface Auth { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("account") @Epic("Account")
    public @interface Account { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("users") @Epic("Users")
    public @interface Users { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("playlists") @Epic("Playlists")
    public @interface Playlists { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("tracks") @Epic("Playlist tracks")
    public @interface Tracks { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("collaborators") @Epic("Collaborators")
    public @interface Collaborators { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("library") @Epic("Library")
    public @interface Library { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("follows") @Epic("Follows and favorites")
    public @interface Follows { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("catalog") @Epic("Catalog")
    public @interface Catalog { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("search") @Epic("Search")
    public @interface Search { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("reference") @Epic("Reference data")
    public @interface Reference { }

    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE}) @Retention(RetentionPolicy.RUNTIME)
    @Tag("cross") @Epic("Cross-cutting")
    public @interface Cross { }
}
