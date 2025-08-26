package com.mediplus.api;

import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ReqresNegativeTests extends BaseApiTest {

    @Test
    void obtenerUsuario_inexistente_404() {
        given().spec(reqres())
        .when()
            .get("/api/users/23")
        .then()
            .statusCode(404);
    }

    @Test
    void registro_sinPassword_400() {
        // Reqres /register requiere email y password. Sin password => 400
        String body = "{ \"email\": \"sydney@fife\" }";

        given().spec(reqres())
                .contentType("application/json")
                .body(body)
        .when()
                .post("/api/register")
        .then()
                .statusCode(400)
                .body("error", containsString("Missing"));
    }
}
