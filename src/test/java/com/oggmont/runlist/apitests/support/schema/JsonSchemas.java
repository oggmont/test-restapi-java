package com.oggmont.runlist.apitests.support.schema;

import com.networknt.schema.Error;
import com.networknt.schema.InputFormat;
import com.networknt.schema.Schema;
import com.networknt.schema.SchemaLocation;
import com.networknt.schema.SchemaRegistry;
import com.networknt.schema.SpecificationVersion;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Validates JSON bodies against the draft 2020-12 schemas in {@code src/test/resources/schemas}.
 *
 * <p>Schemas are identified by {@code $id}s under {@value #ID_PREFIX}, which the registry maps to
 * {@code classpath:schemas/}, so {@code $ref: "common.json#/$defs/timestamp"} resolves offline.
 * Compiled schemas are cached; the class is thread-safe.
 */
public final class JsonSchemas {

    static final String ID_PREFIX = "https://runlist.test/schemas/";

    private static final SchemaRegistry REGISTRY = SchemaRegistry.withDefaultDialect(
            SpecificationVersion.DRAFT_2020_12,
            builder -> builder.schemaIdResolvers(resolvers -> resolvers.mapPrefix(ID_PREFIX, "classpath:schemas/")));

    private static final Map<ResponseSchema, Schema> CACHE = new ConcurrentHashMap<>();

    private JsonSchemas() {
    }

    /** The validation errors of {@code json} against {@code schema}; empty when it is valid. */
    public static List<String> errors(ResponseSchema schema, String json) {
        Schema compiled = CACHE.computeIfAbsent(schema, s -> {
            Schema loaded = REGISTRY.getSchema(SchemaLocation.of(s.id()));
            loaded.initializeValidators();
            return loaded;
        });
        List<Error> errors = compiled.validate(json, InputFormat.JSON,
                ctx -> ctx.executionConfig(cfg -> cfg.formatAssertionsEnabled(true)));
        return errors.stream().map(Error::toString).toList();
    }

    public static void assertValid(ResponseSchema schema, String json) {
        List<String> errors = errors(schema, json);
        if (!errors.isEmpty()) {
            throw new AssertionError("Response doesn't match schema %s.json:%n  - %s%nBody: %s".formatted(
                    schema.file(), String.join("\n  - ", errors), abbreviate(json)));
        }
    }

    static String abbreviate(String json) {
        return json.length() <= 2000 ? json : json.substring(0, 2000) + "…";
    }
}
