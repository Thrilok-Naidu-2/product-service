package com.marksandspencer.product;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.SecurityConfig;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import io.restassured.RestAssured;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.ArrayList;
import java.util.List;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

/**
 * These tests are to check the whole pipeline, from populating the database to what the API returns.
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ProductSearchAcceptanceTest {

	private static final String ID_1 = "000000021200085001";

	private static final String TYPE_1 = "Hard Goods 1";

	private static final String DESCRIPTION_1 = "description1";

	private static final String BARCODE_1 = "06478636";

	private static final String STROKE_NUMBER_1 = "1136";

	private static final String COLOUR_CODE_1 = "Y0";

	private static final String ID_2 = "000000021200085002";

	private static final String TYPE_2 = "Hard Goods 2";

	private static final String DESCRIPTION_2 = "description2";

	private static final String BARCODE_2 = "06478637";

	private static final String STROKE_NUMBER_2 = "1137";

	private static final String COLOUR_CODE_2 = "Y2";

	private static final String ID_3 = "000000021200085003";

	private static final String TYPE_3 = "Hard Goods 3";

	private static final String DESCRIPTION_3 = "description3";

	private static final String BARCODE_3 = "06478638";

	private static final String STROKE_NUMBER_3 = "1138";

	private static final String COLOUR_CODE_3 = "Y3";

	private static final String SEARCH_PATH = "/api/products/v1/search";

	private static final String PARAMETER_PAGE_NO = "page";

	private static final String PARAMETER_PAGE_SIZE = "size";

	private static final String PARAMETER_PRODUCT_ID = "productId";

	private static final String PARAMETER_PRODUCT_DESCRIPTION = "productDescription";

	private static final String PARAMETER_BARCODE = "barcode";

	private static final String PARAMETER_STROKE = "strokeNumber";

	private static final String PARAMETER_COLOUR_CODE = "colourCode";


	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductConfig productConfig;

	@Autowired
	private SecurityConfig securityConfig;

	@LocalServerPort
	private int port;

	private int initialData;

	private List<Product> newlyCreatedProducts = new ArrayList<>();

	/**
	 * Pre-test method to prepare the database for the tests.
	 */
	@Before
	public void setup() {
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());

		buildTestFixure();
	}

	@After
	public void tearDown() {
		productRepository.delete(newlyCreatedProducts);
	}

	@Test
	public void getsProducts() {
		final String response =
				when()
						.get(productConfig.getEndpoint() + ":" + port + "/api/products/v1/listing")
				.then()
						.statusCode(200)
						.body("products.listing.content.size()", equalTo(initialData + newlyCreatedProducts.size()))
				.extract().response().asString();

		System.out.println("\nresponse" + response);
	}

	@Test
	public void returnsAllProductsIfNoRegexParamterSet() {

		final int expectedNumberOfReturnedProducts = initialData + newlyCreatedProducts.size();

		when()
				.get(getSearchPath())
		.then()
				.statusCode(200)
				.body("products.listing.content.size()", equalTo(expectedNumberOfReturnedProducts))
				.body("products.listing.totalElements", equalTo(expectedNumberOfReturnedProducts));
	}

	@Test
	public void returnsAllProductsIfEmptyRegexParamterValuesSet() {

		final int expectedNumberOfReturnedProducts = initialData + newlyCreatedProducts.size();

		given()
				.queryParam()
				.when()
				.get(getSearchPath())
				.then()
				.statusCode(200)
				.body("products.listing.content.size()", equalTo(expectedNumberOfReturnedProducts))
				.body("products.listing.totalElements", equalTo(expectedNumberOfReturnedProducts));
	}


	private void buildTestFixure() {
		initialData = (int) productRepository.count();

		createAndAddProduct(ID_1, TYPE_1, DESCRIPTION_1, BARCODE_1, STROKE_NUMBER_1, COLOUR_CODE_1);
		createAndAddProduct(ID_2, TYPE_2, DESCRIPTION_2, BARCODE_2, STROKE_NUMBER_2, COLOUR_CODE_2);
		createAndAddProduct(ID_3, TYPE_3, DESCRIPTION_3, BARCODE_3, STROKE_NUMBER_3, COLOUR_CODE_3);

		final int newCount = (int) productRepository.count();
		Assert.assertThat(newCount, is(initialData + 3));
	}

	private void createAndAddProduct(final String productId, final String productType, final String productDescription, final String barcode, final String strokeNumber, final String colourCode) {
		final Product product = createProduct(productId, productType, productDescription, barcode, strokeNumber, colourCode);
		newlyCreatedProducts.add(product);
		productRepository.save(product);
	}

	private Product createProduct(final String productId, final String productType, final String productDescription, final String barcode, final String strokeNumber, final String colourCode) {
		final Product product = ProductFactory.getProduct();

		product.setProductId(productId);
		product.setProductType(productType);
		product.setProductDescription(productDescription);
		product.setBarcode(barcode);
		product.setStrokeNumber(strokeNumber);
		product.setColourCode(colourCode);

		return product;
	}

	private String getSearchPath() {
		return productConfig.getEndpoint() + ":" + port + SEARCH_PATH;
	}

}