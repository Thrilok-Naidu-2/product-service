package com.marksandspencer.product.controller;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.UserConfig;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ExceptionControllerTest {

    @Autowired
    private ProductConfig productConfig;

    @Autowired
    private UserConfig userConfig;

    @LocalServerPort
    private int port;

    private String path;

    private static final String META_SERVICE_PATH = "/api/meta/gettabdata";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


    /**
     * Pre-test method to prepare the database for the tests.
     */
    @BeforeEach
    public void setup() {
        path = productConfig.getEndpoint() + ":" + port + "/api/meta/v1";
        final UserConfig.User user = userConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    @Test()
    public void throwsUnauthorisedJson() {
		RestAssured.authentication = basic("wrong", "wrong");
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + "/data/integrity")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test()
    public void testNoResourceFoundJson() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + "/wrong")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test()
    public void throwsUnauthorisedUIJson() {
        RestAssured.authentication = basic("wrong", "wrong");
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + META_SERVICE_PATH)
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }



}
