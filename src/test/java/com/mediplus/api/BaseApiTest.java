package com.mediplus.api;

import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

import static io.restassured.RestAssured.given;

public class BaseApiTest {

    // Funcionales: ReqRes + HttpBin (puedes sobreescribir por -D o variables de entorno)
    protected static final String REQRES = System.getProperty("BASE_URL_REQRES", "https://reqres.in");
    protected static final String HTTPBIN = System.getProperty("BASE_URL_HTTPBIN", "https://httpbin.org");

    // API key de ReqRes (desde prop o env). Valor por defecto: free key pública.
    protected static final String REQRES_API_KEY =
            System.getProperty("REQRES_API_KEY",
                    System.getenv().getOrDefault("REQRES_API_KEY", "reqres-free-v1"));

    // Para httpbin /bearer
    protected static final String TOKEN  =
            System.getProperty("TOKEN", "demo-token");

    @BeforeAll
    static void setupAll() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    /** Spec para ReqRes: añade el header x-api-key a todas las requests */
    protected RequestSpecification reqres() {
        return given()
                .baseUri(REQRES)
                .header("Accept", "application/json")
                .header("x-api-key", REQRES_API_KEY)
                .relaxedHTTPSValidation();
    }

    /** Spec para httpbin */
    protected RequestSpecification httpbin() {
        return given()
                .baseUri(HTTPBIN)
                .header("Accept", "application/json")
                .relaxedHTTPSValidation();
    }
}

