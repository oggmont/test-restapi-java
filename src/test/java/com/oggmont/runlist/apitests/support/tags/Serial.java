package com.oggmont.runlist.apitests.support.tags;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/**
 * Compares a shared counter before and after (API-Test-Design.md §3 rule 9): tagged {@code serial}.
 * Pair it with a {@code @ResourceLock} from {@link Locks} so parallel tests that move the same
 * counter wait for it.
 */
@Target({ElementType.METHOD, ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Tag("serial")
public @interface Serial {
}
