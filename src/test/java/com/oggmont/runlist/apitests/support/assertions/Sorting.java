package com.oggmont.runlist.apitests.support.assertions;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.Locale;

/** Orders the API documents, to compare a list with its sorted copy. */
public final class Sorting {

    /** {@code ORDER BY unaccent(lower(name))}: accent- and case-insensitive. */
    public static final Comparator<String> ACCENT_INSENSITIVE = Comparator.comparing(Sorting::fold);

    private Sorting() {
    }

    public static String fold(String text) {
        String decomposed = Normalizer.normalize(text, Normalizer.Form.NFD);
        return decomposed.replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }
}
