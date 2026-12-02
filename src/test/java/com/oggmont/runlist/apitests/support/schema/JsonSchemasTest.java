package com.oggmont.runlist.apitests.support.schema;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

/** Every schema loads and resolves its $refs offline; the error envelope accepts and rejects what it should. */
@Tag("framework")
@DisplayName("Framework: JSON schemas")
class JsonSchemasTest {

    @ParameterizedTest(name = "{0} compiles")
    @EnumSource(ResponseSchema.class)
    void everySchemaCompiles(ResponseSchema schema) {
        // validating anything forces every $ref to resolve; the result itself doesn't matter
        JsonSchemas.errors(schema, "{}");
    }

    @Test
    @DisplayName("the error envelope accepts a valid error")
    void acceptsAnError() {
        assertThat(JsonSchemas.errors(ResponseSchema.ERROR, """
                {"error":{"code":"validation_failed","message":"x","details":[{"field":"name","message":"y"}]}}"""))
                .isEmpty();
    }

    @Test
    @DisplayName("the error envelope rejects a code with capitals and a missing message")
    void rejectsABadError() {
        assertThat(JsonSchemas.errors(ResponseSchema.ERROR, """
                {"error":{"code":"NotFound"}}""")).hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    @DisplayName("a public profile must not carry an email or a password")
    void publicProfileHidesSecrets() {
        String profile = """
                {"user_id":1,"username":"ana","display_name":"Ana","country_code":null,"bio":null,"avatar_url":null,
                 "is_verified":false,"follower_count":0,"following_count":0,"email":"a@b.c","password":"x"}""";
        assertThat(JsonSchemas.errors(ResponseSchema.USER_PROFILE, profile)).isNotEmpty();
    }
}
