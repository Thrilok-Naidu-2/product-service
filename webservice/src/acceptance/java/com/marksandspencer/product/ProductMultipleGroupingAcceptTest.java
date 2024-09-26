package com.marksandspencer.product;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.wrappers.request.HierarchyLevel8Values;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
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

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.withArgs;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static io.restassured.path.json.JsonPath.from;
import static java.util.Collections.singletonList;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.equalToCompressingWhiteSpace;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class ProductMultipleGroupingAcceptTest {

    private static final String ID_1 = "000000021200085001";

    private static final String ID_2 = "000000021200085002";

    private static final String ID_3 = "000000021200085003";

    private static final String ID_4 = "000000021200085004";

    private static final String ID_5 = "000000021200085005";

    private static final String ID_6 = "000000021200085006";

    private static final String STROKE_NUMBER_1 = "1136";

    private static final String STROKE_NUMBER_2 = "1137";

    private static final String STROKE_NUMBER_ZERO_RESULTS = "mfsTest6311";

    private static final String COLOUR_CODE_1 = "mfsTestY0";

    private static final String COLOUR_CODE_2 = "mfsTestY1";

    private static final String PARENT_PRODUCT_ID_1 = "450000021200085001";

    private static final String PARENT_PRODUCT_ID_2 = "450000021200085002";

    private static final String HIERARCHY_LEVEL_8_1 = "mfsTestG8-T0441V";

    private static final String HIERARCHY_LEVEL_8_2 = "mfsTestG8-T0442V";

    private static final String HIERARCHY_LEVEL_8_3 = "mfsTestG8-T0443V";

    private static final String HIERARCHY_LEVEL_8_4 = "mfsTestG8-T0444V";

    private static final String HIERARCHY_LEVEL_8_5 = "mfsTestG8-T0445V";

    private static final String HIERARCHY_LEVEL_8_ZERO_RESULTS = "mfsTestG8-T1440V";

    private static final String GROUP_PATH = "/api/products/v1/details/hierarchyLevel8Values";

    private static final String PARAMETER_GROUPING = "grouping";

    private static final String PARAMETER_STROKE = "stroke";

    private static final String ATTRIBUTE_STROKE_NUMBER = "strokeNumber";

    private static final String ATTRIBUTE_PARENT_PRODUCT_ID = "parentProductId";

    private static final String ATTRIBUTE_COLOUR_CODE = "colourCode";

    private static final String LABEL_IDS = "productIds";

    private static final String SUCCESS_RESPONSE_JSON_SCHEMA = "contract/raml/responses/group-200.schema.json";

    private static final String ERROR_RESPONSE_JSON_SCHEMA = "contract/raml/common/common-error-response.schema.json";

    @Autowired
    private ProductRepository productRepository;

    @LocalServerPort
    private int port;

    private final Map<String, Product> newlyCreatedProducts = new HashMap<>();

    private final Map<String, Object> parameters = new HashMap<>();

    private final HierarchyLevel8Values body = new HierarchyLevel8Values();

    private static final int GROUPING_TOP_LEVEL = 1;

    private static final int GROUPING_NESTED_LEVEL = 2;

    private final HashMap<Integer, String> expectedGroupings = new HashMap<>();

    private final HashMap<String, List<String>> expectedGroups = new HashMap<>();

    private final HashMap<String, HashMap<String, List<String>>> expectedNestedGroups = new HashMap<>();

    private static String contentType = "";

    private static final String GROUP_BY_STROKE_CONTENT_TYPE = "/x-group-stroke+";

    private static final String GROUP_BY_STROKE_COLOUR_CONTENT_TYPE = "/x-group-stroke-colour+";

    private static final String GROUP_BY_PARENT_PRODUCT_CONTENT_TYPE = "/x-group-parentproduct+";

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
    public void shouldReturnGroupByStrokeNumber() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withHierarchyLevel8Body(singletonList(HIERARCHY_LEVEL_8_1));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGroup(STROKE_NUMBER_1, singletonList(ID_1));
        contentType = GROUP_BY_STROKE_CONTENT_TYPE;
        postAndAssertResponseContainsExpectedGroups(contentType);
    }

    @Test
    public void shouldReturnGroupByStrokeNumberAndColourCode() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_COLOUR_CODE);
        withHierarchyLevel8Body(singletonList(HIERARCHY_LEVEL_8_1));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGrouping(GROUPING_NESTED_LEVEL, ATTRIBUTE_COLOUR_CODE);
        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_1, singletonList(ID_1));

        contentType = GROUP_BY_STROKE_COLOUR_CONTENT_TYPE;

        postAndAssertResponseContainsExpectedNestedGroups(contentType);


    }

    @Test
    public void shouldReturnGroupByParentProductId() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withHierarchyLevel8Body(singletonList(HIERARCHY_LEVEL_8_1));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_PARENT_PRODUCT_ID);
        expectGroup(PARENT_PRODUCT_ID_1, singletonList(ID_1));
        contentType = GROUP_BY_PARENT_PRODUCT_CONTENT_TYPE;
        postAndAssertResponseContainsExpectedGroups(contentType);
    }

    @Test
    public void shouldReturnMultipleGroupsWithSingleProducts() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withHierarchyLevel8Body(Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_3));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_PARENT_PRODUCT_ID);
        expectGroup(PARENT_PRODUCT_ID_1, singletonList(ID_1));
        expectGroup(PARENT_PRODUCT_ID_2, singletonList(ID_4));

        contentType = GROUP_BY_PARENT_PRODUCT_CONTENT_TYPE;

        postAndAssertResponseContainsExpectedGroups(contentType);
    }

    @Test
    public void shouldReturnMultipleGroupsWithVaryingProducts() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withHierarchyLevel8Body(Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGroup(STROKE_NUMBER_1, Arrays.asList(ID_1, ID_3));
        expectGroup(STROKE_NUMBER_2, singletonList(ID_2));
        contentType = GROUP_BY_STROKE_CONTENT_TYPE;
        postAndAssertResponseContainsExpectedGroups(contentType);
    }

    @Test
    public void shouldReturnMultipleGroupsWithMultipleProducts() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withHierarchyLevel8Body(Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2, HIERARCHY_LEVEL_8_4));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGroup(STROKE_NUMBER_1, Arrays.asList(ID_1, ID_3));
        expectGroup(STROKE_NUMBER_2, Arrays.asList(ID_2, ID_5));
        contentType = GROUP_BY_STROKE_CONTENT_TYPE;
        postAndAssertResponseContainsExpectedGroups(contentType);
    }

    @Test
    public void shouldReturnGroupByParentProductIdFilteredByStrokeNumber() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_2);
        withHierarchyLevel8Body(Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_4));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_PARENT_PRODUCT_ID);
        expectGroup(PARENT_PRODUCT_ID_2, singletonList(ID_5));
        contentType = GROUP_BY_PARENT_PRODUCT_CONTENT_TYPE;
        postAndAssertResponseContainsExpectedGroups(contentType);
    }

    @Test
    public void shouldReturnNestedGroup() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_COLOUR_CODE);
        withHierarchyLevel8Body(singletonList(HIERARCHY_LEVEL_8_1));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGrouping(GROUPING_NESTED_LEVEL, ATTRIBUTE_COLOUR_CODE);
        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_1, singletonList(ID_1));
        contentType = GROUP_BY_STROKE_COLOUR_CONTENT_TYPE;
        postAndAssertResponseContainsExpectedNestedGroups(contentType);
    }

    @Test
    public void shouldReturnNestedGroupsUnderOneGroup() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_COLOUR_CODE);
        withHierarchyLevel8Body(Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_5));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGrouping(GROUPING_NESTED_LEVEL, ATTRIBUTE_COLOUR_CODE);

        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_1, singletonList(ID_1));
        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_2, singletonList(ID_6));
        contentType = GROUP_BY_STROKE_COLOUR_CONTENT_TYPE;
        postAndAssertResponseContainsExpectedNestedGroups(contentType);
    }

    @Test
    public void shouldReturnNestedGroupsUnderMultipleGroups() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_COLOUR_CODE);
        withHierarchyLevel8Body(Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_2, HIERARCHY_LEVEL_8_3, HIERARCHY_LEVEL_8_4, HIERARCHY_LEVEL_8_5));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_STROKE_NUMBER);
        expectGrouping(GROUPING_NESTED_LEVEL, ATTRIBUTE_COLOUR_CODE);

        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_1, Arrays.asList(ID_1, ID_4));
        expectGroup(STROKE_NUMBER_1, COLOUR_CODE_2, Arrays.asList(ID_3, ID_6));
        expectGroup(STROKE_NUMBER_2, COLOUR_CODE_1, singletonList(ID_2));
        expectGroup(STROKE_NUMBER_2, COLOUR_CODE_2, singletonList(ID_5));
        contentType = GROUP_BY_STROKE_COLOUR_CONTENT_TYPE;
        postAndAssertResponseContainsExpectedNestedGroups(contentType);
    }

    @Test
    public void shouldReturnNoGroups() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_STROKE_NUMBER);
        withHierarchyLevel8Body(singletonList(HIERARCHY_LEVEL_8_ZERO_RESULTS));

        postAndAssertResponseContainsNoGroups();
    }

    @Test
    public void shouldReturnNoGroupsByParentProductIdFilteredByStrokeNumber() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_PARENT_PRODUCT_ID);
        withParameter(PARAMETER_STROKE, STROKE_NUMBER_ZERO_RESULTS);
        withHierarchyLevel8Body(Arrays.asList(HIERARCHY_LEVEL_8_1, HIERARCHY_LEVEL_8_4));

        postAndAssertResponseContainsNoGroups();
    }

    @Test
    public void shouldReturnNoNestedGroups() {
        withParameter(PARAMETER_GROUPING, ATTRIBUTE_COLOUR_CODE);
        withHierarchyLevel8Body(singletonList(HIERARCHY_LEVEL_8_ZERO_RESULTS));


        postAndAssertResponseContainsNoGroups();
    }

    private void buildTestFixure() {
        final int initialData = (int) productRepository.count();

        createAndAddProduct(ID_1, STROKE_NUMBER_1, COLOUR_CODE_1, PARENT_PRODUCT_ID_1, HIERARCHY_LEVEL_8_1);
        createAndAddProduct(ID_2, STROKE_NUMBER_2, COLOUR_CODE_1, PARENT_PRODUCT_ID_1, HIERARCHY_LEVEL_8_2);
        createAndAddProduct(ID_3, STROKE_NUMBER_1, COLOUR_CODE_2, PARENT_PRODUCT_ID_1, HIERARCHY_LEVEL_8_2);
        createAndAddProduct(ID_4, STROKE_NUMBER_1, COLOUR_CODE_1, PARENT_PRODUCT_ID_2, HIERARCHY_LEVEL_8_3);
        createAndAddProduct(ID_5, STROKE_NUMBER_2, COLOUR_CODE_2, PARENT_PRODUCT_ID_2, HIERARCHY_LEVEL_8_4);
        createAndAddProduct(ID_6, STROKE_NUMBER_1, COLOUR_CODE_2, PARENT_PRODUCT_ID_1, HIERARCHY_LEVEL_8_5);

        final int newCount = (int) productRepository.count();
        assertThat(newCount, is(initialData + 6));
    }

    private void createAndAddProduct(final String productId, final String strokeNumber, final String colourCode, final String parentProductId, final String hierarchyLevel8) {
        final Product product = createProduct(productId, strokeNumber, colourCode, parentProductId, hierarchyLevel8);
        newlyCreatedProducts.put(productId, product);
        productRepository.save(product);
    }

    private Product createProduct(final String productId, final String strokeNumber, final String colourCode, final String parentProductId, final String hierarchyLevel8) {
        final Product product = ProductFactory.getProduct();

        product.setProductId(productId);
        product.setStrokeNumber(strokeNumber);
        product.setColourCode(colourCode);
        product.setParentProductId(parentProductId);
        product.setHierarchyLevel8(hierarchyLevel8);

        return product;
    }

    private String getGroupPath() {
        return "http://localhost:" + port + GROUP_PATH;
    }

    private void withParameter(final String parameterName, final Object value) {
        parameters.put(parameterName, value);
    }

    private void withHierarchyLevel8Body(final List<String> hierarchyLevel8Values) {
        body.setHierarchyLevel8(hierarchyLevel8Values);
    }

    private void expectGrouping(final int level, final String expectedGrouping) {
        expectedGroupings.put(level, expectedGrouping);
    }

    private void expectGroup(final String group, final List<String> ids) {
        expectedGroups.put(group, ids);
    }

    private void expectGroup(final String topGrouping, final String nestedGrouping, final List<String> ids) {
        HashMap<String, List<String>> nestedGroups = expectedNestedGroups.get(topGrouping);
        if (nestedGroups == null) {
            nestedGroups = new HashMap<>();
        }
        nestedGroups.put(nestedGrouping, ids);
        expectedNestedGroups.put(topGrouping, nestedGroups);
    }

    private void postAndAssertResponseContainsExpectedGroups(String contentType) {
        final ValidatableResponse response = postAndAssertStatus(parameters, body, SC_OK, contentType);
        assertResponseHasExpectedGroups(response);
    }

    private void postAndAssertResponseContainsExpectedNestedGroups(String contentType) {
        final ValidatableResponse response = postAndAssertStatus(parameters, body, SC_OK, contentType);
        assertResponseHasExpectedNestedGroups(response);
    }

    private void postAndAssertResponseContainsNoGroups() {
        given()
                .contentType(JSON)
                .queryParams(parameters)
                .body(body)
                .accept(APPLICATION_JSON_VALUE)
                .when()
                .post(getGroupPath())
                .then()
                .statusCode(SC_NOT_FOUND)
                .body(matchesJsonSchemaInClasspath(ERROR_RESPONSE_JSON_SCHEMA));
    }

    private ValidatableResponse postAndAssertStatus(final Map<String, ?> parametersMap, final Object postBody, final int status, final String contentType) {
        return
        given()
                        .contentType(JSON)
                        .queryParams(parametersMap)
                        .body(postBody)
                        .accept(APPLICATION_JSON_VALUE)
                        .when()
                        .post(getGroupPath())
                        .then()
                        .statusCode(status)
                        .body(matchesJsonSchemaInClasspath(SUCCESS_RESPONSE_JSON_SCHEMA))
                        .header("Content-Type", equalToCompressingWhiteSpace("application" + contentType + "json"));
    }

    private void assertResponseHasExpectedGroups(final ValidatableResponse response) {
        final String groupingAttribute = expectedGroupings.get(GROUPING_TOP_LEVEL);
        response.body(groupingAttribute + ".size()", greaterThan(0));

        final ValidatableResponse groups = response.rootPath(groupingAttribute);

        for (int index = 0; index < expectedGroups.size(); index++) {
            int failedAssertionCount = 0;
            int succeededAssertionCount = 0;
            for (Map.Entry<String, List<String>> expectedGroupEntry : expectedGroups.entrySet()) {
                final List<String> expectedGroupValues = expectedGroupEntry.getValue();
                try {
                    groups.body("[%d].%s", withArgs(index, groupingAttribute), is(expectedGroupEntry.getKey()));
                    groups.body("[%d].productIds", withArgs(index), containsInAnyOrder(expectedGroupValues.toArray(new String[0])));
                    ++succeededAssertionCount;
                } catch (AssertionError ae) {
                    ++failedAssertionCount;
                }
            }
            assertThat(succeededAssertionCount, is(1));
            assertThat(failedAssertionCount, is(expectedGroups.size() - 1));
        }
    }

    private void assertResponseHasExpectedNestedGroups(final ValidatableResponse response) {
        final String groupingAttribute = expectedGroupings.get(GROUPING_NESTED_LEVEL);
        // check there are the expected number of top-level groups
        response.body("%s.size()", withArgs(groupingAttribute), is(expectedNestedGroups.size()));

        final String responseString = response.extract().response().body().asString();
        final List<HashMap<String, Object>> actualGroups = from(responseString).getList(groupingAttribute);
        // for each top-level group...
        actualGroups.forEach(this::assertNestedGroupsAreExpected);
    }

    @SuppressWarnings("unchecked")
    private void assertNestedGroupsAreExpected(final HashMap<String, Object> group) {
        final String groupingAttribute = expectedGroupings.get(GROUPING_TOP_LEVEL);
        final String nestedGroupingAttribute = expectedGroupings.get(GROUPING_NESTED_LEVEL);

        final String grouping = (String) group.get(groupingAttribute);
        // grab the expected nested groups for the group values
        final HashMap<String, List<String>> expectedNestedGroupsForGrouping = expectedNestedGroups.get(grouping);
        final List<HashMap<String, Object>> actualNestedGroupsForGrouping = (List<HashMap<String, Object>>) group.get(nestedGroupingAttribute);
        // check we have the same number of nested groups
        assertThat(actualNestedGroupsForGrouping.size(), is(expectedNestedGroupsForGrouping.size()));

        // check that each nested group matches
        actualNestedGroupsForGrouping.forEach(actualNestedGroup -> assertNestedGroupIsExpected(nestedGroupingAttribute, actualNestedGroup, expectedNestedGroupsForGrouping));
    }

    @SuppressWarnings("unchecked")
    private void assertNestedGroupIsExpected(final String grouping, final HashMap<String, Object> group, final HashMap<String, List<String>> expectedGroups) {
        final String groupValue = (String) group.get(grouping);
        final List<String> expectedProductIds = expectedGroups.get(groupValue);
        final List<String> actualProductIds = (List<String>) group.get(LABEL_IDS);
        assertThat(actualProductIds, containsInAnyOrder(expectedProductIds.toArray(new String[0])));
    }

}