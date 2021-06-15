package com.marksandspencer.product;


import com.marksandspencer.product.configuration.UserConfig;
import com.marksandspencer.product.factory.ProductStatusEventFactory;
import com.marksandspencer.product.helper.Constant;
import com.marksandspencer.product.service.ProductStatusEventService;
import com.marksandspencer.test.utils.raml.RamlValidator;
import com.mongodb.MongoException;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.data.domain.Pageable;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;

import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;

import java.util.Arrays;
import java.util.List;

import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.CoreMatchers.not;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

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


	private String baseUrl = "http://localhost:";

	private String productFirstLiveServiceUri = "/api/products/v1/firstlive/";

	@MockBean(name = "productStatusEventService")
	private ProductStatusEventService mockProductStatusEventService;

	private final String productId = "1234";

	private final String productId2 = "5123";

	private final List<String> productIds =  Arrays.asList(productId, productId2);

	private final String getProductPath = "id/";

	private final String getProductByProductIds = "ids";

	private final String message = "message";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	private static final String hiddenErrorMessage = "test error message that should not be output in response body";

	private static final String RAML_FOLDER_PATH = "contract/raml-deref/";

	private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};

	private final String getProductListing  = "listing";

	@Autowired
	private UserConfig userConfig;

	/**
	 * Pre-test method to prepare the database for the tests.
	 */

	@BeforeAll
	public static void setUpEnvVars() throws Exception {
		System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
	}

	@BeforeEach
	public void setup() {
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	@Test
	public void shouldGetAllProducts() {
		final String path = baseUrl + port + productFirstLiveServiceUri + getProductListing;

		when(mockProductStatusEventService.getProductStatusEventListing(any(Pageable.class), anyString())).thenReturn(ProductStatusEventFactory.getProductStatusEventsListing());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK)
				.body("products.listing.content.size()", equalTo(1));
		verify(mockProductStatusEventService, times(1)).getProductStatusEventListing(any(Pageable.class), anyString());
	}

	@Test
	public void shouldGetProduct() {
		final String path = baseUrl + port + productFirstLiveServiceUri + getProductPath + productId;
		when(mockProductStatusEventService.getFirstProductStatusEventByProductIdAndStatus(productId, Constant.PRODUCT_LIVE_STATUS)).thenReturn(ProductStatusEventFactory.getProductStatusEvent());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
		verify(mockProductStatusEventService, times(1)).getFirstProductStatusEventByProductIdAndStatus(anyString(), anyString());
	}

	@Test
	public void shouldThrowInternalServerErrorForDbDownException() {
		final String path = baseUrl + port + productFirstLiveServiceUri + getProductPath + productId;
		when(mockProductStatusEventService.getFirstProductStatusEventByProductIdAndStatus(productId, Constant.PRODUCT_LIVE_STATUS)).thenThrow(new MongoException(hiddenErrorMessage));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR)
				.body(message, not( containsString(hiddenErrorMessage)));
		verify(mockProductStatusEventService, times(1)).getFirstProductStatusEventByProductIdAndStatus(anyString(), anyString());
	}


	@Test
	public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
		final String path = baseUrl + port + productFirstLiveServiceUri + getProductPath + productId;
		when(mockProductStatusEventService.getFirstProductStatusEventByProductIdAndStatus(productId, Constant.PRODUCT_LIVE_STATUS)).thenThrow(new AsyncRequestTimeoutException());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
				.body(message, not( containsString(hiddenErrorMessage)))
				.and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));
		verify(mockProductStatusEventService, times(1)).getFirstProductStatusEventByProductIdAndStatus(anyString(), anyString());
	}

	/**
	 * If you have made a change and rerun from this method you won't see the changes reflected.
	 * Instead, run the cleanDerefFiles task and the derefSchema task before rerunning this test.
	 */
	@Test
	public void shouldValidateRamlForApiConsole() {
		final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
		validationResults.forEach(validationResult -> System.out.println(validationResult));
		assertTrue(validationResults.isEmpty());
	}

	@Test
	public void shouldGetProducts() {
		final String path = baseUrl + port + productFirstLiveServiceUri + getProductByProductIds;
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
