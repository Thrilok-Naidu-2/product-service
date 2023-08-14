package com.marksandspencer.product;

import com.marksandspencer.product.domain.wrappers.request.StrokeNumbers;
import com.marksandspencer.test.utils.extensions.services.containers.MongoContainerExtension;
import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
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

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.RestAssured.withArgs;
import static io.restassured.http.ContentType.JSON;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static java.util.Arrays.asList;
import static java.util.Collections.singletonList;
import static org.apache.http.HttpStatus.SC_NOT_FOUND;
import static org.apache.http.HttpStatus.SC_OK;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@ExtendWith(SpringExtension.class)
@SpringBootTest(webEnvironment = RANDOM_PORT)
@DirtiesContext
@TestPropertySource(properties = {"spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.mongo.embedded.EmbeddedMongoAutoConfiguration"})
public class ProductStrokeGroupingAcceptanceTest {
    private static final String ID_1 = "000000022080556001";

    private static final String ID_2 = "000000022080556002";

    private static final String ID_3 = "000000022080556003";

    private static final String ID_4 = "000000060209877001";

    private static final String ID_5 = "000000060209877002";

    private static final String ID_6 = "000000060209877003";

    private static final String STROKE_NUMBER_1 = "8019";

    private static final String STROKE_NUMBER_INVALID = "0011";

    private static final String COLOUR_CODE_1 = "mfsTestY0";

    private static final String COLOUR_CODE_2 = "mfsTestY1";

    private static final String PARENT_PRODUCT_ID_1 = "000000022080556001";

    private static final String PARENT_PRODUCT_ID_2 = "000000000060209877";

    private static final String HIERARCHY_LEVEL_8_1 = "G8-T6401A";

    private static final String HIERARCHY_LEVEL_8_2 = "G8-T5771N";

    private static final String GROUP_PATH = "/api/products/v1/grouping/strokes";

    private static final String PARAMETER_GROUPING = "hierarchyLevel8";

    private static final String PARAMETER_STROKE = "stroke";

    private static final String ATTRIBUTE_HIERARCHY_LEVEL = "hierarchyLevel8";

    private final StrokeNumbers body = new StrokeNumbers();

    private final StrokeNumbers invalidbody = new StrokeNumbers();

    private static final String SUCCESS_RESPONSE_JSON_SCHEMA = "contract/raml/responses/group-200.schema.json";

    private static final String ERROR_RESPONSE_JSON_SCHEMA = "contract/raml/common/common-error-response.schema.json";

    @Autowired
    private ProductRepository productRepository;

    @LocalServerPort
    private int port;

    private final Map<String, Product> newlyCreatedProducts = new LinkedHashMap<>();

    private final Map<String, Object> parameters = new LinkedHashMap<>();

    private static final int GROUPING_TOP_LEVEL = 1;

    private final Map<Integer, String> expectedGroupings = new LinkedHashMap<>();

    private final Map<String, List<String>> expectedGroups = new LinkedHashMap<>();

    private final Map<String, Map<String, List<String>>> expectedNestedGroups = new LinkedHashMap<>();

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
    public void shouldReturnGroupByHierarchyLevel8() {
        createParameter("grouping", PARAMETER_GROUPING);
        withStrokeNumber(singletonList(STROKE_NUMBER_1), singletonList(STROKE_NUMBER_INVALID));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_HIERARCHY_LEVEL);
        expectGroup(HIERARCHY_LEVEL_8_1, asList(ID_1, ID_2, ID_3));
        expectGroup(HIERARCHY_LEVEL_8_2, asList(ID_4, ID_5, ID_6));

