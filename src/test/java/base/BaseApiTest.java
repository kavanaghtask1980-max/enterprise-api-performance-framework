package base;

import client.AuthClient;
import client.BookingClient;
import config.ConfigManager;
import io.restassured.response.Response;
import listener.ApiTestListener;
import models.AuthResponse;
import models.Booking;
import models.BookingDates;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import java.util.concurrent.ThreadLocalRandom;

@Listeners(ApiTestListener.class)
public abstract class BaseApiTest {
    protected AuthClient authClient;
    protected BookingClient bookingClient;

    @BeforeClass(alwaysRun = true)
    public void initClients() {
        authClient = new AuthClient();
        bookingClient = new BookingClient();
    }

    protected String fetchFreshAuthToken() {
        Response res = authClient.createToken(ConfigManager.get("apiUser"), ConfigManager.get("apiPass"));
        res.then().statusCode(200);
        String token = res.as(AuthResponse.class).token();
        if (token == null || token.isBlank()) {
            throw new IllegalStateException("Auth endpoint returned empty token");
        }
        return token;
    }

    protected Booking buildUniqueBooking(String prefix) {
        int suffix = ThreadLocalRandom.current().nextInt(10000, 99999);
        return new Booking(prefix + "_" + suffix, "Kavanagh", 245, true,
                new BookingDates("2026-06-10", "2026-06-15"), "Late checkout & high-speed Wi-Fi");
    }

    protected void safeCleanupBooking(int bookingId, String token) {
        if (bookingId > 0) {
            try { bookingClient.deleteBooking(bookingId, token); } catch (Exception ignored) {}
        }
    }
}