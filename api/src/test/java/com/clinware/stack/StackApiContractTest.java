package com.clinware.stack;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
class StackApiContractTest {

    private static final String EMPTY_STATE = "{\"items\":[],\"size\":0,\"top\":null,\"min\":null}";

    @BeforeEach
    void emptyTheStack() {
        given().delete("/api/stack").then().statusCode(200).body(equalTo(EMPTY_STATE));
    }

    @Test
    void stateUsesStringsBottomFirst() {
        push("5");
        push("2");
        push("8").body(equalTo("{\"items\":[\"5\",\"2\",\"8\"],\"size\":3,\"top\":\"8\",\"min\":\"2\"}"));
        given().get("/api/stack").then().statusCode(200).contentType(ContentType.JSON)
                .body(equalTo("{\"items\":[\"5\",\"2\",\"8\"],\"size\":3,\"top\":\"8\",\"min\":\"2\"}"));
    }

    @Test
    void popPeekAndMinReturnTheDocumentedShapes() {
        push("7");
        push("42");
        given().get("/api/stack/peek").then().statusCode(200).body(equalTo("{\"value\":\"42\"}"));
        given().get("/api/stack/min").then().statusCode(200).body(equalTo("{\"value\":\"7\"}"));
        given().post("/api/stack/pop").then().statusCode(200).body(equalTo(
                "{\"popped\":\"42\",\"state\":{\"items\":[\"7\"],\"size\":1,\"top\":\"7\",\"min\":\"7\"}}"));
        given().contentType(ContentType.JSON).post("/api/stack/pop").then().statusCode(200).body(equalTo(
                "{\"popped\":\"7\",\"state\":" + EMPTY_STATE + "}"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-1", "9007199254740993", "9223372036854775807", "-9223372036854775808"})
    void everyLongSurvivesTheRoundTrip(String value) {
        push(value).body("top", equalTo(value)).body("min", equalTo(value));
        given().post("/api/stack/pop").then().statusCode(200).body("popped", equalTo(value));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            // not canonical
            "{\"value\":\"\"}", "{\"value\":\" \"}", "{\"value\":\" 5\"}", "{\"value\":\"5 \"}",
            "{\"value\":\"5\\n\"}", "{\"value\":\"+5\"}", "{\"value\":\"05\"}", "{\"value\":\"-05\"}",
            "{\"value\":\"-0\"}", "{\"value\":\"-\"}", "{\"value\":\"--5\"}", "{\"value\":\"1.0\"}",
            "{\"value\":\"1e3\"}", "{\"value\":\"0x10\"}", "{\"value\":\"abc\"}", "{\"value\":\"1,000\"}",
            "{\"value\":\"\u0665\"}",
            // out of range
            "{\"value\":\"9223372036854775808\"}", "{\"value\":\"-9223372036854775809\"}",
            "{\"value\":\"99999999999999999999999999\"}",
            // missing or not a string
            "{}", "{\"value\":null}", "{\"value\":42}", "{\"value\":4.2}", "{\"value\":true}",
            "{\"value\":[\"42\"]}", "{\"value\":{\"value\":\"42\"}}", "{\"Value\":\"42\"}",
            // not a usable body
            "", "null", "\"42\"", "42", "[]", "[{\"value\":\"42\"}]", "{", "{\"value\":\"42\"", "{\"value\":42abc}", "hello",
            "{\"value\":\"42\"} extra"
    })
    void invalidPushIsRejectedAndChangesNothing(String body) {
        push("1");
        assertInvalidValue(given().contentType(ContentType.JSON).body(body).post("/api/stack/push").then());
        given().get("/api/stack").then().body("size", equalTo(1));
    }

    @Test
    void pushWithoutABodyIsInvalid() {
        assertInvalidValue(given().contentType(ContentType.JSON).post("/api/stack/push").then());
        // Without a declared type the client falls back to a form content type; still a missing body.
        assertInvalidValue(given().post("/api/stack/push").then());
    }

    @Test
    void emptyStackOperationsConflict() {
        for (ValidatableResponse response : List.of(
                given().post("/api/stack/pop").then(),
                given().get("/api/stack/peek").then(),
                given().get("/api/stack/min").then())) {
            response.statusCode(409).contentType(ContentType.JSON)
                    .body("error", equalTo("STACK_EMPTY"))
                    .body("message", containsString("empty"));
        }
        given().get("/api/stack").then().statusCode(200).body(equalTo(EMPTY_STATE));
    }

    @Test
    void clientMistakesAreNotReportedAsServerErrors() {
        given().get("/api/stack/nope").then().statusCode(404).contentType(ContentType.JSON)
                .body("error", not(equalTo("INTERNAL_ERROR")));
        given().put("/api/stack").then().statusCode(405).contentType(ContentType.JSON)
                .body("error", not(equalTo("INTERNAL_ERROR")));
    }

    @Test
    void concurrentPushesAndPopsLoseNothing() throws Exception {
        int threads = 16;
        int perThread = 20;
        Set<String> popped = ConcurrentHashMap.newKeySet();

        inParallel(threads, thread -> {
            for (int i = 0; i < perThread; i++) {
                String value = String.valueOf(thread * perThread + i);
                // The snapshot must be taken in the same step as the push.
                push(value).body("top", equalTo(value));
            }
        });
        given().get("/api/stack").then().body("size", equalTo(threads * perThread));

        inParallel(threads, thread -> {
            for (int i = 0; i < perThread; i++) {
                String value = given().post("/api/stack/pop").then().statusCode(200).extract().path("popped");
                assertTrue(popped.add(value), value + " was popped twice");
            }
        });
        assertEquals(threads * perThread, popped.size());
        given().get("/api/stack").then().body(equalTo(EMPTY_STATE));
    }

    private static ValidatableResponse push(String value) {
        return given().contentType(ContentType.JSON).body("{\"value\":\"" + value + "\"}")
                .post("/api/stack/push").then().statusCode(200);
    }

    private static void assertInvalidValue(ValidatableResponse response) {
        response.statusCode(400).contentType(ContentType.JSON)
                .body("error", equalTo("INVALID_VALUE"))
                .body("message", not(equalTo("")));
    }

    private interface Task {
        void run(int thread);
    }

    private static void inParallel(int threads, Task task) throws Exception {
        try (ExecutorService pool = Executors.newFixedThreadPool(threads)) {
            List<Future<?>> futures = new ArrayList<>();
            for (int t = 0; t < threads; t++) {
                int thread = t;
                futures.add(pool.submit(() -> task.run(thread)));
            }
            for (Future<?> future : futures) {
                future.get();
            }
        }
    }
}
