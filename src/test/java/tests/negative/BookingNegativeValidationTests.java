package tests.negative;

import base.BaseApiTest;
import io.restassured.response.Response;
import models.Booking;
import models.BookingDates;
import models.BookingResponse;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookingNegativeValidationTests extends BaseApiTest {
    @Test(description = "Verify requesting a non-existent booking ID returns HTTP 404 Not Found")
    public void verifyNonExistentBookingReturns404() {
        Assert.assertEquals(bookingClient.getBookingById(99999999).statusCode(), 404);
    }

    @Test(description = "Verify malformed JSON payload on POST /booking returns HTTP 400 Bad Request")
    public void verifyMalformedJsonPayloadReturns400() {
        Assert.assertEquals(bookingClient.createRawBooking("{ \"firstname\": \"BrokenJson\", ").statusCode(), 400);
    }

    @Test(description = "Verify multi-byte UTF-8 and emoji characters survive JSON serialization round-trip")
    public void verifyUnicodeAndEmojiRoundTrip() {
        String token = fetchFreshAuthToken();
        Booking unicodeBooking = new Booking("José-François 🚀", "Müller-東京", 180, true,
                new BookingDates("2026-08-01", "2026-08-05"), "Crème brûlée & 🥐");
        int bookingId = -1;
        try {
            Response createRes = bookingClient.createBooking(unicodeBooking);
            Assert.assertEquals(createRes.statusCode(), 200);
            bookingId = createRes.as(BookingResponse.class).bookingid();
            Booking fetched = bookingClient.getBookingById(bookingId).as(Booking.class);
            Assert.assertEquals(fetched.firstname(), unicodeBooking.firstname());
            Assert.assertEquals(fetched.lastname(), unicodeBooking.lastname());
            Assert.assertEquals(fetched.additionalneeds(), unicodeBooking.additionalneeds());
        } finally {
            safeCleanupBooking(bookingId, token);
        }
    }
}