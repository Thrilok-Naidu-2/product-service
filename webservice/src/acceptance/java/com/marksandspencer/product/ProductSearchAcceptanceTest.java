package com.marksandspencer.product;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.SecurityConfig;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductDescription;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.embedded.LocalServerPort;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.withArgs;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.util.Arrays.stream;
import static org.assertj.core.util.Arrays.isNullOrEmpty;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.core.IsEqual.equalTo;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@ActiveProfiles("dev")
@DirtiesContext
public class ProductSearchAcceptanceTest {

	//The 'mfsTest' prefix is needed only to avoid data clash until acceptance tests are run against in memory database.
	//After that can be removed if some tests require life-like values. (It is not the case atm.)

	private static final String ID_1 = "mfsTest000000021200085001";

	private static final String TYPE_1 = "mfsTest Hard Goods 1";

	private static final String DESCRIPTION_1 = "mfsTestDescription1";

	private static final String BARCODE_1 = "06478636";

	private static final String STROKE_NUMBER_1 = "mfsTest1136";

	private static final String COLOUR_CODE_1 = "mfsTestY0";

	private static final String ID_2 = "mfsTest000000021200085002";

	private static final String TYPE_2 = "mfsTest Hard Goods 2";

	private static final String DESCRIPTION_2 = "mfsTestDescription2";

	private static final String BARCODE_2 = "06478637";

	private static final String STROKE_NUMBER_2 = "mfsTest1137";

	private static final String COLOUR_CODE_2 = "mfsTestY2";

	private static final String ID_3 = "mfsTest000000021200085003";

	private static final String TYPE_3 = "mfsTest Hard Goods 3";

	private static final String DESCRIPTION_3 = "mfsTestDescription3";

	private static final String BARCODE_3 = "06478638";

	private static final String STROKE_NUMBER_3 = "mfsTest1138";

	private static final String COLOUR_CODE_3 = "mfsTestB3";

	private static final String SEARCH_PATH = "/api/products/v1/search";

	private static final String PARAMETER_PAGE_NO = "page";

	private static final String PARAMETER_PAGE_SIZE = "size";

	private static final String PARAMETER_ID = "productId";

	private static final String PARAMETER_DESCRIPTION = "productDescription";

	private static final String PARAMETER_BARCODE = "barcode";

	private static final String PARAMETER_STROKE = "strokeNumber";

	private static final String PARAMETER_COLOUR_CODE = "colourCode";

	private static final String UNMATCHING_REGEX = "[x]{10000}";

	private static final String REGEX_ID_3 = "^mfsTest000000021200085003$";

	private static final String REGEX_DESCRIPTION_3 = "^.fsTes.*Des.*ion3";

	private static final String REGEX_BARCODE_3 = "[\\d]+8$";

	private static final String REGEX_STROKE_NUMBER_3 = "mfsTest[1][1][3][8]";

	private static final String REGEX_COLOUR_CODE_3 = "mfsTestB.";

	private static final String SUCCESS_RESPONSE_JSON_SCHEMA = "contract/raml/responses/get-products-listings-paging-200.schema.json";

	@Autowired
	private ProductRepository productRepository;

	@Autowired
	private ProductConfig productConfig;

	@Autowired
	private SecurityConfig securityConfig;

	@LocalServerPort
	private int port;

	private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

	/**
	 * This is needed only until we run the test agains isolated, in-memory mongo instance.
	 * TODO remove it once not needed.
	 */
	private int initialData;

	private Map<String, Product> newlyCreatedProducts = new HashMap<>();

	private Map<String, Object> parameters = new HashMap<>();

	private List<Product> expectedProducts;

	@Before
	public void setup() {
		final SecurityConfig.User user = securityConfig.getUser();
		RestAssured.authentication = basic(user.getName(), user.getPassword());

		buildTestFixure();
	}

	@After
	public void tearDown() {
		productRepository.delete(newlyCreatedProducts.values());
	}

	@AfterClass
	public static void tearDownAfterClass() {
		Hystrix.reset();
	}

	@Test
	public void shouldReturnAllProductsIfNoRegexParameterSet() {
		withNoParameter();

		searchAndAssertResponseHasAllProducts();
	}

	@Test
	public void shouldReturnAllProductsIfEmptyRegexParameterValuesSet() {
		withParameter(PARAMETER_ID, "");
		withParameter(PARAMETER_DESCRIPTION, "");
		withParameter(PARAMETER_BARCODE, "");
		withParameter(PARAMETER_STROKE, "");
		withParameter(PARAMETER_COLOUR_CODE, "");

		searchAndAssertResponseHasAllProducts();
	}

