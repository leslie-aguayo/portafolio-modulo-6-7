package com.mediplus.api;

import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class AuthBearerTests extends BaseApiTest {

    @Test
    void bearerToken_valido_200_authenticatedTrue() {
        given().spec(httpbin())
                .header("Authorization", "Bearer " + TOKEN)
        .when()
                .get("/bearer")
        .then()
                .statusCode(200)
                .body("authenticated", equalTo(true));
    }

    @Test
    void bearerToken_ausente_401() {
        given().spec(httpbin())
        .when()
                .get("/bearer")
        .then()
                .statusCode(401);
    }
}
