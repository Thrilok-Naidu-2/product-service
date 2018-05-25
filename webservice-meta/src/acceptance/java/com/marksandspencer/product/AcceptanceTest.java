package com.marksandspencer.product;

import com.marksandspencer.product.configuration.UserConfig;
import com.marksandspencer.product.domain.response.ProductCountResponse;
import com.marksandspencer.product.service.ProductMetaService;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * Acceptance test spins up an application server, with mocked out downstream calls, and tests via
 * REST calls. This wil be for checking the data itself is as expected.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@TestPropertySource(properties = {"security.basic.enabled = false"})
@ActiveProfiles("test")
@DirtiesContext
public class AcceptanceTest {

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String productMetaServiceUri = "/api/meta/";

	@MockBean(name = "productMetaService")
	private ProductMetaService productMetaService;

	private final String productId = "1234";

	private final String productId2 = "5678";

	private final List<String> productIds =  Arrays.asList(productId, productId2);

	private final String getProductCountsPath = "count/";

	private final String getProductBomPath = "bom/";

	private final String getProductByProductId = "details";

	private final String message = "message";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	private static final String errorMessage = "test error message that should be output in response body";

	private static final String hiddenErrorMessage = "test error message that should not be output in response body";

	@Autowired
	private UserConfig userConfig;

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		final UserConfig.User user = userConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());
	}

	@Test
	public void shouldGetProduct() {
		final String path = baseUrl + port + productMetaServiceUri + getProductCountsPath ;
		when(productMetaService.getProductsCount()).thenReturn(new ProductCountResponse(100L));

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("count", equalTo(100L));
		verify(productMetaService, times(1)).getProductsCount();
	}

}
