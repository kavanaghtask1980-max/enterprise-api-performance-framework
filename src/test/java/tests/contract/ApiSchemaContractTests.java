package tests.contract;

import base.BaseApiTest;
import config.ConfigManager;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import models.Booking;
import models.BookingResponse;
import org.testng.annotations.Test;

public class ApiSchemaContractTests extends BaseApiTest {
    @Test(description = "Enforce JSON Schema contract on POST /auth response")
    public void verifyAuthResponseMatchesJsonSchema() {
        authClient.createToken(ConfigManager.get("apiUser"), ConfigManager.get("apiPass"))
                .then().statusCode(200)
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/auth-token-schema.json"));
    }

    @Test(description = "Enforce JSON Schema contracts on POST /booking and GET /booking/{id}")
    public void verifyBookingEndpointsMatchJsonSchema() {
        String token = fetchFreshAuthToken();
        Booking payload = buildUniqueBooking("SchemaCheck");
        int bookingId = -1;
        try {
            Response createRes = bookingClient.createBooking(payload);
            createRes.then().statusCode(200)
                    .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/booking-created-schema.json"));
            bookingId = createRes.as(BookingResponse.class).bookingid();
            bookingClient.getBookingById(bookingId).then().statusCode(200)
                    .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/booking-schema.json"));
        } finally {
            safeCleanupBooking(bookingId, token);
        }
    }
}