package com.oggmont.runlist.apitests.support;

import com.oggmont.runlist.apitests.support.api.Api;
import com.oggmont.runlist.apitests.support.fixtures.ApiTestExtension;
import com.oggmont.runlist.apitests.support.fixtures.Catalog;
import com.oggmont.runlist.apitests.support.fixtures.Fresh;
import com.oggmont.runlist.apitests.support.fixtures.TestData;
import com.oggmont.runlist.apitests.support.http.Caller;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Base class of every API test: the run's fixtures ({@link #data}), the test's own resources
 * ({@link #fresh}, deleted after the test) and the entry points {@link #anon()} and {@link #as}.
 *
 * <p>One test class per endpoint ({@code T-<AREA>-<NN>}), one method per case, and each
 * {@code @DisplayName} starts with the case ID (API-Test-Design.md §14).
 */
@ExtendWith(ApiTestExtension.class)
public abstract class ApiTest {

    /** {@code {missing_id}}: a numeric ID that doesn't exist. */
    protected static final int MISSING_ID = 999_999_999;

    /** {@code {bad_token}}. */
    protected static final String BAD_TOKEN = "not-a-jwt";

    protected TestData data;
    protected Fresh fresh;

    @BeforeEach
    void wireFixtures(TestData data, Fresh fresh) {
        this.data = data;
        this.fresh = fresh;
    }

    /** The request sends no {@code Authorization} header. */
    protected static Api anon() {
        return Api.anon();
    }

    /** The request sends {@code Authorization: Bearer {caller.token}}. */
    protected static Api as(Caller caller) {
        return Api.as(caller);
    }

    protected Catalog catalog() {
        return data.catalog();
    }

    /** A string of {@code n} copies of {@code c}, for length limits. */
    protected static String repeat(char c, int n) {
        return String.valueOf(c).repeat(n);
    }
}
