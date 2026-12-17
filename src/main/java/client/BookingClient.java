package client;

import io.restassured.response.Response;
import models.Booking;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class BookingClient extends BaseApiClient {

    private static final String BOOKINGS_ENDPOINT = "/booking";
    private static final String BOOKING_BY_ID_ENDPOINT = "/booking/{id}";

    public Response getAllBookingIds() {
        return given()
                .spec(baseSpec())
                .when()
                .get(BOOKINGS_ENDPOINT);
    }

    public Response getBookingIdsByFilter(Map<String, ?> queryParams) {
        return given()
                .spec(baseSpec())
                .queryParams(queryParams)
                .when()
                .get(BOOKINGS_ENDPOINT);
    }

    public Response getBookingById(int id) {
        return given()
                .spec(baseSpec())
                .pathParam("id", id)
                .when()
                .get(BOOKING_BY_ID_ENDPOINT);
    }

    public Response createBooking(Booking payload) {
        return given()
                .spec(baseSpec())
                .body(payload)
                .when()
                .post(BOOKINGS_ENDPOINT);
    }

    public Response createRawBooking(String rawJsonPayload) {
        return given()
                .spec(baseSpec())
                .body(rawJsonPayload)
                .when()
                .post(BOOKINGS_ENDPOINT);
    }

    public Response updateBooking(int id, Booking payload, String token) {
        return given()
                .spec(authenticatedSpec(token))
                .pathParam("id", id)
                .body(payload)
                .when()
                .put(BOOKING_BY_ID_ENDPOINT);
    }

    public Response partialUpdateBooking(int id, Map<String, Object> partialFields, String token) {
        return given()
                .spec(authenticatedSpec(token))
                .pathParam("id", id)
                .body(partialFields)
                .when()
                .patch(BOOKING_BY_ID_ENDPOINT);
    }

    public Response deleteBooking(int id, String token) {
        return given()
                .spec(authenticatedSpec(token))
                .pathParam("id", id)
                .when()
                .delete(BOOKING_BY_ID_ENDPOINT);
    }

    public Response deleteBookingWithoutAuth(int id) {
        return given()
                .spec(baseSpec())
                .pathParam("id", id)
                .when()
                .delete(BOOKING_BY_ID_ENDPOINT);
    }
}
