package tests.smoke;

import base.BaseApiTest;
import io.restassured.response.Response;
import models.AuthResponse;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ApiHealthSmokeTests extends BaseApiTest {
    @Test(priority = 1, description = "Verify microservice /ping healthcheck returns HTTP 201 Created")
    public void verifyServicePingHealthCheck() {
        Response res = authClient.ping();
        Assert.assertEquals(res.statusCode(), 201, "Expected /ping healthcheck to return 201");
    }

    @Test(priority = 2, description = "Verify valid admin credentials issue an active session token")
    public void verifyValidAuthTokenGeneration() {
        String token = fetchFreshAuthToken();
        Assert.assertTrue(token.length() >= 8, "Expected valid non-empty auth token");
    }

    @Test(priority = 3, description = "Verify invalid credentials are rejected without issuing a token")
    public void verifyInvalidCredentialsRejected() {
        Response res = authClient.createToken("invalid_user", "wrong_pass");
        res.then().statusCode(200);
        AuthResponse body = res.as(AuthResponse.class);
        Assert.assertNull(body.token(), "Token must not be issued for bad credentials");
        Assert.assertEquals(body.reason(), "Bad credentials");
    }
}