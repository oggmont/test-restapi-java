package com.oggmont.runlist.apitests.support.tags;

import io.qameta.allure.Story;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/** Category Happy path (API-Test-Design.md §5, §7): JUnit tag {@code happy}, Allure story "Happy path". */
@Target({ElementType.METHOD, ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Tag("happy")
@Story("Happy path")
public @interface Happy {
}
