package com.oggmont.runlist.apitests.support.tags;

import io.qameta.allure.Story;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import org.junit.jupiter.api.Tag;

/** Category Precondition (API-Test-Design.md §5, §7): JUnit tag {@code precondition}, Allure story "Precondition". */
@Target({ElementType.METHOD, ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Tag("precondition")
@Story("Precondition")
public @interface Precondition {
}
