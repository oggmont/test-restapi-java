package com.oggmont.runlist.apitests.support.tags;

import io.qameta.allure.Epic;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * Needs the admin credentials and leaves catalog rows in the dev database (API-Test-Design.md §7,
 * §9.12). Excluded by default; run on purpose with {@code -DexcludedGroups= -Dgroups=admin}.
 */
@Target({ElementType.TYPE, ElementType.METHOD, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Tag("admin")
@Epic("Administration")
public @interface AdminOnly {
}
