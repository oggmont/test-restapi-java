package com.oggmont.runlist.apitests.support.tags;

import io.qameta.allure.Story;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/** Category Empty input (API-Test-Design.md §5, §7): JUnit tag {@code empty}, Allure story "Empty input". */
@Target({ElementType.METHOD, ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Tag("empty")
@Story("Empty input")
public @interface Empty {
}
