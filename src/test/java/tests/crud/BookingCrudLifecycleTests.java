package tests.crud;

import base.BaseApiTest;
import io.restassured.response.Response;
import models.Booking;
import models.BookingDates;
import models.BookingResponse;
import org.testng.Assert;
import org.testng.annotations.Test;
import java.util.Map;

public class BookingCrudLifecycleTests extends BaseApiTest {
    @Test(priority = 1, description = "Verify full Create -> Read -> Update -> Patch -> Delete booking lifecycle")
    public void verifyCompleteBookingCrudLifecycle() {
        String token = fetchFreshAuthToken();
        Booking initialBooking = buildUniqueBooking("Lifecycle");
        int bookingId = -1;
        try {
            Response createRes = bookingClient.createBooking(initialBooking);
            Assert.assertEquals(createRes.statusCode(), 200);
            BookingResponse created = createRes.as(BookingResponse.class);
            bookingId = created.bookingid();
            Assert.assertTrue(bookingId > 0);
            Assert.assertEquals(created.booking().firstname(), initialBooking.firstname());

            Response getRes = bookingClient.getBookingById(bookingId);
            Assert.assertEquals(getRes.statusCode(), 200);
            Assert.assertEquals(getRes.as(Booking.class).lastname(), initialBooking.lastname());

            Booking updatedPayload = new Booking(initialBooking.firstname(), "Kavanagh-Updated", 399, false,
                    new BookingDates("2026-07-01", "2026-07-08"), "Airport transfer");
            Response putRes = bookingClient.updateBooking(bookingId, updatedPayload, token);
            Assert.assertEquals(putRes.statusCode(), 200);
            Assert.assertEquals(putRes.as(Booking.class).totalprice(), Integer.valueOf(399));

            Response patchRes = bookingClient.partialUpdateBooking(bookingId, Map.of("additionalneeds", "Champagne on arrival"), token);
            Assert.assertEquals(patchRes.statusCode(), 200);
            Assert.assertEquals(patchRes.as(Booking.class).additionalneeds(), "Champagne on arrival");

            Response delRes = bookingClient.deleteBooking(bookingId, token);
            Assert.assertEquals(delRes.statusCode(), 201);
            Assert.assertEquals(bookingClient.getBookingById(bookingId).statusCode(), 404);
            bookingId = -1;
        } finally {
            safeCleanupBooking(bookingId, token);
        }
    }

    @Test(priority = 2, description = "Verify query parameter filtering by firstname and lastname")
    public void verifyBookingSearchFilterByName() {
        String token = fetchFreshAuthToken();
        Booking target = buildUniqueBooking("FilterProbe");
        int bookingId = -1;
        try {
            bookingId = bookingClient.createBooking(target).as(BookingResponse.class).bookingid();
            Response filterRes = bookingClient.getBookingIdsByFilter(Map.of("firstname", target.firstname(), "lastname", target.lastname()));
            Assert.assertEquals(filterRes.statusCode(), 200);
            Assert.assertTrue(filterRes.jsonPath().getList("bookingid").contains(bookingId));
        } finally {
            safeCleanupBooking(bookingId, token);
        }
    }
}