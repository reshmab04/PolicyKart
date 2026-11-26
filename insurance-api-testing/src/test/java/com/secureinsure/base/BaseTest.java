package com.secureinsure.base;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

import static io.restassured.RestAssured.given;

public class BaseTest {

    protected static Properties config;
    protected static String adminToken;

    @BeforeSuite
    public void loadConfig() throws IOException {
        config = new Properties();
        config.load(new FileInputStream("src/test/resources/config.properties"));

        RestAssured.baseURI = config.getProperty("base.url");
        RestAssured.basePath = config.getProperty("api.prefix");
    }

    @BeforeClass
    public void authenticate() {
        if (adminToken == null) {
            adminToken = getAuthToken(
                config.getProperty("admin.email"),
                config.getProperty("admin.password")
            );
        }
    }

    protected String getAuthToken(String email, String password) {
        Response response = given()
            .contentType(ContentType.JSON)
            .body("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}")
        .when()
            .post("/auth/login")
        .then()
            .statusCode(200)
            .extract().response();

        return response.jsonPath().getString("data.token");
    }

    protected RequestSpecification authRequest() {
        return given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + adminToken);
    }

    protected RequestSpecification authRequest(String token) {
        return given()
            .contentType(ContentType.JSON)
            .header("Authorization", "Bearer " + token);
    }

    protected RequestSpecification unauthRequest() {
        return given()
            .contentType(ContentType.JSON);
    }
}
