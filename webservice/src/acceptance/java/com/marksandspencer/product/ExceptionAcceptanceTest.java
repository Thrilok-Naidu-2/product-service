//package com.marksandspencer.product;
//
//import com.marksandspencer.product.service.ProductService;
//import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
//import io.restassured.RestAssured;
//import io.restassured.config.RestAssuredConfig;
//import io.restassured.config.SSLConfig;
//import io.restassured.http.ContentType;
//import org.apache.http.HttpStatus;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.junit.jupiter.api.extension.RegisterExtension;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import org.springframework.test.annotation.DirtiesContext;
//import org.springframework.test.context.TestPropertySource;
//import org.springframework.test.context.junit.jupiter.SpringExtension;
//
//import static io.restassured.RestAssured.given;
//import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
//
//@ExtendWith(SpringExtension.class)
//@SpringBootTest(webEnvironment = RANDOM_PORT)
//@DirtiesContext
//@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
//public class ExceptionAcceptanceTest {
//
//    @Autowired
//    private ProductService productService;
//
//    private final String baseUrl = "http://localhost:";
//
//    private final String productServiceUri = "/api/products/v1/";
//
//    @LocalServerPort
//    private int port;
//
//    @RegisterExtension
//    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();
//
//    @BeforeAll
//    public static void setUpEnvVars() {
//        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
//    }
//
//    private final String getProductPath = "id/";
//
//    private final String getProductsPath = "ids/";
//
//    private final String pathToTriggerNoBarcodeFoundException = "details?barcode=123";
//
//    private final String pathToTriggerValidationException = "grouping/strokes?grouping=strokeNum";
//
//    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());
//
//    @Test
//    public void shouldCheckIfNoProductFoundExceptionIsInJson() {
//        String productIdNotInDb = "001234";
//        final String path = baseUrl + port + productServiceUri + getProductPath + productIdNotInDb;
//
//        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//                .get(path).then().statusCode(HttpStatus.SC_NOT_FOUND).contentType(ContentType.JSON);
//    }
//
//    @Test
//    public void shouldCheckIfMethodNotSupportedExceptionIsInJson() {
//        final String path = baseUrl + port + productServiceUri + getProductsPath;
//
//        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//                .get(path).then().statusCode(HttpStatus.SC_BAD_REQUEST).contentType(ContentType.JSON);
//    }
//
//    @Test
//    public void shouldCheckIfNoBarcodeExceptionIsInJson() {
//        final String path = baseUrl + port + productServiceUri + pathToTriggerNoBarcodeFoundException;
//
//        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//                .get(path).then().statusCode(HttpStatus.SC_NOT_FOUND).contentType(ContentType.JSON);
//    }
//
//    @Test
//    public void shouldCheckIfValidationExceptionIsInJson() {
//        final String path = baseUrl + port + productServiceUri + pathToTriggerValidationException;
//
//        given().config(relaxedValidationConfig).contentType(ContentType.JSON).body("{\"strokeNumber\": [\"123\"]}")
//                .post(path).then().statusCode(HttpStatus.SC_BAD_REQUEST).contentType(ContentType.JSON);
//    }
//
//}