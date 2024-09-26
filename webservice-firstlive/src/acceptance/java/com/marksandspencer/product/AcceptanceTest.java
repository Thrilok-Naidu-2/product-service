package com.marksandspencer.product;


import com.marksandspencer.product.factory.ProductStatusEventFactory;
import com.marksandspencer.product.helper.Constant;
import com.marksandspencer.product.service.ProductStatusEventService;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.mongodb.MongoException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false", "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
@DirtiesContext
public class AcceptanceTest {

    @LocalServerPort
    private int port;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();


    private static final String BASE_URL = "http://localhost:";

    private static final String PRODUCT_FIRST_LIVE_SERVICE_URI = "/api/products/v1/firstlive/";

    @MockBean(name = "productStatusEventService")
    private ProductStatusEventService mockProductStatusEventService;

    private final String productId = "1234";

    private final String productId2 = "5123";

    private final List<String> productIds =  Arrays.asList(productId, productId2);

    private final String getProductPath = "id/";

    private final String message = "message";

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private static final String hiddenErrorMessage = "test error message that should not be output in response body";

    /**
     * Pre-test method to prepare the database for the tests.
     */

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @Test
    public void shouldGetAllProducts() {
        final String path = BASE_URL + port + PRODUCT_FIRST_LIVE_SERVICE_URI + "listing";

        when(mockProductStatusEventService.getProductStatusEventListing(any(Pageable.class), anyString())).thenReturn(ProductStatusEventFactory.getProductStatusEventsListing());

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path).then().statusCode(HttpStatus.SC_OK)
                .body("products.listing.content.size()", equalTo(1));
        verify(mockProductStatusEventService, times(1)).getProductStatusEventListing(any(Pageable.class), anyString());
    }

    @Test
    public void shouldGetProduct() {
        final String path = BASE_URL + port + PRODUCT_FIRST_LIVE_SERVICE_URI + getProductPath + productId;
        when(mockProductStatusEventService.getFirstProductStatusEventByProductIdAndStatus(productId, Constant.PRODUCT_LIVE_STATUS)).thenReturn(ProductStatusEventFactory.getProductStatusEvent());

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
        verify(mockProductStatusEventService, times(1)).getFirstProductStatusEventByProductIdAndStatus(anyString(), anyString());
    }

    @Test
    public void shouldThrowInternalServerErrorForDbDownException() {
        final String path = BASE_URL + port + PRODUCT_FIRST_LIVE_SERVICE_URI + getProductPath + productId;
        when(mockProductStatusEventService.getFirstProductStatusEventByProductIdAndStatus(productId, Constant.PRODUCT_LIVE_STATUS)).thenThrow(new MongoException(hiddenErrorMessage));

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .get(path).then().statusCode(org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR)
                .body(message, not(containsString(hiddenErrorMessage)));
        verify(mockProductStatusEventService, times(1)).getFirstProductStatusEventByProductIdAndStatus(anyString(), anyString());
    }


    @Test
    public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
        final String path = BASE_URL + port + PRODUCT_FIRST_LIVE_SERVICE_URI + getProductPath + productId;
        when(mockProductStatusEventService.getFirstProductStatusEventByProductIdAndStatus(productId, Constant.PRODUCT_LIVE_STATUS)).thenThrow(new AsyncRequestTimeoutException());

        given().config(relaxedValidationConfig).contentType(ContentType.JSON)
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .get(path).then().statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
                .body(message, not(containsString(hiddenErrorMessage)))
                .and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));
        verify(mockProductStatusEventService, times(1)).getFirstProductStatusEventByProductIdAndStatus(anyString(), anyString());
    }

    @Test
    public void shouldGetProducts() {
        final String path = BASE_URL + port + PRODUCT_FIRST_LIVE_SERVICE_URI + "ids";
        when(mockProductStatusEventService.getProductStatusEventsByProductIds(productIds, Constant.PRODUCT_LIVE_STATUS)).thenReturn(ProductStatusEventFactory.getProductStatusEventsList());

        given().config(relaxedValidationConfig).contentType(ContentType.JSON).body("{\"productId\":[\""
                + productId
                + "\",\""
                + productId2
                + "\"]"
                + "\n}")
                .post(path).then().statusCode(HttpStatus.SC_OK).body("products.productId", equalTo(Arrays.asList(productId, productId2)));
        verify(mockProductStatusEventService, times(1)).getProductStatusEventsByProductIds(anyList(), anyString());
    }

}
