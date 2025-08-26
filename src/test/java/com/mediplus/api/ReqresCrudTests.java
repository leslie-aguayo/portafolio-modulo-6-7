package com.mediplus.api;

import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ReqresCrudTests extends BaseApiTest {

    @Test
    void crearUsuario_201_y_devuelveId() {
        String body = "{ \"name\":\"Juan Perez\", \"job\":\"QA Engineer\" }";

        given().spec(reqres())
                .contentType("application/json")
                .body(body)
        .when()
                .post("/api/users")
        .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("createdAt", notNullValue());
    }

    @Test
    void actualizarUsuario_200_y_devuelveUpdatedAt() {
        String body = "{ \"name\":\"Juan P\", \"job\":\"QA Lead\" }";

        given().spec(reqres())
                .contentType("application/json")
                .body(body)
        .when()
                .put("/api/users/2")
        .then()
                .statusCode(200)
                .body("updatedAt", notNullValue());
    }

    @Test
    void eliminarUsuario_204() {
        given().spec(reqres())
        .when()
                .delete("/api/users/2")
        .then()
                .statusCode(204);
    }
}
