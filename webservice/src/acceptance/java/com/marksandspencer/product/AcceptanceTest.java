//package com.marksandspencer.product;
//
//import com.marksandspencer.product.exception.ServerException;
//import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
//import com.marksandspencer.product.factory.ProductFactory;
//import com.marksandspencer.product.service.ProductService;
//import com.marksandspencer.product.service.SupplyChainService;
//import com.marksandspencer.test.utils.raml.RamlValidator;
//import com.mongodb.MongoException;
//import io.restassured.RestAssured;
//import io.restassured.config.RestAssuredConfig;
//import io.restassured.config.SSLConfig;
//import io.restassured.http.ContentType;
//import io.restassured.response.Response;
//import org.apache.commons.lang3.StringUtils;
//import org.apache.http.HttpStatus;
//import org.hamcrest.core.StringContains;
//import org.junit.jupiter.api.Assertions;
//import org.junit.jupiter.api.BeforeAll;
//import org.junit.jupiter.api.Disabled;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.junit.jupiter.api.extension.RegisterExtension;
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.boot.test.mock.mockito.MockBean;
//import org.springframework.boot.test.web.server.LocalServerPort;
//import org.springframework.data.domain.Pageable;
//import org.springframework.http.MediaType;
//import org.springframework.test.annotation.DirtiesContext;
//import org.springframework.test.context.TestPropertySource;
//import org.springframework.test.context.junit.jupiter.SpringExtension;
//import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
//
//import java.util.Arrays;
//import java.util.List;
//import java.util.UUID;
//
//import static io.restassured.RestAssured.given;
//import static org.hamcrest.CoreMatchers.containsString;
//import static org.hamcrest.CoreMatchers.not;
//import static org.hamcrest.core.IsEqual.equalTo;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import static org.mockito.ArgumentMatchers.any;
//import static org.mockito.ArgumentMatchers.anyList;
//import static org.mockito.ArgumentMatchers.anyString;
//import static org.mockito.Mockito.times;
//import static org.mockito.Mockito.verify;
//import static org.mockito.Mockito.when;
//import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
//
///**
// * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
// * REST calls. This wil be for checking the data itself is as expected.
// */
//@ExtendWith(SpringExtension.class)
//@SpringBootTest(webEnvironment = RANDOM_PORT)
//@DirtiesContext
//@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
//public class AcceptanceTest {
//
//	@LocalServerPort
//	private int port;
//
//	private final String baseUrl = "http://localhost:";
//
//	private final String productServiceUri = "/api/products/v1/";
//
//	@MockBean(name = "productService")
//	private ProductService mockProductService;
//
//	@MockBean(name = "supplyChainService")
//	private SupplyChainService mockSupplyChainService;
//
//	private final String productId = "1234";
//
//	private final String productId2 = "5678";
//
//	private final List<String> productIds =  Arrays.asList(productId, productId2);
//
//	private final String getProductPath = "id/";
//
//	private final String getProductBomPath = "bom/";
//
//	private final String getProductByProductId = "ids";
//
//	private final String message = "message";
//
//	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());
//
//	private static final String hiddenErrorMessage = "test error message that should not be output in response body";
//
//	private static final String BODY_POST_MALFORMED_PRODUCTID_JSON = "{\"productId\": }\"X\"}";
//
//	private static final String errorMessageForMalformedJson = "JSON parse error: Unexpected character ('}' (code 125))";
//
//	private static final String RAML_FOLDER_PATH = "contract/raml-deref/";
//
//	private static final String[] SCHEMA_EXTENSIONS = {"schema.json"};
//
//	private static final String PATH = "/api/products/";
//
//	private static final String PRODUCTS_LISTING_PATH = "v1/listing";
//
//	@Value("${product.uuid.key:x-transaction-id}")
//	private String appUuidKey;
//
//	@RegisterExtension
//	public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();
//
//	@BeforeAll
//	public static void setUpEnvVars() {
//		System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
//	}
//
//	@Test
//	public void shouldGetDeliveryData() {
//		final String path = baseUrl + port + productServiceUri + "context/supplychain/id/" + productId;
//		when(mockSupplyChainService.getDeliveryDataByProductId(productId)).thenReturn(ProductFactory.getProductWithDeliveryData());
//		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//				.get(path).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
//		verify(mockSupplyChainService, times(1)).getDeliveryDataByProductId(anyString());
//	}
//
//	@Test
//	public void shouldGetDeliveryDataList() {
//	    final String path = baseUrl + port + productServiceUri + "context/supplychain/ids";
//	    when(mockSupplyChainService.getDeliveryDataListByProductIds(productIds))
//                .thenReturn(ProductFactory.getProductWithDeliveryDataList().getDeliveryDataList());
//	    given().config(relaxedValidationConfig).contentType(ContentType.JSON).body("{\"productId\":[\""
//                + productId
//                + "\",\""
//                + productId2
//                + "\"]"
//                + "\n}")
//                .post(path).then().statusCode(HttpStatus.SC_OK)
//                .body("products.productId", equalTo(Arrays.asList(productId, productId2)));
//        verify(mockSupplyChainService, times(1)).getDeliveryDataListByProductIds(anyList());
//    }
//
//	@Test
//	public void shouldGetProduct() {
//		final String path = baseUrl + port + productServiceUri + getProductPath + productId;
//		when(mockProductService.getProductByProductId(productId)).thenReturn(ProductFactory.getProduct());
//
//		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//				.get(path).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
//		verify(mockProductService, times(1)).getProductByProductId(anyString());
//	}
//
//	@Test
//	public void shouldGetProductBom() {
//		final String path = baseUrl + port + productServiceUri + getProductBomPath + getProductPath + productId;
//		when(mockProductService.getBomByProductId(productId)).thenReturn(ProductFactory.getProductBom());
//		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//				.get(path).then().statusCode(HttpStatus.SC_OK).body("productId", equalTo(productId));
//		verify(mockProductService, times(1)).getBomByProductId(anyString());
//	}
//
//	@Test
//	public void shouldGetProductsByBomId() {
//		final String path = baseUrl + port + productServiceUri + "details/" + getProductBomPath + "000000000020001245";
//		when(mockProductService.getProductsByBomId(any(Pageable.class), any(String.class))).thenReturn(ProductFactory.getProductList());
//		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//				.get(path).then().statusCode(HttpStatus.SC_OK)
//				.body("products.listing.content.size()", equalTo(2));
//		verify(mockProductService, times(1)).getProductsByBomId(any(Pageable.class), anyString());
//	}
//
//	@Test
//	public void shouldGetProducts() {
//		final String path = baseUrl + port + productServiceUri + getProductByProductId;
//		when(mockProductService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, "", "", "")).thenReturn(ProductFactory.getProductsList());
//
//		given().config(relaxedValidationConfig).contentType(ContentType.JSON).body("{\"productId\":[\""
//				+ productId
//				+ "\",\""
//				+ productId2
//				+ "\"]"
//				+ "\n}")
//				.post(path).then().statusCode(HttpStatus.SC_OK).body("products.productId", equalTo(Arrays.asList(productId, productId2)));
//		verify(mockProductService, times(1)).getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(anyList(), anyString(), anyString(), anyString());
//	}
//
//	@Test
//	public void shouldThrowInternalServerErrorForDbDownException() {
//		final String path = baseUrl + port + productServiceUri + getProductPath + productId;
//		when(mockProductService.getProductByProductId(productId)).thenThrow(new MongoException(hiddenErrorMessage));
//
//		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//				.get(path).then().statusCode(org.apache.http.HttpStatus.SC_INTERNAL_SERVER_ERROR)
//				.body(message, not( containsString(hiddenErrorMessage)));
//		verify(mockProductService, times(1)).getProductByProductId(anyString());
//	}
//
//
//	@Test
//	public void shouldThrowInternalServerErrorForErrorHandledByResponseEntityExceptionHandler() {
//		final String path = baseUrl + port + productServiceUri + getProductPath + productId;
//		when(mockProductService.getProductByProductId(productId)).thenThrow(new AsyncRequestTimeoutException());
//
//		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//				.accept(MediaType.APPLICATION_JSON_VALUE)
//				.get(path).then().statusCode(HttpStatus.SC_SERVICE_UNAVAILABLE)
//				.body(message, not( containsString(hiddenErrorMessage)))
//				.and().body(message, containsString(org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE.getReasonPhrase()));
//		verify(mockProductService, times(1)).getProductByProductId(anyString());
//	}
//
//	/**
//	 * If you have made a change and rerun from this method you won't see the changes reflected.
//	 * Instead, run the cleanDerefFiles task and the derefSchema task before rerunning this test.
//	 */
//	@Disabled
//	@Test
//	public void shouldValidateRamlForApiConsole() {
//		final List<String> validationResults = RamlValidator.validateRamlForApiConsole(RAML_FOLDER_PATH, "api.raml", SCHEMA_EXTENSIONS);
//		validationResults.forEach(System.out::println);
//		assertTrue(validationResults.isEmpty());
//	}
//
//	@Test
//	public void shouldReturnTransactionIdAddedToHeaderInResponseHeader() {
//
//		String uuid = getRandomUuid();
//		Response actualListingResponse = given()
//				.header(appUuidKey, uuid)
//				.contentType(ContentType.JSON)
//				.when()
//				.get(getProductListingPath())
//				.then().extract().response();
//
//		Assertions.assertTrue(StringUtils.equals(actualListingResponse.getHeader(appUuidKey), uuid));
//	}
//
//	@Test
//	public void shouldReturnTransactionIdInResponseHeader() {
//
//		Response listingResponse = given()
//				.contentType(ContentType.JSON)
//				.when()
//				.get(getProductListingPath())
//				.then().extract().response();
//
//		Assertions.assertTrue(StringUtils.isNotBlank(listingResponse.getHeader(appUuidKey)));
//	}
//
//	private static String getRandomUuid() {
//		return UUID.randomUUID().toString().toUpperCase().replace("-", "");
//	}
//
//	private String getProductListingPath() {
//		return baseUrl + port + PATH + PRODUCTS_LISTING_PATH;
//	}
//
//	@Test
//	public void shouldThrowExceptionForMalformedJson() {
//		final String path = baseUrl + port + productServiceUri + getProductByProductId ;
//		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
//				.body(BODY_POST_MALFORMED_PRODUCTID_JSON)
//				.accept(MediaType.APPLICATION_JSON_VALUE)
//				.post(path).then().statusCode(HttpStatus.SC_BAD_REQUEST)
//				.body(message, StringContains.containsString(errorMessageForMalformedJson))
//				.and().body(message, StringContains.containsString("Error Reference:"));
//	}
//
//	@Test
//	public  void shouldCheckIfServerExceptionIsInJson() {
//		when(mockProductService.getProductsByProductIdsFilterStrokeColourCodeAndReplenishmentMethod(productIds, "", "", "")).thenThrow(ServerException.class);
//		final String path = baseUrl + port + productServiceUri + getProductByProductId;
//		given().config(relaxedValidationConfig).contentType(ContentType.JSON).body("{\"productId\":[\""
//				+ productId
//				+ "\",\""
//				+ productId2
//				+ "\"]"
//				+ "\n}")
//				.post(path).then().contentType(ContentType.JSON);
//	}
//
//}
