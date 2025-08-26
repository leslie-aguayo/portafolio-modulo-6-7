package com.mediplus.api;

import org.junit.jupiter.api.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

public class ReqresGetUsersTest extends BaseApiTest {

    @Test
    void listarUsuarios_pagina2_200_y_validaEstructura() {
        given().spec(reqres())
                .when().get("/api/users?page=2")
                .then()
                .statusCode(200)
                .body("page", equalTo(2))
                .body("data.size()", greaterThan(0))
                .body("data[0].id", notNullValue());
    }

    @Test
    void obtenerUsuario_existente_200() {
        given().spec(reqres())
                .when().get("/api/users/2")
                .then()
                .statusCode(200)
                .body("data.id", equalTo(2))
                .body("data.email", containsString("@"));
    }
}
