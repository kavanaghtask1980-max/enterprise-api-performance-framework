package tests.security;

import base.BaseApiTest;
import models.Booking;
import models.BookingResponse;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.Map;

public class ApiSecurityBoundaryTests extends BaseApiTest {
    @Test(description = "Verify unauthenticated DELETE without session cookie returns HTTP 403 Forbidden")
    public void verifyUnauthenticatedDeleteIsRejected() {
        String token = fetchFreshAuthToken();
        int bookingId = -1;
        try {
            bookingId = bookingClient.createBooking(buildUniqueBooking("SecDel")).as(BookingResponse.class).bookingid();
            Assert.assertEquals(bookingClient.deleteBookingWithoutAuth(bookingId).statusCode(), 403);
        } finally {
            safeCleanupBooking(bookingId, token);
        }
    }

    @Test(description = "Verify forged/expired session token on PUT and PATCH returns HTTP 403 Forbidden")
    public void verifyForgedTokenMutationIsRejected() {
        String validToken = fetchFreshAuthToken();
        Booking original = buildUniqueBooking("SecToken");
        int bookingId = -1;
        try {
            bookingId = bookingClient.createBooking(original).as(BookingResponse.class).bookingid();
            Assert.assertEquals(bookingClient.updateBooking(bookingId, original, "forged_invalid_token_999").statusCode(), 403);
            Assert.assertEquals(bookingClient.partialUpdateBooking(bookingId, Map.of("firstname", "Hacked"), "forged_invalid_token_999").statusCode(), 403);
        } finally {
            safeCleanupBooking(bookingId, validToken);
        }
    }
}