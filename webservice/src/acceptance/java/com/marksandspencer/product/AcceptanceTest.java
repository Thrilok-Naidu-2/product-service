package com.marksandspencer.product;

import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.service.ProductService;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import org.apache.http.HttpStatus;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.mockito.Matchers.any;
import static org.mockito.Matchers.anyList;
import static org.mockito.Matchers.anyString;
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
public class AcceptanceTest {

	@LocalServerPort
	private int port;

	private String baseUrl = "http://localhost:";

	private String productServiceUri = "/api/products/v1/";

	@MockBean(name = "productService")
	private ProductService mockProductService;

	private final String articleNo = "1234";

	private final String articleNo2 = "5678";

	private final List<String> articleNos =  Arrays.asList(articleNo, articleNo2);

	private final String getProductByProductId = "details";

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	@Test
	public void shouldGetProduct() {
		final String path = baseUrl + port + productServiceUri + articleNo;
		when(mockProductService.getProductByArticleNo(articleNo)).thenReturn(ProductFactory.getProduct());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON)
				.get(path).then().statusCode(HttpStatus.SC_OK).body("articleNo", equalTo(articleNo));
		verify(mockProductService, times(1)).getProductByArticleNo(anyString());
	}

	@Test
	public void shouldGetProducts() {
		final String path = baseUrl + port + productServiceUri + getProductByProductId;
		when(mockProductService.getProductByArticleNo(articleNos)).thenReturn(ProductFactory.getProductsList());

		given().config(relaxedValidationConfig).contentType(ContentType.JSON).body("{\"productId\":[\""+articleNo+"\",\""+articleNo2+"\"]" + "\n}")
				.post(path).then().statusCode(HttpStatus.SC_OK).body("products.listing.articleNo", equalTo(Arrays.asList(articleNo, articleNo2)));
		verify(mockProductService, times(1)).getProductByArticleNo(anyList());
	}
}
