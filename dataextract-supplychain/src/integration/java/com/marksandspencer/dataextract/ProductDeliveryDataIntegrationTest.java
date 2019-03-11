package com.marksandspencer.dataextract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.domain.ProductWithDeliveryData;
import com.marksandspencer.dataextract.repository.ProductDeliveryDataRepository;
import com.marksandspencer.dataextract.testutils.DeliveryFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.util.AssertionErrors;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProductDeliveryDataIntegrationTest extends BaseParallelDataExtractIntegrationTest {

    private static final  String EXTRACT_NAME = "parallelProductSupplyChainList";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/context/dataextract/deliveryData";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/products-extract-deliverydata.schema.json";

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

    @Override
    protected int getEstimatedTimeToCreateInSec() {
        return parallelDataExtractUtils.getEstimatedTimeToCreateInSec("DeliveryData");
    }

    @Override
    protected int getExtractInterval() {
        return parallelDataExtractUtils.getExtractInterval("DeliveryData");
    }

    @Override
    protected void assertJsonContentValues(ValidatableResponse blobContent) {
        final ProductWithDeliveryData[] deliveryData =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the JSON parser explicitly because the response comes back as application/octet-stream
                        .extract().as(ProductWithDeliveryData[].class);
        assertThat(deliveryData.length, greaterThanOrEqualTo(1));
    }

    @Override
    protected void assertZippedJsonContentValues(String content) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        final ProductWithDeliveryData[] deliveryData = mapper.readValue(content, ProductWithDeliveryData[].class);
        List<ProductWithDeliveryData> expectedList = new ArrayList<ProductWithDeliveryData>();
        expectedList.add(testProduct);
        assertThat(deliveryData.length, greaterThanOrEqualTo(1));
        AssertionErrors.assertTrue("Expected products missing from results", CollectionUtils.isEqualCollection(Arrays.asList(deliveryData), expectedList));
    }

    private void deleteTestProducts() {
        deliveryDataRepository.deleteAll();
    }

}
