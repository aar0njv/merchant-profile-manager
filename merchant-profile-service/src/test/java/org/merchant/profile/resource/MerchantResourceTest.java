package org.merchant.profile.resource;

import io.quarkus.narayana.jta.QuarkusTransaction;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.merchant.profile.repository.MerchantRepository;

import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.equalToIgnoringCase;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class MerchantResourceTest {

    private static final String BASE_PATH = "/api/v1/merchants";
    private static final String PROBLEM_JSON = "application/problem+json";

    @Inject
    MerchantRepository merchantRepository;

    @BeforeEach
    void cleanDatabase() {
        QuarkusTransaction.requiringNew().run(() -> merchantRepository.deleteAll());
    }

    private Map<String, Object> validCreatePayload(String email, String displayName) {
        return Map.ofEntries(
                Map.entry("legalName", displayName + " Private Limited"),
                Map.entry("displayName", displayName),
                Map.entry("businessType", "PRIVATE_LIMITED"),
                Map.entry("mcc", "5411"),
                Map.entry("email", email),
                Map.entry("phone", "+919876543210"),
                Map.entry("addressLine1", "42 MG Road"),
                Map.entry("addressLine2", "Floor 2, Indiranagar"),
                Map.entry("city", "Bengaluru"),
                Map.entry("state", "Karnataka"),
                Map.entry("postalCode", "560038"),
                Map.entry("country", "IN")
        );
    }

    private Map<String, Object> validUpdatePayload(String email, String displayName, long version) {
        return Map.ofEntries(
                Map.entry("legalName", displayName + " Pvt Ltd"),
                Map.entry("displayName", displayName),
                Map.entry("businessType", "PRIVATE_LIMITED"),
                Map.entry("mcc", "5411"),
                Map.entry("email", email),
                Map.entry("phone", "+919876543210"),
                Map.entry("addressLine1", "42 MG Road"),
                Map.entry("city", "Bengaluru"),
                Map.entry("state", "Karnataka"),
                Map.entry("postalCode", "560038"),
                Map.entry("country", "IN"),
                Map.entry("version", version)
        );
    }

    private String createMerchantAndReturnId(String email, String displayName) {
        return given()
                .contentType(ContentType.JSON)
                .body(validCreatePayload(email, displayName))
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201)
                .extract()
                .path("id");
    }

    @Test
    void createMerchant_succeeds() {
        String id = given()
                .contentType(ContentType.JSON)
                .body(validCreatePayload("finance@sunrise.in", "Sunrise Grocers"))
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .header("Location", containsString(BASE_PATH + "/"))
                .body("id", notNullValue())
                .body("legalName", equalTo("Sunrise Grocers Private Limited"))
                .body("displayName", equalTo("Sunrise Grocers"))
                .body("businessType", equalTo("PRIVATE_LIMITED"))
                .body("mcc", equalTo("5411"))
                .body("email", equalTo("finance@sunrise.in"))
                .body("status", equalTo("PENDING"))
                .body("version", equalTo(0))
                .body("createdAt", notNullValue())
                .body("updatedAt", notNullValue())
                .extract()
                .path("id");

        UUID.fromString(id);
    }

    @Test
    void createMerchant_duplicateEmail_returns409() {
        createMerchantAndReturnId("dup@sunrise.in", "First Shop");

        given()
                .contentType(ContentType.JSON)
                .body(validCreatePayload("dup@sunrise.in", "Second Shop"))
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(409)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("CONFLICT"))
                .body("status", equalTo(409))
                .body("detail", containsString("dup@sunrise.in"))
                .body("instance", equalTo(BASE_PATH))
                .body("errors", empty());
    }

    @Test
    void createMerchant_invalidRequest_returns400WithAllFieldErrors() {
        Map<String, Object> invalidPayload = Map.ofEntries(
                Map.entry("legalName", ""),
                Map.entry("displayName", "Shop"),
                Map.entry("businessType", "PRIVATE_LIMITED"),
                Map.entry("mcc", "12"),
                Map.entry("email", "not-an-email"),
                Map.entry("phone", "+919876543210"),
                Map.entry("addressLine1", "42 MG Road"),
                Map.entry("city", "Bengaluru"),
                Map.entry("state", "Karnataka"),
                Map.entry("postalCode", "560038"),
                Map.entry("country", "india")
        );

        given()
                .contentType(ContentType.JSON)
                .body(invalidPayload)
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("Validation Failed"))
                .body("status", equalTo(400))
                .body("instance", equalTo(BASE_PATH))
                .body("errors.field", hasItem("legalName"))
                .body("errors.field", hasItem("mcc"))
                .body("errors.field", hasItem("email"))
                .body("errors.field", hasItem("country"));
    }

    @Test
    void createMerchant_malformedJson_returns400() {
        given()
                .contentType(ContentType.JSON)
                .body("{ invalid json")
                .when()
                .post(BASE_PATH)
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON)
                .body("title", equalToIgnoringCase("BAD REQUEST"))
                .body("status", equalTo(400));
    }

    @Test
    void getMerchantById_existingMerchant_returns200() {
        String id = createMerchantAndReturnId("get@sunrise.in", "Get Shop");

        given()
                .when()
                .get(BASE_PATH + "/" + id)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(id))
                .body("email", equalTo("get@sunrise.in"))
                .body("status", equalTo("PENDING"));
    }

    @Test
    void getMerchantById_unknownUuid_returns404() {
        String unknownId = UUID.randomUUID().toString();

        given()
                .when()
                .get(BASE_PATH + "/" + unknownId)
                .then()
                .statusCode(404)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("MERCHANT NOT FOUND"))
                .body("status", equalTo(404))
                .body("instance", equalTo(BASE_PATH + "/" + unknownId));
    }

    @Test
    void getMerchantById_invalidUuid_returns400() {
        given()
                .when()
                .get(BASE_PATH + "/abc")
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("BAD REQUEST"))
                .body("status", equalTo(400))
                .body("instance", equalTo(BASE_PATH + "/abc"));
    }

    @Test
    void listMerchants_paginationAndStatusFiltering() {
        String id1 = createMerchantAndReturnId("one@sunrise.in", "Shop One");
        createMerchantAndReturnId("two@sunrise.in", "Shop Two");
        createMerchantAndReturnId("three@sunrise.in", "Shop Three");

        given()
                .queryParam("page", 0)
                .queryParam("size", 2)
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(200)
                .body("items", hasSize(2))
                .body("page", equalTo(0))
                .body("size", equalTo(2))
                .body("totalElements", equalTo(3))
                .body("totalPages", equalTo(2));

        given()
                .queryParam("page", 1)
                .queryParam("size", 2)
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(200)
                .body("items", hasSize(1))
                .body("page", equalTo(1))
                .body("totalElements", equalTo(3))
                .body("totalPages", equalTo(2));

        // Soft delete one merchant and verify status filter
        given().when().delete(BASE_PATH + "/" + id1).then().statusCode(204);

        given()
                .queryParam("status", "PENDING")
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(200)
                .body("totalElements", equalTo(2))
                .body("items", hasSize(2));

        given()
                .queryParam("status", "CLOSED")
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(200)
                .body("totalElements", equalTo(1))
                .body("items[0].id", equalTo(id1));
    }

    @Test
    void listMerchants_invalidQueryParams_returns400() {
        given()
                .queryParam("status", "UNKNOWN_STATUS")
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON);

        given()
                .queryParam("page", -1)
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON);

        given()
                .queryParam("size", 0)
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON);

        given()
                .queryParam("size", 101)
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON);
    }

    @Test
    void listMerchants_usesDefaultPaginationAndCaseInsensitiveStatus() {
        createMerchantAndReturnId("default1@sunrise.in", "Default One");
        createMerchantAndReturnId("default2@sunrise.in", "Default Two");

        given()
                .queryParam("status", "pending")
                .when()
                .get(BASE_PATH)
                .then()
                .statusCode(200)
                .body("page", equalTo(0))
                .body("size", equalTo(20))
                .body("totalElements", equalTo(2))
                .body("totalPages", equalTo(1))
                .body("items", hasSize(2));
    }

    @Test
    void updateMerchant_succeedsAndHandlesStaleVersion() {
        String id = createMerchantAndReturnId("update@sunrise.in", "Original Name");

        // First update succeeds at version 0 -> bumps to version 1
        given()
                .contentType(ContentType.JSON)
                .body(validUpdatePayload("update@sunrise.in", "Updated Name", 0))
                .when()
                .put(BASE_PATH + "/" + id)
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", equalTo(id))
                .body("displayName", equalTo("Updated Name"))
                .body("version", equalTo(1));

        // Re-using stale version 0 fails with 409 Conflict
        given()
                .contentType(ContentType.JSON)
                .body(validUpdatePayload("update@sunrise.in", "Stale Name", 0))
                .when()
                .put(BASE_PATH + "/" + id)
                .then()
                .statusCode(409)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("CONFLICT"))
                .body("status", equalTo(409));
    }

    @Test
    void updateMerchant_invalidData_returns400() {
        String id = createMerchantAndReturnId("badupdate@sunrise.in", "Shop");

        Map<String, Object> missingVersionPayload = Map.ofEntries(
                Map.entry("legalName", ""),
                Map.entry("displayName", "Shop"),
                Map.entry("businessType", "PRIVATE_LIMITED"),
                Map.entry("mcc", "5411"),
                Map.entry("email", "badupdate@sunrise.in"),
                Map.entry("phone", "+919876543210"),
                Map.entry("addressLine1", "42 MG Road"),
                Map.entry("city", "Bengaluru"),
                Map.entry("state", "Karnataka"),
                Map.entry("postalCode", "560038"),
                Map.entry("country", "IN")
        );

        given()
                .contentType(ContentType.JSON)
                .body(missingVersionPayload)
                .when()
                .put(BASE_PATH + "/" + id)
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("Validation Failed"))
                .body("errors.field", hasItem("legalName"))
                .body("errors.field", hasItem("version"));
    }

    @Test
    void updateMerchant_duplicateEmailForOtherMerchant_returns409() {
        createMerchantAndReturnId("first@sunrise.in", "First");
        String secondId = createMerchantAndReturnId("second@sunrise.in", "Second");

        given()
                .contentType(ContentType.JSON)
                .body(validUpdatePayload("first@sunrise.in", "Second Updated", 0))
                .when()
                .put(BASE_PATH + "/" + secondId)
                .then()
                .statusCode(409)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("CONFLICT"));
    }

    @Test
    void deleteMerchant_softDeletesAndRejectsSecondDelete() {
        String id = createMerchantAndReturnId("delete@sunrise.in", "To Close");

        given()
                .when()
                .delete(BASE_PATH + "/" + id)
                .then()
                .statusCode(204);

        // Soft-deleted merchant remains readable with CLOSED status
        given()
                .when()
                .get(BASE_PATH + "/" + id)
                .then()
                .statusCode(200)
                .body("status", equalTo("CLOSED"));

        // Second delete on already CLOSED merchant returns 409 Conflict
        given()
                .when()
                .delete(BASE_PATH + "/" + id)
                .then()
                .statusCode(409)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("CONFLICT"));
    }

    @Test
    void updateMerchant_unknownUuid_returns404() {
        String unknownId = UUID.randomUUID().toString();

        given()
                .contentType(ContentType.JSON)
                .body(validUpdatePayload("missing@sunrise.in", "Missing Shop", 0))
                .when()
                .put(BASE_PATH + "/" + unknownId)
                .then()
                .statusCode(404)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("MERCHANT NOT FOUND"))
                .body("status", equalTo(404))
                .body("instance", equalTo(BASE_PATH + "/" + unknownId));
    }

    @Test
    void updateMerchant_invalidUuid_returns400() {
        given()
                .contentType(ContentType.JSON)
                .body(validUpdatePayload("badid@sunrise.in", "Bad Id Shop", 0))
                .when()
                .put(BASE_PATH + "/abc")
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("BAD REQUEST"))
                .body("status", equalTo(400))
                .body("instance", equalTo(BASE_PATH + "/abc"));
    }

    @Test
    void deleteMerchant_unknownUuid_returns404() {
        given()
                .when()
                .delete(BASE_PATH + "/" + UUID.randomUUID())
                .then()
                .statusCode(404)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("MERCHANT NOT FOUND"));
    }

    @Test
    void deleteMerchant_invalidUuid_returns400() {
        given()
                .when()
                .delete(BASE_PATH + "/abc")
                .then()
                .statusCode(400)
                .contentType(PROBLEM_JSON)
                .body("title", equalTo("BAD REQUEST"))
                .body("status", equalTo(400))
                .body("instance", equalTo(BASE_PATH + "/abc"));
    }
}
