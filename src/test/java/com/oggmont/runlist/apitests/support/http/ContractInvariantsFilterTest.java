package com.oggmont.runlist.apitests.support.http;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** The patterns behind the invariants that every response is checked against. */
@Tag("framework")
@DisplayName("Framework: contract invariants")
class ContractInvariantsFilterTest {

    @Test
    @DisplayName("timestamps: ISO 8601 UTC, with or without fractions (GEN-05)")
    void timestamps() {
        assertThat(ContractInvariantsFilter.TIMESTAMP.matcher("2026-11-05T20:43:11Z").matches()).isTrue();
        assertThat(ContractInvariantsFilter.TIMESTAMP.matcher("2026-12-01T00:34:39.227443Z").matches()).isTrue();
        assertThat(ContractInvariantsFilter.TIMESTAMP.matcher("2026-11-05T20:43:11+01:00").matches()).isFalse();
        assertThat(ContractInvariantsFilter.TIMESTAMP.matcher("2026-11-05 20:43:11").matches()).isFalse();
    }

    @Test
    @DisplayName("durations: m:ss or h:mm:ss (GEN-07)")
    void durations() {
        assertThat(ContractInvariantsFilter.DURATION.matcher("4:20").matches()).isTrue();
        assertThat(ContractInvariantsFilter.DURATION.matcher("1:02:03").matches()).isTrue();
        assertThat(ContractInvariantsFilter.DURATION.matcher("260").matches()).isFalse();
    }

    @Test
    @DisplayName("ETags: a strong, quoted integer")
    void etags() {
        assertThat(ContractInvariantsFilter.ETAG.matcher("\"12\"").matches()).isTrue();
        assertThat(ContractInvariantsFilter.ETAG.matcher("W/\"12\"").matches()).isFalse();
        assertThat(ContractInvariantsFilter.ETAG.matcher("12").matches()).isFalse();
    }
}
