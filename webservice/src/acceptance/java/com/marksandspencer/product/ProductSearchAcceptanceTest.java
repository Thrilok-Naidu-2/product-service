package com.marksandspencer.product;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductDescription;
import com.marksandspencer.product.domain.ProductEnums;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.helper.DateTimeExtractUtils;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import io.restassured.RestAssured;
import io.restassured.config.RestAssuredConfig;
import io.restassured.config.SSLConfig;
import io.restassured.http.ContentType;
import io.restassured.response.ValidatableResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.withArgs;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.util.Arrays.stream;
import static java.util.Collections.singletonList;
import static org.assertj.core.util.Arrays.isNullOrEmpty;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class ProductSearchAcceptanceTest {

    private static final String ID_1 = "000000021200085001";

    private static final ProductEnums.ProductType TYPE_1 = ProductEnums.ProductType.FASHION;

    private static final String DESCRIPTION_1 = "Description1";

    private static final String BARCODE_1 = "06478636";

    private static final String STROKE_NUMBER_1 = "1136";

    private static final String COLOUR_CODE_1 = "Y0";

    private static final ProductEnums.AssortmentListType ASSORTMENT_LIST_TYPE_1 = ProductEnums.AssortmentListType.FOODS;

    private static final String STATUS_1 = "05";

    private static final String LAST_UPDATED_SOURCE_1 = "2018-05-02";

    private static final String ID_2 = "000000021200085002";

    private static final ProductEnums.ProductType TYPE_2 = ProductEnums.ProductType.FASHION;

    private static final String DESCRIPTION_2 = "Description2";

    private static final String BARCODE_2 = "06478637";

    private static final String STROKE_NUMBER_2 = "1137";

    private static final String COLOUR_CODE_2 = "Y2";

    private static final ProductEnums.AssortmentListType ASSORTMENT_LIST_TYPE_2 = ProductEnums.AssortmentListType.FOODS;

    private static final String STATUS_2 = "05";

    private static final String LAST_UPDATED_SOURCE_2 = "2018-05-03";

    private static final String ID_3 = "000000021200085003";

    private static final ProductEnums.ProductType TYPE_3 = ProductEnums.ProductType.FASHION;

    private static final String DESCRIPTION_3 = "Description3";

    private static final String BARCODE_3 = "06478638";

    private static final String STROKE_NUMBER_3 = "1138";

    private static final String COLOUR_CODE_3 = "B3";

    private static final ProductEnums.AssortmentListType ASSORTMENT_LIST_TYPE_3 = ProductEnums.AssortmentListType.C_AND_H;

    private static final String STATUS_3 = "06";

    private static final String LAST_UPDATED_SOURCE_3 = "2018-05-04";

    private static final String ID_4 = "000000021200085004";

    private static final String SEARCH_PATH = "/api/products/v1/search";

    private static final String PARAMETER_PAGE_NO = "page";

    private static final String PARAMETER_PAGE_SIZE = "size";

    private static final String PARAMETER_ID = "productId";

    private static final String PARAMETER_DESCRIPTION = "productDescription";

    private static final String PARAMETER_BARCODE = "barcode";

    private static final String PARAMETER_BARCODETYPE = "barcodeType";

    private static final String PARAMETER_STROKE = "strokeNumber";

    private static final String PARAMETER_COLOUR_CODE = "colourCode";

    private static final String PARAMETER_ASSORTMENT_LIST_TYPE = "assortmentListType";

    private static final String PARAMETER_STATUS = "status";

    private static final String PARAMETER_UPDATED_FROM_DATE = "updatedFromDate";

    private static final String PARAMETER_UPDATED_TO_DATE = "updatedToDate";

    private static final String UNMATCHING_REGEX = "[x]{10000}";

    private static final String REGEX_ID_3 = "^000000021200085003$";

    private static final String REGEX_DESCRIPTION_3 = "^Des.*ion3";

    private static final String REGEX_BARCODETYPE = "shortCode";

    private static final String REGEX_BARCODE_3 = "[\\d]+8$";

    private static final String REGEX_STROKE_NUMBER_3 = "[1][1][3][8]";

    private static final String REGEX_COLOUR_CODE_3 = "B.";

    private static final String REGEX_ASSORTMENT_LIST_TYPE_3 = "^C";

    private static final String REGEX_STATUS_3 = "6";

    private static final String UPDATED_FROM_DATE = "2018-05-02";

    private static final String UPDATED_TO_DATE = "2018-05-03";

    private static final String UNMATCHING_UPDATED_FROM_DATE = "2018-05-10";

    private static final String UNMATCHING_UPDATED_TO_DATE = "2018-05-15";

    private static final String SUCCESS_RESPONSE_JSON_SCHEMA = "contract/raml/responses/get-products-listings-paging-200.schema.json";

    @Autowired
    private ProductRepository productRepository;

    @LocalServerPort
    private int port;

    private final RestAssuredConfig relaxedValidationConfig = RestAssured.config().sslConfig(new SSLConfig().relaxedHTTPSValidation());

    private final Map<String, Product> newlyCreatedProducts = new HashMap<>();

    private final Map<String, Object> parameters = new HashMap<>();

    private List<Product> expectedProducts;

    @RegisterExtension
    public static final MongoContainerExtension MONGO_CONTAINER_RULE = new MongoContainerExtension();

    @BeforeAll
    public static void setUpEnvVars() {
        System.setProperty("spring.data.mongodb.uri", MONGO_CONTAINER_RULE.getConnectionUrl());
    }

    @BeforeEach
    public void setup() {

        buildTestFixure();
    }

    @AfterEach
    public void tearDown() {
        productRepository.deleteAll(newlyCreatedProducts.values());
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
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, "");
        withParameter(PARAMETER_STATUS, "");
        withParameter(PARAMETER_UPDATED_FROM_DATE, "");
        withParameter(PARAMETER_UPDATED_TO_DATE, "");

        searchAndAssertResponseHasAllProducts();
    }

    @Test
    public void shouldReturnAllProductsThatHaveCommonMatchingValues() {
        withParameter(PARAMETER_ID, "00000002120008500"); //Matching for ID_1, ID_2 & ID_3
        withParameter(PARAMETER_DESCRIPTION, "Description"); //Matching for ID_1, ID_2 & ID_3
        withParameter(PARAMETER_BARCODE, "0647863"); //Matching for ID_1, ID_2 & ID_3
        withParameter(PARAMETER_STROKE, "113"); //Matching for ID_1, ID_2 & ID_3
        withParameter(PARAMETER_COLOUR_CODE, "Y"); //Matching for ID_1, ID_2 only
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, "Foods"); //Matching for ID_1, ID_2 only
        withParameter(PARAMETER_STATUS, "5"); //Matching for ID_1, ID_2 only
        withParameter(PARAMETER_UPDATED_FROM_DATE, "2018-05-02"); //Matching for ID_1, ID_2 only
        withParameter(PARAMETER_UPDATED_TO_DATE, "2018-05-03"); //Matching for ID_1, ID_2 only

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
        withParameter(PARAMETER_BARCODETYPE, "upc");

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
    public void shouldReturnProductForExactUniqueAssortmentListType() {
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_3.value());

        expectProducts(ID_3);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldReturnProductForExactUniqueStatus() {
        withParameter(PARAMETER_STATUS, STATUS_3);

        expectProducts(ID_3);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldReturnProductForExactUpdatedFromDate() {
        withParameter(PARAMETER_UPDATED_FROM_DATE, UPDATED_FROM_DATE);

        expectProducts(ID_1, ID_2, ID_3);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldReturnProductForExactUpdatedToDate() {
        withParameter(PARAMETER_UPDATED_TO_DATE, UPDATED_TO_DATE);

        expectProducts(ID_1, ID_2);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldReturnProductForExactUpdatedSourceRange() {
        withParameter(PARAMETER_UPDATED_FROM_DATE, UPDATED_FROM_DATE);
        withParameter(PARAMETER_UPDATED_TO_DATE, UPDATED_TO_DATE);

        expectProducts(ID_1, ID_2);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldReturnProductForExactUniqueAllParameters() {
        withParameter(PARAMETER_ID, ID_1);
        withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
        withParameter(PARAMETER_BARCODE, BARCODE_1);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
        withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);
        withParameter(PARAMETER_UPDATED_FROM_DATE, LAST_UPDATED_SOURCE_1);
        withParameter(PARAMETER_UPDATED_TO_DATE, LAST_UPDATED_SOURCE_1);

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
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);
        withParameter(PARAMETER_UPDATED_FROM_DATE, LAST_UPDATED_SOURCE_1);
        withParameter(PARAMETER_UPDATED_TO_DATE, LAST_UPDATED_SOURCE_1);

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
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);
        withParameter(PARAMETER_UPDATED_FROM_DATE, LAST_UPDATED_SOURCE_1);
        withParameter(PARAMETER_UPDATED_TO_DATE, LAST_UPDATED_SOURCE_1);

        expectNoProduct();

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldNotReturnAnyProductIfBarcodeDoesNotMatch() {
        withParameter(PARAMETER_BARCODE, UNMATCHING_REGEX);
        withParameter(PARAMETER_BARCODETYPE, REGEX_BARCODETYPE);

        withParameter(PARAMETER_ID, ID_1);
        withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
        withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);
        withParameter(PARAMETER_UPDATED_FROM_DATE, LAST_UPDATED_SOURCE_1);
        withParameter(PARAMETER_UPDATED_TO_DATE, LAST_UPDATED_SOURCE_1);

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
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);
        withParameter(PARAMETER_UPDATED_FROM_DATE, LAST_UPDATED_SOURCE_1);
        withParameter(PARAMETER_UPDATED_TO_DATE, LAST_UPDATED_SOURCE_1);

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
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);
        withParameter(PARAMETER_UPDATED_FROM_DATE, LAST_UPDATED_SOURCE_1);
        withParameter(PARAMETER_UPDATED_TO_DATE, LAST_UPDATED_SOURCE_1);

        expectNoProduct();

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldNotReturnAnyProductIfAssortmentListTypeDoesNotMatch() {
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, UNMATCHING_REGEX);

        withParameter(PARAMETER_ID, ID_1);
        withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
        withParameter(PARAMETER_BARCODE, BARCODE_1);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
        withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);
        withParameter(PARAMETER_STATUS, STATUS_1);
        withParameter(PARAMETER_UPDATED_FROM_DATE, LAST_UPDATED_SOURCE_1);
        withParameter(PARAMETER_UPDATED_TO_DATE, LAST_UPDATED_SOURCE_1);
    }

    @Test
    public void shouldNotReturnAnyProductIfStatusDoesNotMatch() {
        withParameter(PARAMETER_STATUS, UNMATCHING_REGEX);

        withParameter(PARAMETER_ID, ID_1);
        withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
        withParameter(PARAMETER_BARCODE, BARCODE_1);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
        withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_UPDATED_FROM_DATE, LAST_UPDATED_SOURCE_1);
        withParameter(PARAMETER_UPDATED_TO_DATE, LAST_UPDATED_SOURCE_1);
    }

    @Test
    public void shouldNotReturnAnyProductIfUpdatedSourceDoesNotMatch() {

        withParameter(PARAMETER_ID, ID_1);
        withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
        withParameter(PARAMETER_BARCODE, BARCODE_1);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
        withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);

        withParameter(PARAMETER_UPDATED_FROM_DATE, UNMATCHING_UPDATED_FROM_DATE);
        withParameter(PARAMETER_UPDATED_TO_DATE, UNMATCHING_UPDATED_TO_DATE);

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
        withParameter(PARAMETER_BARCODETYPE, "upc");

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
    public void shouldReturnProductForUniqueAssortmentListTypeRegex() {
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, REGEX_ASSORTMENT_LIST_TYPE_3);

        expectProducts(ID_3);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldReturnProductForUniqueStatusRegex() {
        withParameter(PARAMETER_STATUS, REGEX_STATUS_3);

        expectProducts(ID_3);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldReturnProductForUpdatedSourceFromDate() {
        withParameter(PARAMETER_UPDATED_FROM_DATE, UPDATED_FROM_DATE);

        expectProducts(ID_1, ID_2, ID_3);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldReturnProductForUpdatedSourceToDate() {
        withParameter(PARAMETER_UPDATED_TO_DATE, UPDATED_TO_DATE);

        expectProducts(ID_1, ID_2);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }


    @Test
    public void shouldIncludeDocumentsWithNoDescriptionIfDescriptionIsNotQueried() {
        createAndAddProduct(ID_4, TYPE_1, null, BARCODE_1, STROKE_NUMBER_1, COLOUR_CODE_1, ASSORTMENT_LIST_TYPE_1, STATUS_1, LAST_UPDATED_SOURCE_1);

        withParameter(PARAMETER_BARCODE, BARCODE_1);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
        withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);

        expectProducts(ID_1, ID_4);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldIncludeDocumentsWithNoStrokeNumberIfStrokeNumberIsNotQueried() {
        createAndAddProduct(ID_4, TYPE_1, DESCRIPTION_1, BARCODE_1, null, COLOUR_CODE_1, ASSORTMENT_LIST_TYPE_1, STATUS_1, LAST_UPDATED_SOURCE_1);

        withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
        withParameter(PARAMETER_BARCODE, BARCODE_1);
        withParameter(PARAMETER_COLOUR_CODE, COLOUR_CODE_1);
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);

        expectProducts(ID_1, ID_4);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    @Test
    public void shouldIncludeDocumentsWithNoColourCodeIfColourCodeIsNotQueried() {
        createAndAddProduct(ID_4, TYPE_1, DESCRIPTION_1, BARCODE_1, STROKE_NUMBER_1, null, ASSORTMENT_LIST_TYPE_1, STATUS_1, LAST_UPDATED_SOURCE_1);

        withParameter(PARAMETER_DESCRIPTION, DESCRIPTION_1);
        withParameter(PARAMETER_BARCODE, BARCODE_1);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_1);
        withParameter(PARAMETER_ASSORTMENT_LIST_TYPE, ASSORTMENT_LIST_TYPE_1.value());
        withParameter(PARAMETER_STATUS, STATUS_1);

        expectProducts(ID_1, ID_4);

        searchAndAssertResponseContainsOnlyExpectedProducts();
    }

    //ProductId and barcodes are mandatory fields of each documents  As are AssortmentListType and Status. There is no need to test if they are missing.

    @Test
    public void shouldBePagenated() {
        final int pageNo = 0;
        final int pageSize = 2;
        final int expectedTotalItems = 3;

        given()
                .queryParam(PARAMETER_PAGE_NO, pageNo)
                .queryParam(PARAMETER_PAGE_SIZE, pageSize)
                .queryParam(PARAMETER_DESCRIPTION, "^Description.$")
                .when()
                .get(getSearchPath())
                .then().log();

        given()
                .queryParam(PARAMETER_PAGE_NO, pageNo)
                .queryParam(PARAMETER_PAGE_SIZE, pageSize)
                .queryParam(PARAMETER_DESCRIPTION, "^Description.$")
        .when()
                .get(getSearchPath())
        .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath(SUCCESS_RESPONSE_JSON_SCHEMA))
                .rootPath("products.listing")
                .body("totalElements", is(expectedTotalItems))
                .body("number", is(pageNo))
                .body("size", is(pageSize))
                .body("totalPages", is(2))
                .body("numberOfElements", is(2))
                .body("first", is(true))
                .body("last", is(false));
    }

    private void buildTestFixure() {
        final int initialData = (int) productRepository.count();
        assertThat(initialData, is(0));

        createAndAddProduct(ID_1, TYPE_1, DESCRIPTION_1, BARCODE_1, STROKE_NUMBER_1, COLOUR_CODE_1, ASSORTMENT_LIST_TYPE_1, STATUS_1, LAST_UPDATED_SOURCE_1);
        createAndAddProduct(ID_2, TYPE_2, DESCRIPTION_2, BARCODE_2, STROKE_NUMBER_2, COLOUR_CODE_2, ASSORTMENT_LIST_TYPE_2, STATUS_2, LAST_UPDATED_SOURCE_2);
        createAndAddProduct(ID_3, TYPE_3, DESCRIPTION_3, BARCODE_3, STROKE_NUMBER_3, COLOUR_CODE_3, ASSORTMENT_LIST_TYPE_3, STATUS_3, LAST_UPDATED_SOURCE_3);

        final int newCount = (int) productRepository.count();
        assertThat(newCount, is(initialData + 3));
    }

    private void createAndAddProduct(final String productId, final ProductEnums.ProductType productType, final String productDescription, final String barcode, final String strokeNumber, final String colourCode,
                                     final ProductEnums.AssortmentListType assortmentListType, String status, String lastUpdatedSource) {
        final Product product = createProduct(productId, productType, productDescription, barcode, strokeNumber, colourCode, assortmentListType, status, lastUpdatedSource);
        newlyCreatedProducts.put(productId, product);
        productRepository.save(product);
    }

    private Product createProduct(final String productId, final ProductEnums.ProductType productType, final String productDescription, final String barcode, final String strokeNumber, final String colourCode,
                                  final ProductEnums.AssortmentListType assortmentListType, final String status, String lastUpdatedSource) {
        final Product product = ProductFactory.getProduct();

        product.setProductId(productId);
        product.setProductType(productType);
        product.setLastUpdatedSource(DateTimeExtractUtils.getInstantFromParsedDate(lastUpdatedSource));
        if (productDescription != null) {
            final ProductDescription description = new ProductDescription();
            description.setTextDescType(ProductEnums.TextDescType.LONG);
            description.setTextDesc(productDescription);
            description.setTextLanguage("EN");
            final List<ProductDescription> descriptionList = singletonList(description);
            product.setProductDescriptions(descriptionList);
        } else {
            product.setProductDescriptions(null);
        }
        final Product.Barcodes barcodes = new Product.Barcodes();
        barcodes.setUpc(barcode);
        product.setBarcodes(barcodes);
        product.setStrokeNumber(strokeNumber);
        product.setColourCode(colourCode);
        product.setAssortmentListType(assortmentListType);
        product.setStatus(status);
        product.getVersion().get(0).getBarcodes().setUpc(singletonList(barcode));

        return product;
    }



    private String getSearchPath() {
        return "http://localhost:" + port + SEARCH_PATH;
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
                        //Exception here
                        .statusCode(200)
                        .body(matchesJsonSchemaInClasspath(SUCCESS_RESPONSE_JSON_SCHEMA));
    }

    private void assertResponseIs(final ValidatableResponse response, final List<Product> productList) {
        //Exception occurs here
        response.body("products.listing.totalElements", is(productList.size()));

        final ValidatableResponse contentRoot = response.rootPath("products.listing.content");
        contentRoot.body("size()", is(productList.size()));

        for (int index = 0; index < productList.size(); index++) {
            int failedAssertionCount = 0;
            int succeededAssertionCount = 0;
            for (Product product : productList) {
                try {
                    contentRoot.body("[%d].productId", withArgs(index), is(product.getProductId()));
                    if (product.getProductDescriptions() != null) {
                        contentRoot.body("[%d].productDescriptions.textDesc", withArgs(index), is(product.getProductDescriptions().stream().map(ProductDescription::getTextDesc).collect(Collectors.toList())));
                    }
                    contentRoot.body("[%d].productType", withArgs(index), is(product.getProductType().value()));
                    contentRoot.body("[%d].lastUpdatedSource", withArgs(index), is(product.getLastUpdatedSource().toString()));
                    contentRoot.body("[%d].barcodes.UPC", withArgs(index), is(product.getBarcodes().getUpc()));
                    contentRoot.body("[%d].barcodes.EAN13", withArgs(index), is(product.getBarcodes().getEan13()));
                    contentRoot.body("[%d].barcodes.EAN8", withArgs(index), is(product.getBarcodes().getEan8()));
                    contentRoot.body("[%d].barcodes.SHORTCODE", withArgs(index), is(product.getBarcodes().getShortCode()));
                    contentRoot.body("[%d].barcodes.UPCA", withArgs(index), is(product.getBarcodes().getUpcA()));

                    if (product.getStrokeNumber() != null) {
                        contentRoot.body("[%d].strokeNumber", withArgs(index), is(product.getStrokeNumber()));
                    }
                    if (product.getColourCode() != null) {
                        contentRoot.body("[%d].colourCode", withArgs(index), is(product.getColourCode()));
                    }
                    ++succeededAssertionCount;
                } catch (AssertionError ae) {
                    ++failedAssertionCount;
                }
            }
            assertThat(succeededAssertionCount, is(1));
            assertThat(failedAssertionCount, is(productList.size() - 1));
        }
    }

    private void assertResponseHasAllProducts(final ValidatableResponse response) {

        expectedProducts = new ArrayList<>(newlyCreatedProducts.values());

        assertResponseContainsOnly(response, expectedProducts);
    }

    private void assertResponseContainsOnly(final ValidatableResponse response, final List<Product> productList) {

        response.body("products.listing.totalElements", is(productList.size()));

        final ValidatableResponse contentRoot = response.rootPath("products.listing.content");
        contentRoot.body("size()", is(productList.size()));

        for (Product product : productList) {
            contentRoot.body("productId", hasItem(product.getProductId()));
            if (product.getProductDescriptions() != null) {
                contentRoot.body("productDescriptions.textDesc", hasItem(product.getProductDescriptions().stream().map(ProductDescription::getTextDesc).collect(Collectors.toList())));
            }
            contentRoot.body("productType", hasItem(product.getProductType().value()));
            contentRoot.body("lastUpdatedSource", hasItem(product.getLastUpdatedSource().toString()));
            contentRoot.body("barcodes.UPC", hasItem(product.getBarcodes().getUpc()));
            contentRoot.body("barcodes.EAN13", hasItem(product.getBarcodes().getEan13()));
            contentRoot.body("barcodes.EAN8", hasItem(product.getBarcodes().getEan8()));
            contentRoot.body("barcodes.SHORTCODE", hasItem(product.getBarcodes().getShortCode()));
            if (product.getStrokeNumber() != null) {
                contentRoot.body("strokeNumber", hasItem(product.getStrokeNumber()));
            }
            if (product.getColourCode() != null) {
                contentRoot.body("colourCode", hasItem(product.getColourCode()));
            }
        }
    }

    private List<Product> getProducts(final String... ids) {
        return isNullOrEmpty(ids) ? Collections.emptyList() : stream(ids).map(newlyCreatedProducts::get).collect(Collectors.toList());
    }


}