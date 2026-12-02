package com.oggmont.runlist.apitests.support.fixtures;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

/**
 * Provides {@link TestData} (one per run, in the root store, closed after the last test) and
 * {@link Fresh} (one per test, closed right after it) to the tests.
 *
 * <p>The root store makes the setup run once even with parallel test classes, and JUnit closes
 * both {@link AutoCloseable}s itself, so cleanup also runs when a test fails.
 */
public final class ApiTestExtension implements BeforeAllCallback, ParameterResolver {

    private static final ExtensionContext.Namespace NAMESPACE = ExtensionContext.Namespace.create(ApiTestExtension.class);

    @Override
    public void beforeAll(ExtensionContext context) {
        testData(context);
    }

    @Override
    public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
        Class<?> type = parameter.getParameter().getType();
        return type == TestData.class || type == Fresh.class;
    }

    @Override
    public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
        Class<?> type = parameter.getParameter().getType();
        TestData data = testData(context);
        if (type == TestData.class) {
            return data;
        }
        return context.getStore(NAMESPACE).computeIfAbsent(Fresh.class, k -> new Fresh(data), Fresh.class);
    }

    /**
     * The run's fixtures, created once. A failed setup is remembered too, so the remaining classes
     * fail at once with the same cause instead of each trying (and waiting) again.
     */
    private static TestData testData(ExtensionContext context) {
        return context.getRoot().getStore(NAMESPACE).computeIfAbsent(Setup.class, k -> Setup.run(), Setup.class).get();
    }

    /** The outcome of {@link TestData#create()}: the data, or why it couldn't be created. Closing it deletes the data. */
    private record Setup(TestData data, RuntimeException failure) implements AutoCloseable {

        static Setup run() {
            try {
                return new Setup(TestData.create(), null);
            } catch (Exception | AssertionError e) { // includes REST Assured's unchecked ConnectException
                return new Setup(null, e instanceof RuntimeException r ? r : new IllegalStateException(e.getMessage(), e));
            }
        }

        TestData get() {
            if (failure != null) {
                throw new IllegalStateException("The run's setup failed: " + failure.getMessage(), failure);
            }
            return data;
        }

        @Override
        public void close() {
            if (data != null) {
                data.close();
            }
        }
    }
}
