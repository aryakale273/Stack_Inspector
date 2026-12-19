package com.clinware.stack;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectReader;

/**
 * Validated request body for POST /api/stack/push.
 *
 * <p>The body is parsed here rather than bound by Quarkus, because automatic binding
 * would turn the number 42 into the string "42" and would answer a missing body with
 * whatever status fits its content type. Here every bad body is one kind of error.
 */
public record PushRequest(long value) {

    private static final ObjectReader JSON =
            new ObjectMapper().reader().with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    /**
     * Parses a body such as {@code {"value": "42"}}.
     *
     * @throws InvalidValueException if the body or its value breaks the contract in the README
     */
    public static PushRequest parse(String body) {
        JsonNode value = readJson(body).path("value");
        if (value.isMissingNode() || value.isNull()) {
            throw new InvalidValueException("A value is required, for example {\"value\": \"42\"}");
        }
        if (!value.isTextual()) {
            throw new InvalidValueException("value must be a JSON string, for example \"42\"");
        }
        return new PushRequest(parseCanonicalLong(value.textValue()));
    }

    private static JsonNode readJson(String body) {
        if (body == null || body.isBlank()) {
            throw new InvalidValueException("Request body is required, for example {\"value\": \"42\"}");
        }
        try {
            return JSON.readTree(body);
        } catch (JsonProcessingException e) {
            throw new InvalidValueException("Request body must be valid JSON, for example {\"value\": \"42\"}");
        }
    }

    private static long parseCanonicalLong(String text) {
        try {
            long parsed = Long.parseLong(text);
            // parseLong also accepts "+5", "007", "-0" and non-ASCII digits. Only the
            // canonical spelling of a number is equal to its own toString.
            if (Long.toString(parsed).equals(text)) {
                return parsed;
            }
        } catch (NumberFormatException e) {
            // Not an integer, or out of range: reported below.
        }
        throw new InvalidValueException("value must be a whole number without leading zeros, spaces or '+', from "
                + Long.MIN_VALUE + " to " + Long.MAX_VALUE);
    }
}
