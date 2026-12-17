package client;

import io.restassured.response.Response;
import models.AuthRequest;

import static io.restassured.RestAssured.given;

public class AuthClient extends BaseApiClient {

    private static final String AUTH_ENDPOINT = "/auth";
    private static final String PING_ENDPOINT = "/ping";

    public Response ping() {
        return given()
                .spec(baseSpec())
                .when()
                .get(PING_ENDPOINT);
    }

    public Response createToken(String username, String password) {
        return given()
                .spec(baseSpec())
                .body(new AuthRequest(username, password))
                .when()
                .post(AUTH_ENDPOINT);
    }
}
