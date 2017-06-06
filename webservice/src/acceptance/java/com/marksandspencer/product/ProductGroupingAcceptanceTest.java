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
import static io.restassured.path.json.JsonPath.from;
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

    private static final String ID_6 = "mfsTest000000021200085006";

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

    private static final String ITEM_ID_5 = "mfsTestG8-T0445V";

    private static final String ITEM_ID_ZERO_RESULTS = "mfsTestG8-T1440V";

    private static final String GROUP_PATH = "/api/products/v1/listing/items";

    private static final String NESTED_GROUP_PATH = GROUP_PATH + "/colours";

    private static final String PARAMETER_GROUPING = "grouping";

    private static final String PARAMETER_STROKE = "stroke";

    private static final String ATTRIBUTE_STROKE_NUMBER = "strokeNumber";

    private static final String ATTRIBUTE_PARENT_PRODUCT_ID = "parentProductId";

    private static final String ATTRIBUTE_COLOUR_CODE = "colourCode";

    private static final String LABEL_IDS = "productIds";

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

    private static final int EXPECTED_GROUPING_TOP_LEVEL = 1;

    private static final int EXPECTED_GROUPING_NESTED_LEVEL = 2;

    private HashMap<Integer, String> expectedGroupings = new HashMap<>();

    private HashMap<String, List<String>> expectedGroups = new HashMap<>();

    private HashMap<String, HashMap<String, List<String>>> expectedNestedGroups = new HashMap<>();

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

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGroup(STROKE_NUMBER_1, Arrays.asList(ID_1));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnGroupByParentProductId() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withItemIdBody(Arrays.asList(ITEM_ID_1));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_PARENT_PRODUCT_ID);
        expectGroup(PARENT_PRODUCT_ID_1, Arrays.asList(ID_1));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnMultipleGroupsWithSingleProducts() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_3));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_PARENT_PRODUCT_ID);
        expectGroup(PARENT_PRODUCT_ID_1, Arrays.asList(ID_1));
        expectGroup(PARENT_PRODUCT_ID_2, Arrays.asList(ID_4));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnMultipleGroupsWithVaryingProducts() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_2));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGroup(STROKE_NUMBER_1, Arrays.asList(ID_1, ID_3));
        expectGroup(STROKE_NUMBER_2, Arrays.asList(ID_2));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnMultipleGroupsWithMultipleProducts() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_2, ITEM_ID_4));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGroup(STROKE_NUMBER_1, Arrays.asList(ID_1, ID_3));
        expectGroup(STROKE_NUMBER_2, Arrays.asList(ID_2, ID_5));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnGroupByParentProductIdFilteredByStrokeNumber() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_2);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_4));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_PARENT_PRODUCT_ID);
        expectGroup(PARENT_PRODUCT_ID_2, Arrays.asList(ID_5));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturnNestedGroup() {
        withItemIdBody(Arrays.asList(ITEM_ID_1));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGrouping(EXPECTED_GROUPING_NESTED_LEVEL, ATTRIBUTE_COLOUR_CODE);
        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_1, Arrays.asList(ID_1));

        postAndAssertResponseContainsExpectedNestedGroups();
    }

    @Test
    public void shouldReturnNestedGroupsUnderOneGroup() {
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_5));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGrouping(EXPECTED_GROUPING_NESTED_LEVEL, ATTRIBUTE_COLOUR_CODE);

        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_1, Arrays.asList(ID_1));
        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_2, Arrays.asList(ID_6));

        postAndAssertResponseContainsExpectedNestedGroups();
    }

    @Test
    public void shouldReturnNestedGroupsUnderMultipleGroups() {
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_2, ITEM_ID_3, ITEM_ID_4, ITEM_ID_5));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGrouping(EXPECTED_GROUPING_NESTED_LEVEL, ATTRIBUTE_COLOUR_CODE);

        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_1, Arrays.asList(ID_1, ID_4));
        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_2, Arrays.asList(ID_3, ID_6));
        expectGroup(STROKE_NUMBER_2, COLOUR_CODE_1, Arrays.asList(ID_2));
        expectGroup(STROKE_NUMBER_2, COLOUR_CODE_2, Arrays.asList(ID_5));

        postAndAssertResponseContainsExpectedNestedGroups();
    }

    @Test
    public void shouldReturnNoGroups() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withItemIdBody(Arrays.asList(ITEM_ID_ZERO_RESULTS));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);

        postAndAssertResponseContainsNoGroups();
    }

    @Test
    public void shouldReturnNoGroupsByParentProductIdFilteredByStrokeNumber() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_ZERO_RESULTS);
        withItemIdBody(Arrays.asList(ITEM_ID_1, ITEM_ID_4));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_PARENT_PRODUCT_ID);

        postAndAssertResponseContainsNoGroups();
    }

    @Test
    public void shouldReturnNoNestedGroups() {
        withItemIdBody(Arrays.asList(ITEM_ID_ZERO_RESULTS));

        expectGrouping(EXPECTED_GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGrouping(EXPECTED_GROUPING_NESTED_LEVEL, ATTRIBUTE_COLOUR_CODE);

        postAndAssertResponseContainsNoGroups();
    }

    private void buildTestFixure() {
        initialData = (int) productRepository.count();

        createAndAddProduct(ID_1, STROKE_NUMBER_1, COLOUR_CODE_1, PARENT_PRODUCT_ID_1, ITEM_ID_1);
        createAndAddProduct(ID_2, STROKE_NUMBER_2, COLOUR_CODE_1, PARENT_PRODUCT_ID_1, ITEM_ID_2);
        createAndAddProduct(ID_3, STROKE_NUMBER_1, COLOUR_CODE_2, PARENT_PRODUCT_ID_1, ITEM_ID_2);
        createAndAddProduct(ID_4, STROKE_NUMBER_1, COLOUR_CODE_1, PARENT_PRODUCT_ID_2, ITEM_ID_3);
        createAndAddProduct(ID_5, STROKE_NUMBER_2, COLOUR_CODE_2, PARENT_PRODUCT_ID_2, ITEM_ID_4);
        createAndAddProduct(ID_6, STROKE_NUMBER_1, COLOUR_CODE_2, PARENT_PRODUCT_ID_1, ITEM_ID_5);

        final int newCount = (int) productRepository.count();
        Assert.assertThat(newCount, is(initialData + 6));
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

    private String getNestedGroupPath() {
        return productConfig.getEndpoint() + ":" + port + NESTED_GROUP_PATH;
    }

    private void withParameter(final String parameterName, final Object value) {
        parameters.put(parameterName, value);
    }

    private void withItemIdBody(final List<String> itemIds) {
        body.setItemId(itemIds);
    }

    private void expectGrouping(final int level, final String expectedGrouping) {
        expectedGroupings.put(level, expectedGrouping);
    }

    private void expectGroup(final String group, final List<String> ids) {
        expectedGroups.put(group, ids);
    }

    private void expectGroup(final String topGroup, final String nestedGroup, final List<String> ids) {
        HashMap<String, List<String>> nestedGroups = expectedNestedGroups.get(topGroup);
        if (nestedGroups == null) {
            nestedGroups = new HashMap<>();
        }
        nestedGroups.put(nestedGroup, ids);
        expectedNestedGroups.put(topGroup, nestedGroups);
    }

    private void postAndAssertResponseContainsExpectedGroups() {
        final ValidatableResponse response = postAndAssertSuccess(parameters, body);
        assertResponseHasExpectedGroups(response);
    }

    private void postAndAssertResponseContainsExpectedNestedGroups() {
        final ValidatableResponse response = postAndAssertSuccessForNestedGroups(parameters, body);
        assertResponseHasExpectedNestedGroups(response);
    }

    private void postAndAssertResponseContainsNoGroups() {
        final ValidatableResponse response = hasNestedGroups() ? postAndAssertSuccessForNestedGroups(parameters, body) : postAndAssertSuccess(parameters, body);
        final String grouping = expectedGroupings.get(expectedGroupings.size());
        assertResponseHasNoGroups(grouping, response);
    }

    private boolean hasNestedGroups() {
        return expectedGroupings.size() > 1;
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

    private ValidatableResponse postAndAssertSuccessForNestedGroups(final Map<String, ?> parametersMap, final Object postBody) {
        return
                given()
                        .contentType(ContentType.JSON)
                        .queryParams(parametersMap)
                        .body(postBody)
                .when()
                        .post(getNestedGroupPath())
                .then()
                        .statusCode(200);
                        //.body(matchesJsonSchemaInClasspath(SUCCESS_RESPONSE_JSON_SCHEMA));
    }

    private void assertResponseHasExpectedGroups(final ValidatableResponse response) {
        final String groupingAttribute = expectedGroupings.get(EXPECTED_GROUPING_TOP_LEVEL);
        response.body(groupingAttribute + ".size()", greaterThan(0));

        final ValidatableResponse groups = response.root(groupingAttribute);

        int i = 0;
        for (String expectedGroup : expectedGroups.keySet()) {
            final List<String> expectedGroupValues = expectedGroups.get(expectedGroup);
            groups.body("[%d].%s", withArgs(i, groupingAttribute), is(expectedGroup));
            groups.body("[%d].productIds", withArgs(i), containsInAnyOrder(expectedGroupValues.toArray(new String[expectedGroupValues.size()])));
            i++;
        }
    }

    private void assertResponseHasExpectedNestedGroups(final ValidatableResponse response) {
        final String groupingAttribute = expectedGroupings.get(EXPECTED_GROUPING_NESTED_LEVEL);
        // check there are the expected number of top-level groups
        response.body("%s.size()", withArgs(groupingAttribute), is(expectedNestedGroups.size()));

        final String responseString = response.extract().response().body().asString();
        final List<HashMap<String, Object>> actualGroups = from(responseString).getList(groupingAttribute);
        // for each top-level group...
        actualGroups.forEach(actualGroup -> assertNestedGroupsAreExpected(actualGroup));
    }

    private void assertNestedGroupsAreExpected(final HashMap<String, Object> group) {
        final String groupingAttribute = expectedGroupings.get(EXPECTED_GROUPING_TOP_LEVEL);
        final String nestedGroupingAttribute = expectedGroupings.get(EXPECTED_GROUPING_NESTED_LEVEL);

        final String grouping = (String) group.get(groupingAttribute);
        // grab the expected nested groups for the group values
        final HashMap<String, List<String>> expectedNestedGroupsForGrouping = expectedNestedGroups.get(grouping);
        final List<HashMap<String, Object>> actualNestedGroupsForGrouping = (List<HashMap<String, Object>>) group.get(nestedGroupingAttribute);
        // check we have the same number of nested groups
        Assert.assertThat(actualNestedGroupsForGrouping.size(), is(expectedNestedGroupsForGrouping.size()));

        // check that each nested group matches
        actualNestedGroupsForGrouping.forEach(actualNestedGroup -> assertNestedGroupIsExpected(nestedGroupingAttribute, actualNestedGroup, expectedNestedGroupsForGrouping));
    }

    private void assertNestedGroupIsExpected(final String groupingAttribute, final HashMap<String, Object> group, final HashMap<String, List<String>> expectedGroups) {
        final String groupValue = (String) group.get(groupingAttribute);
        final List<String> expectedProductIds = expectedGroups.get(groupValue);
        final List<String> actualProductIds = (List<String>) group.get(LABEL_IDS);
        Assert.assertThat(actualProductIds, containsInAnyOrder(expectedProductIds.toArray(new String[expectedProductIds.size()])));
    }

    private void assertResponseHasNoGroups(final String groupingAttribute, final ValidatableResponse response) {
        final String responseString = response.extract().response().body().asString();
        response.body(groupingAttribute + ".size()", is(0));
    }

}