        postAndAssertResponseContainsExpectedGroups();
    }

    @Test
    public void shouldReturn404forInvalidStroke() {
        createParameter("grouping", PARAMETER_GROUPING);
        withStrokeNumber(singletonList(STROKE_NUMBER_1), singletonList(STROKE_NUMBER_INVALID));

        expectGrouping(GROUPING_TOP_LEVEL, ATTRIBUTE_HIERARCHY_LEVEL);
        expectGroup(HIERARCHY_LEVEL_8_1, asList(ID_1, ID_2, ID_3));
        expectGroup(HIERARCHY_LEVEL_8_2, asList(ID_4, ID_5, ID_6));

        postAndAssertNotFoundResponse(parameters, invalidbody, SC_NOT_FOUND);
    }

    private void buildTestFixure() {
        int initialData = (int) productRepository.count();

        createAndAddProduct(ID_1, STROKE_NUMBER_1, COLOUR_CODE_1, PARENT_PRODUCT_ID_1, HIERARCHY_LEVEL_8_1);
        createAndAddProduct(ID_2, STROKE_NUMBER_1, COLOUR_CODE_1, PARENT_PRODUCT_ID_1, HIERARCHY_LEVEL_8_1);
        createAndAddProduct(ID_3, STROKE_NUMBER_1, COLOUR_CODE_1, PARENT_PRODUCT_ID_1, HIERARCHY_LEVEL_8_1);
        createAndAddProduct(ID_4, STROKE_NUMBER_1, COLOUR_CODE_2, PARENT_PRODUCT_ID_2, HIERARCHY_LEVEL_8_2);
        createAndAddProduct(ID_5, STROKE_NUMBER_1, COLOUR_CODE_2, PARENT_PRODUCT_ID_2, HIERARCHY_LEVEL_8_2);
        createAndAddProduct(ID_6, STROKE_NUMBER_1, COLOUR_CODE_2, PARENT_PRODUCT_ID_2, HIERARCHY_LEVEL_8_2);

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

    private void createParameter(final String parameterName, final Object value) {
        parameters.put(parameterName, value);
    }

    private void withStrokeNumber(final List<String> strokeNumberValues, final List<String> invalidStrokeNumberValues) {
        body.setStrokeNumber(strokeNumberValues);
        invalidbody.setStrokeNumber(invalidStrokeNumberValues);
    }

    private void expectGrouping(final int level, final String expectedGrouping) {
        expectedGroupings.put(level, expectedGrouping);
    }

    private void expectGroup(final String group, final List<String> ids) {
        expectedGroups.put(group, ids);
    }

    private void postAndAssertResponseContainsExpectedGroups() {
        final ValidatableResponse response = postAndAssertStatus(parameters, body, SC_OK);
        assertResponseHasExpectedGroups(response);
    }

    private ValidatableResponse postAndAssertStatus(final Map<String, ?> parametersMap, final Object postBody, final int status) {
        return
                given()
                        .contentType(JSON)
                        .queryParams(parametersMap)
                        .body(postBody)
                        .when()
                        .post(getGroupPath())
                        .then()
                        .statusCode(status)
                        .body(matchesJsonSchemaInClasspath(SUCCESS_RESPONSE_JSON_SCHEMA));
    }

    private void assertResponseHasExpectedGroups(final ValidatableResponse response) {
        final String groupingAttribute = expectedGroupings.get(GROUPING_TOP_LEVEL);
        response.body(groupingAttribute + ".size()", greaterThan(0));

        final ValidatableResponse groups = response.rootPath(groupingAttribute);

        for (int i = 0; i < expectedGroups.size(); i++) {
            int failedAssertionCount = 0;
            int succeededAssertionCount = 0;
            for (Map.Entry<String, List<String>> expectedGroupEntry : expectedGroups.entrySet()) {
                final List<String> expectedGroupValues = expectedGroupEntry.getValue();
                try {
                    groups.body("[%d].%s", withArgs(i, groupingAttribute), is(expectedGroupEntry.getKey()));
                    groups.body("[%d].productIds", withArgs(i), containsInAnyOrder(expectedGroupValues.toArray(new String[expectedGroupValues.size()])));
                    ++succeededAssertionCount;
                } catch (AssertionError ae) {
                    ++failedAssertionCount;
                }
            }
            assertThat(succeededAssertionCount, is(1));
            assertThat(failedAssertionCount, is(expectedGroups.size() - 1));
        }
    }

    private ValidatableResponse postAndAssertNotFoundResponse(final Map<String, ?> parametersMap, final Object postBody, final int status) {
        return
                given()
                        .contentType(JSON)
                        .queryParams(parametersMap)
                        .body(postBody)
                        .when()
                        .post(getGroupPath())
                        .then()
                        .statusCode(status)
                        .body(matchesJsonSchemaInClasspath(ERROR_RESPONSE_JSON_SCHEMA));
    }
}