package com.marksandspencer.product.controller;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.SecurityConfig;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.matcher.RestAssuredMatchers.matchesXsdInClasspath;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("local")
public class ExceptionControllerTest {

    @Autowired
    private ProductConfig productConfig;

    @Autowired
    private SecurityConfig securityConfig;

    @LocalServerPort
    private int port;

    private String path;

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());


    /**
     * Pre-test method to prepare the database for the tests.
     */
    @Before
    public void setup() {
        path = productConfig.getEndpoint() + ":" + port + "/api";
        final SecurityConfig.User user = securityConfig.getUser();
        RestAssured.authentication = basic(user.getName(), user.getPassword());
    }

    @Test()
    public void throwsUnauthorisedJson() {
		RestAssured.authentication = basic("wrong", "wrong");
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + "/products/v1/listing")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test()
    public void throwsUnauthorisedXml() {
		RestAssured.authentication = basic("wrong", "wrong");
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).get(path + "/products/v1/listing")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value())
                .body(matchesXsdInClasspath("contract/raml/common/common-error-response.schema.xsd"));
    }

    @Test()
    public void testNoResourceFoundJson() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_JSON_VALUE).get(path + "/wrong")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesJsonSchemaInClasspath("contract/raml/common/common-error-response.schema.json"));
    }

    @Test()
    public void testNoResourceFoundXml() {
        given().config(relaxedValidationConfig).accept(MediaType.APPLICATION_XML_VALUE).get(path + "/wrong")
                .then()
                .statusCode(HttpStatus.NOT_FOUND.value())
                .body(matchesXsdInClasspath("contract/raml/common/common-error-response.schema.xsd"));
    }
}
