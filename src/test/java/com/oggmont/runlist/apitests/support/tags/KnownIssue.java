package com.oggmont.runlist.apitests.support.tags;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * The case fails because the API differs from the design, and the difference is recorded in
 * docs/FINDINGS.md. The test keeps asserting the design; pair it with {@code @Issue("F-nn")}.
 * {@code -DexcludedGroups=admin,known-issue} gives a run without the known failures.
 */
@Target({ElementType.METHOD, ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Tag("known-issue")
public @interface KnownIssue {
}
