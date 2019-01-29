package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.domain.ProductWithDeliveryData;
import com.marksandspencer.dataextract.repository.ProductDeliveryDataRepository;
import com.marksandspencer.dataextract.testutils.DeliveryFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;

import static java.util.Arrays.asList;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.Assert.assertTrue;

public class ProductDeliveryDataIntegrationTest extends BaseParallelDataExtractIntegrationTest {

    private static final  String EXTRACT_NAME = "parallelProductSupplyChainList";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/context/dataextract/deliveryData";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/products-extract-deliverydata.schema.json";

    public static final String USAGE_MESSAGE = "The current test is designed to be run against an empty collection. Use in memory mongo OR a dedicated db instance with empty collection OR refactor the test.";

    private ProductWithDeliveryData testProduct;

    @Autowired
    private ProductDeliveryDataRepository deliveryDataRepository;

    @Override
    protected String getExtractName() {
        return EXTRACT_NAME;
    }

    @Override
    protected String getExtractPath() {
        return DATA_EXTRACT_PATH;
    }

    @Override
    protected String getExtractContentSchemaJson() {
        return EXTRACT_CONTENT_SCHEMA_JSON;
    }

    @Override
    protected void createTestEntities() {
        buildDeliveryDataTestFixture();
    }

    protected void buildDeliveryDataTestFixture() {
        testProduct = DeliveryFactory.getProductWithDeliveryData();
        deliveryDataRepository.save(testProduct);
    }

    @Override
    protected void deleteTestEntities() {
        deleteTestProducts();
    }

    private void deleteTestProducts() {
        deliveryDataRepository.deleteAll();
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
       /* ProductWithDeliveryData[] products =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(ProductWithDeliveryData[].class);
        assertThat(products.length, greaterThanOrEqualTo(1));
        assertTrue((asList(products).contains(testProduct)));*/
    }

}
