package com.marksandspencer.product;

import com.marksandspencer.product.configuration.ProductConfig;
import com.marksandspencer.product.configuration.SecurityConfig;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.wrappers.request.ItemIds;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import com.netflix.hystrix.Hystrix;
import io.restassured.RestAssured;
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
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.basic;
import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.withArgs;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
public class ProductGroupingAcceptanceTest {

    //The 'mfsTest' prefix is needed only to avoid data clash until acceptance tests are run against in memory database.
    //After that can be removed if some tests require life-like values. (It is not the case atm.)

    private static final String ID_1 = "mfsTest000000021200085001";

    private static final String ID_2 = "mfsTest000000021200085002";

    private static final String ID_3 = "mfsTest000000021200085003";

    private static final String ID_4 = "mfsTest000000021200085004";

    private static final String ID_5 = "mfsTest000000021200085005";

    private static final String STROKE_NUMBER_1 = "mfsTest1136";

    private static final String STROKE_NUMBER_2 = "mfsTest1137";

    private static final String STROKE_NUMBER_ZERO_RESULTS = "mfsTest6311";

    private static final String COLOUR_CODE_1 = "mfsTestY0";

    private static final String COLOUR_CODE_2 = "mfsTestY1";

    private static final String PARENT_PRODUCT_ID_1 = "mfsTest450000021200085001";

    private static final String PARENT_PRODUCT_ID_2 = "mfsTest450000021200085002";

    private static final String ITEM_ID_1 = "mfsTestG8-T0441V";

    private static final String ITEM_ID_2 = "mfsTestG8-T0442V";

    private static final String ITEM_ID_3 = "mfsTestG8-T0443V";

    private static final String ITEM_ID_4 = "mfsTestG8-T0444V";

    private static final String ITEM_ID_ZERO_RESULTS = "mfsTestG8-T1440V";

    private static final String GROUP_PATH = "/api/products/v1/listing/items";

    private static final String PARAMETER_GROUPING = "grouping";

    private static final String PARAMETER_STROKE = "stroke";

    private static final String ATTRIBUTE_STROKE_NUMBER = "strokeNumber";

    private static final String ATTRIBUTE_PARENT_PRODUCT_ID = "parentProductId";

    private static final String SUCCESS_RESPONSE_JSON_SCHEMA = "contract/raml/responses/post-item-ids-group-200.schema.json";

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductConfig productConfig;

    @Autowired
    private SecurityConfig securityConfig;

    @LocalServerPort
    private int port;

    /**
     * This is needed only until we run the test agains isolated, in-memory mongo instance.
     * TODO remove it once not needed.
     */
    private int initialData;

    private Map<String, Product> newlyCreatedProducts = new HashMap<>();

    private Map<String, Object> parameters = new HashMap<>();

    private ItemIds body = new ItemIds();

    private String expectedGroupingBy;

    private HashMap<String, List<String>> expectedGroups = new HashMap<>();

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
    public void shouldReturnGroupByStrokeNumber() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withItemIdBody(Arrays.asList(ITEM_ID_1));

        expectGroupingBy(ATTRIBUTE_STROKE_NUMBER);
        expectGroup(STROKE_NUMBER_1, Arrays.asList(ID_1));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnGroupByParentProductId() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withItemIdBody(Arrays.asList(ITEM_ID_1));