	@Test
	public void shouldReturnAllProductsThatHaveCommonMatchingValues() {
		withParameter(PARAMETER_ID, "mfsTest00000002120008500"); //Matching for ID_1, ID_2 & ID_3
		withParameter(PARAMETER_DESCRIPTION, "mfsTestDescription"); //Matching for ID_1, ID_2 & ID_3
		withParameter(PARAMETER_BARCODE, "0647863"); //Matching for ID_1, ID_2 & ID_3
		withParameter(PARAMETER_STROKE, "mfsTest113"); //Matching for ID_1, ID_2 & ID_3
		withParameter(PARAMETER_COLOUR_CODE, "mfsTestY"); //Matching for ID_1, ID_2 only

		expectProducts(ID_1, ID_2);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForExactUniqueId() {
		withParameter(PARAMETER_ID, ID_1);

		expectProducts(ID_1);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForExactUniqueDescription() {
		withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);

		expectProducts(ID_1);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForExactUniqueBarcode() {
		withParameter(PARAMETER_BARCODE, BARCODE_2);

		expectProducts(ID_2);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForExactUniqueStroke() {
		withParameter(PARAMETER_STROKE, STROKE_NUMBER_2);

		expectProducts(ID_2);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForExactUniqueColourCode() {
		withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_3);

		expectProducts(ID_3);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForExactUniqueAllParameters() {
		withParameter(PARAMETER_ID, ID_1);
		withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
		withParameter(PARAMETER_BARCODE, BARCODE_1);
		withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
		withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);

		expectProducts(ID_1);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldNotReturnAnyProductIfIdDoesNotMatch() {
		withParameter(PARAMETER_ID, UNMATCHING_REGEX);

		withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
		withParameter(PARAMETER_BARCODE, BARCODE_1);
		withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
		withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);

		expectNoProduct();

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldNotReturnAnyProductIfDescriptionDoesNotMatch() {
		withParameter(PARAMETER_DESCRIPTION, UNMATCHING_REGEX);

		withParameter(PARAMETER_ID, ID_1);
		withParameter(PARAMETER_BARCODE, BARCODE_1);
		withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
		withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);

		expectNoProduct();

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldNotReturnAnyProductIfBarcodeDoesNotMatch() {
		withParameter(PARAMETER_BARCODE, UNMATCHING_REGEX);

		withParameter(PARAMETER_ID, ID_1);
		withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
		withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
		withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);

		expectNoProduct();

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldNotReturnAnyProductIfStrokeDoesNotMatch() {
		withParameter(PARAMETER_STROKE, UNMATCHING_REGEX);

		withParameter(PARAMETER_ID, ID_1);
		withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
		withParameter(PARAMETER_BARCODE, BARCODE_1);
		withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);

		expectNoProduct();

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldNotReturnAnyProductIfColourCodeDoesNotMatch() {
		withParameter(PARAMETER_COLOUR_CODE, UNMATCHING_REGEX);

		withParameter(PARAMETER_ID, ID_1);
		withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
		withParameter(PARAMETER_BARCODE, BARCODE_1);
		withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);

		expectNoProduct();

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForUniqueIdRegex() {
		withParameter(PARAMETER_ID, REGEX_ID_3);

		expectProducts(ID_3);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForUniqueDescriptionRegex() {
		withParameter(PARAMETER_DESCRIPTION, REGEX_DESCRIPTION_3);

		expectProducts(ID_3);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForUniqueBarcodeRegex() {
		withParameter(PARAMETER_BARCODE, REGEX_BARCODE_3);

		expectProducts(ID_3);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForUniqueStrokeRegex() {
		withParameter(PARAMETER_STROKE, REGEX_STROKE_NUMBER_3);

		expectProducts(ID_3);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldReturnProductForUniqueColourCodeRegex() {
		withParameter(PARAMETER_COLOUR_CODE, REGEX_COLOUR_CODE_3);

		expectProducts(ID_3);

		searchAndAssertResponseContainsOnlyExpectedProducts();
	}

	@Test
	public void shouldBePagenated() {
		final int pageNo = 0;
		final int pageSize = 2;
		final int expectedTotalItems = 3;

		given()
				.queryParam(PARAMETER_PAGE_NO, pageNo)
				.queryParam(PARAMETER_PAGE_SIZE, pageSize)
				.queryParam(PARAMETER_DESCRIPTION, "^mfsTestDescription.$")
		.when()
				.get(getSearchPath())
		.then()
				.statusCode(200)
				.body(matchesJsonSchemaInClasspath(SUCCESS_RESPONSE_JSON_SCHEMA))
				.root("products.listing")
				.body("totalElements", is(expectedTotalItems))
				.body("number", is(pageNo))
				.body("size", is(pageSize))
				.body("totalPages", is(2))
				.body("numberOfElements", is(2))
				.body("first", is(true))
				.body("last", is(false));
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
		newlyCreatedProducts.put(productId, product);
		productRepository.save(product);
	}

	private Product createProduct(final String productId, final String productType, final String productDescription, final String barcode, final String strokeNumber, final String colourCode) {
		final Product product = ProductFactory.getProduct();

		product.setProductId(productId);
		product.setProductType(productType);
		final ProductDescription description = new ProductDescription();
		description.setTextDescType(ProductDescription.TextDescType.LONG);
		description.setTextDesc(productDescription);
		final List<ProductDescription> descriptionList = Arrays.asList(description);
		product.setProductDescriptions(descriptionList);
		final Product.Barcodes barcodes = new Product.Barcodes();
		barcodes.setUpc(barcode);
		product.setBarcodes(barcodes);
		product.setStrokeNumber(strokeNumber);
		product.setColourCode(colourCode);

		return product;
	}

	private String getSearchPath() {
		return productConfig.getEndpoint() + ":" + port + SEARCH_PATH;
	}

	private void withParameter(final String parameterName, final Object value) {
		parameters.put(parameterName, value);
	}

	private void withNoParameter() {
		parameters.clear();
	}

	private void expectNoProduct() {
		expectProducts();
	}

	private void expectProducts(final String... ids) {
		this.expectedProducts = getProducts(ids);
	}

	private void searchAndAssertResponseHasAllProducts() {
		final ValidatableResponse response = searchAndAssertSuccess(parameters);
		assertResponseHasAllProducts(response);
	}

	//TODO: Can be useful later when we will run tests against in memory database. If not needed even then, remove it.
	private void searchAndAssertResponseContainsExpectedProducts() {
		final ValidatableResponse response = searchAndAssertSuccess(parameters);
		assertResponseContains(response, expectedProducts);
	}

	private void searchAndAssertResponseContainsOnlyExpectedProducts() {
		final ValidatableResponse response = searchAndAssertSuccess(parameters);
		assertResponseIs(response, expectedProducts);
	}

	private ValidatableResponse searchAndAssertSuccess(final Map<String, ?> parametersMap) {
		return
				given().config(relaxedValidationConfig)
						.contentType(ContentType.JSON)
						.params(parametersMap)
				.when()
						.get(getSearchPath())
				.then()
						.statusCode(200)
						.body(matchesJsonSchemaInClasspath(SUCCESS_RESPONSE_JSON_SCHEMA));
	}

	private void assertResponseIs(final ValidatableResponse response, final List<Product> productList) {

		response.body("products.listing.totalElements", is(expectedProducts.size()));

		final ValidatableResponse contentRoot = response.root("products.listing.content");
		contentRoot.body("size()", equalTo(productList.size()));

		int i = 0;
		for (Product product : productList) {
			contentRoot.body("[%d].productId", withArgs(i), is(product.getProductId()));
			contentRoot.body("[%d].productDescriptions.textDesc", withArgs(i), is(product.getProductDescriptions().stream().map(ProductDescription::getTextDesc).collect(Collectors.toList())));
			contentRoot.body("[%d].productType", withArgs(i), is(product.getProductType()));
			contentRoot.body("[%d].barcodes.UPC", withArgs(i), is(product.getBarcodes().getUpc()));
			contentRoot.body("[%d].barcodes.EAN13", withArgs(i), is(product.getBarcodes().getEan13()));
			contentRoot.body("[%d].barcodes.EAN8", withArgs(i), is(product.getBarcodes().getEan8()));
			contentRoot.body("[%d].barcodes.SHORTCODE", withArgs(i), is(product.getBarcodes().getShortCode()));
			contentRoot.body("[%d].strokeNumber", withArgs(i), is(product.getStrokeNumber()));
			contentRoot.body("[%d].colourCode", withArgs(i), is(product.getColourCode()));
			i++;
		}
	}

	private void assertResponseHasAllProducts(final ValidatableResponse response) {

		final int expectedNumOfProducts = initialData + newlyCreatedProducts.size();

		response.body("products.listing.totalElements", equalTo(expectedNumOfProducts));

		final ValidatableResponse contentRoot = response.root("products.listing.content");
		contentRoot.body("size()", equalTo(expectedNumOfProducts));
	}

	private void assertResponseContains(final ValidatableResponse response, final List<Product> productList) {

		response.body("products.listing.totalElements", greaterThanOrEqualTo(expectedProducts.size()));

		final ValidatableResponse contentRoot = response.root("products.listing.content");
		contentRoot.body("size()", greaterThanOrEqualTo(productList.size()));

		for (Product product : productList) {
			contentRoot.body("productId", hasItem(product.getProductId()));
			contentRoot.body("productDescriptions.textDesc", hasItem(product.getProductDescriptions().stream().map(ProductDescription::getTextDesc).collect(Collectors.toList())));
			contentRoot.body("productType", hasItem(product.getProductType()));
			contentRoot.body("barcodes.UPC", hasItem(product.getBarcodes().getUpc()));
			contentRoot.body("barcodes.EAN13", hasItem(product.getBarcodes().getEan13()));
			contentRoot.body("barcodes.EAN8", hasItem(product.getBarcodes().getEan8()));
			contentRoot.body("barcodes.SHORTCODE", hasItem(product.getBarcodes().getShortCode()));
			contentRoot.body("strokeNumber", hasItem(product.getStrokeNumber()));
			contentRoot.body("colourCode", hasItem(product.getColourCode()));
		}
	}

	private List<Product> getProducts(final String... ids) {
		return isNullOrEmpty(ids) ? Collections.emptyList() : stream(ids).map(newlyCreatedProducts::get).collect(Collectors.toList());
	}


}