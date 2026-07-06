package com.zwift.reproducer

import io.restassured.RestAssured.given
import org.hamcrest.CoreMatchers.`is`
import org.hamcrest.CoreMatchers.nullValue
import org.junit.jupiter.api.Test

/**
 * Base test class with all test logic.
 * 
 * Subclasses only need to specify the QuarkusTestProfile (enabled vs disabled).
 * The SAME tests run in both configurations - they just pass or fail differently!
 */
abstract class KotlinModuleFeaturesTestBase {

    @Test
    fun `test default parameter values - missing fields use defaults`() {
        // Send JSON with only required field - defaults should be applied
        given()
            .contentType("application/json")
            .body("""{"name":"Alice"}""")
            .`when`()
            .post("/test/person-with-defaults")
            .then()
            .statusCode(200)
            .body("name", `is`("Alice"))
            .body("age", `is`(0))           
            .body("active", `is`(true))     
            .body("email", nullValue())
    }

    @Test
    fun `test default parameter values - all fields provided`() {
        given()
            .contentType("application/json")
            .body("""{"name":"Bob","age":25,"active":false,"email":"bob@test.com"}""")
            .`when`()
            .post("/test/person-with-defaults")
            .then()
            .statusCode(200)
            .body("name", `is`("Bob"))
            .body("age", `is`(25))
            .body("active", `is`(false))
            .body("email", `is`("bob@test.com"))
    }

    @Test
    fun `test nullable types - null allowed for nullable fields`() {
        given()
            .contentType("application/json")
            .body("""{"id":"user456","email":null}""")
            .`when`()
            .post("/test/user-with-nullability")
            .then()
            .statusCode(200)
            .body("id", `is`("user456"))
            .body("email", nullValue())
            .body("phone", nullValue())
    }

    @Test
    fun `test nullable types - null NOT allowed for non-nullable fields`() {
        // Trying to set null on non-nullable field should be rejected
        // jackson-module-kotlin enforces non-null types and returns 400 Bad Request
        given()
            .contentType("application/json")
            .body("""{"id":null,"email":"test@example.com"}""")
            .`when`()
            .post("/test/user-with-nullability")
            .then()
            .statusCode(400)  // ✅ With jackson-module-kotlin: 400 Bad Request
                              // ❌ With reflection-free: 500 Internal Server Error
    }

    @Test
    fun `test boolean is prefix - should keep isActive and isEligible`() {
        val response = given()
            .`when`()
            .get("/test/status-with-is-prefix")
            .then()
            .statusCode(200)
            .extract()
            .asString()

        println("JSON Response: $response")

        given()
            .`when`()
            .get("/test/status-with-is-prefix")
            .then()
            .statusCode(200)
            .body("isActive", `is`(true))
            .body("isEligible", `is`(false))
            .body("name", `is`("Test Status"))
    }

    @Test
    fun `test boolean is prefix - round trip serialization`() {
        val json = """{"isActive":true,"isEligible":false,"name":"Round Trip"}"""
        
        given()
            .contentType("application/json")
            .body(json)
            .`when`()
            .post("/test/status-with-is-prefix")
            .then()
            .statusCode(200)
            .body("isActive", `is`(true))
            .body("isEligible", `is`(false))
            .body("name", `is`("Round Trip"))
    }

    @Test
    fun `test complex dto with defaults and collections`() {
        given()
            .contentType("application/json")
            .body("""{"name":"Minimal"}""")
            .`when`()
            .post("/test/complex")
            .then()
            .statusCode(200)
            .body("name", `is`("Minimal"))
            .body("count", `is`(100))
            .body("isEnabled", `is`(true))
            .body("tags.size()", `is`(0))
            .body("metadata", nullValue())
    }

    @Test
    fun `test complex dto - full object`() {
        val response = given()
            .`when`()
            .get("/test/complex")
            .then()
            .statusCode(200)
            .extract()
            .asString()

        println("Complex DTO JSON: $response")

        given()
            .`when`()
            .get("/test/complex")
            .then()
            .statusCode(200)
            .body("name", `is`("Complex Object"))
            .body("count", `is`(42))
            .body("isEnabled", `is`(true))
            .body("tags.size()", `is`(2))
            .body("tags[0]", `is`("tag1"))
            .body("metadata.key1", `is`("value1"))
    }
}