        expectGroupingBy(ATTRIBUTE_PARENT_PRODUCT_ID);
        expectGroup(PARENT_PRODUCT_ID_1, Arrays.asList(ID_1));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnMultipleGroupsWithSingleProducts() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_3));

        expectGroupingBy(ATTRIBUTE_PARENT_PRODUCT_ID);
        expectGroup(PARENT_PRODUCT_ID_1, Arrays.asList(ID_1));
        expectGroup(PARENT_PRODUCT_ID_2, Arrays.asList(ID_4));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnMultipleGroupsWithVaryingProducts() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_2));

        expectGroupingBy(ATTRIBUTE_STROKE_NUMBER);
        expectGroup(STROKE_NUMBER_1, Arrays.asList(ID_1, ID_3));
        expectGroup(STROKE_NUMBER_2, Arrays.asList(ID_2));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnMultipleGroupsWithMultipleProducts() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_2, ITEM_ID_4));

        expectGroupingBy(ATTRIBUTE_STROKE_NUMBER);
        expectGroup(STROKE_NUMBER_1, Arrays.asList(ID_1, ID_3));
        expectGroup(STROKE_NUMBER_2, Arrays.asList(ID_2, ID_5));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnGroupByParentProductIdFilteredByStrokeNumber() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_2);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_4));

        expectGroupingBy(ATTRIBUTE_PARENT_PRODUCT_ID);
        expectGroup(PARENT_PRODUCT_ID_2, Arrays.asList(ID_5));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnNoGroups() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withItemIdBody(Arrays.asList(ITEM_ID_ZERO_RESULTS));

        expectGroupingBy(ATTRIBUTE_STROKE_NUMBER);

        postAndAssertResponseContainsNoGroups();
    }

    @Test
    public void shouldReturnNoGroupsByParentProductIdFilteredByStrokeNumber() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_ZERO_RESULTS);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_4));

        expectGroupingBy(ATTRIBUTE_PARENT_PRODUCT_ID);

        postAndAssertResponseContainsNoGroups();
    }

    private void buildTestFixure() {
        initialData = (int) productRepository.count();

        createAndAddProduct(ID_1, STROKE_NUMBER_1, COLOUR_CODE_1, PARENT_PRODUCT_ID_1, ITEM_ID_1);
        createAndAddProduct(ID_2, STROKE_NUMBER_2, COLOUR_CODE_1, PARENT_PRODUCT_ID_1, ITEM_ID_2);
        createAndAddProduct(ID_3, STROKE_NUMBER_1, COLOUR_CODE_2, PARENT_PRODUCT_ID_1, ITEM_ID_2);
        createAndAddProduct(ID_4, STROKE_NUMBER_1, COLOUR_CODE_1, PARENT_PRODUCT_ID_2, ITEM_ID_3);
        createAndAddProduct(ID_5, STROKE_NUMBER_2, COLOUR_CODE_2, PARENT_PRODUCT_ID_2, ITEM_ID_4);

        final int newCount = (int) productRepository.count();
        Assert.assertThat(newCount, is(initialData + 5));
    }

    private void createAndAddProduct(final String productId, final String strokeNumber, final String colourCode, final String parentProductId, final String itemId) {
        final Product product = createProduct(productId, strokeNumber, colourCode, parentProductId, itemId);
        newlyCreatedProducts.put(productId, product);
        productRepository.save(product);
    }

    private Product createProduct(final String productId, final String strokeNumber, final String colourCode, final String parentProductId, final String itemId) {
        final Product product = ProductFactory.getProduct();

        product.setProductId(productId);
        product.setStrokeNumber(strokeNumber);
        product.setColourCode(colourCode);
        product.setParentProductId(parentProductId);
        product.setItemId(itemId);

        return product;
    }

    private String getGroupPath() {
        return productConfig.getEndpoint() + ":" + port + GROUP_PATH;
    }

    private void withParameter(final String parameterName, final Object value) {
        parameters.put(parameterName, value);
    }

    private void withItemIdBody(final List<String> itemIds) {
        body.setItemId(itemIds);
    }

    private void expectGroupingBy(final String expectedGroupingBy) {
        this.expectedGroupingBy = expectedGroupingBy;
    }

    private void expectGroup(final String group, final List<String> ids) {
        expectedGroups.put(group, ids);
    }

    private void postAndAssertResponseContainsExpectedGroups() {
        final ValidatableResponse response = postAndAssertSuccess(parameters, body);
        assertResponseHasExpectedGroups(response);
    }

    private void postAndAssertResponseContainsNoGroups() {
        final ValidatableResponse response = postAndAssertSuccess(parameters, body);
        assertResponseHasNoGroups(response);
    }

    private ValidatableResponse postAndAssertSuccess(final Map<String, ?> parametersMap, final Object postBody) {
        return
                given()
                        .contentType(ContentType.JSON)
                        .queryParams(parametersMap)
                        .body(postBody)
                .when()
                        .post(getGroupPath())
                .then()
                        .statusCode(200)
                        .body(matchesJsonSchemaInClasspath(SUCCESS_RESPONSE_JSON_SCHEMA));
    }

    private void assertResponseHasExpectedGroups(final ValidatableResponse response) {
        response.body(expectedGroupingBy + ".size()", greaterThan(0));

        final ValidatableResponse groups = response.root(expectedGroupingBy);

        int i = 0;
        for (String expectedGroup : expectedGroups.keySet()) {
            final List<String> expectedGroupValues = expectedGroups.get(expectedGroup);
            groups.body("[%d].%s", withArgs(i, expectedGroupingBy), is(expectedGroup));
            groups.body("[%d].productIds", withArgs(i), containsInAnyOrder(expectedGroupValues.toArray(new String[expectedGroupValues.size()])));
            i++;
        }
    }

    private void assertResponseHasNoGroups(final ValidatableResponse response) {
        response.body(expectedGroupingBy + ".size()", is(0));
    }

}