package com.oggmont.runlist.apitests.support.tags;

import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/** Priority p3: limits and slow cases; nightly or before a release (API-Test-Design.md §7). Allure severity {@code MINOR}. */
@Target({ElementType.METHOD, ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Tag("p3")
@Severity(SeverityLevel.MINOR)
public @interface P3 {
}
