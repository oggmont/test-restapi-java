package com.oggmont.runlist.apitests.support.fixtures;

import java.security.SecureRandom;
import java.util.HexFormat;

/** {@code {run}}: 6 random lowercase hex characters, new for each run (API-Test-Design.md §4.1). */
public final class RunId {

    private RunId() {
    }

    public static String next() {
        byte[] bytes = new byte[3];
        new SecureRandom().nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }
}
