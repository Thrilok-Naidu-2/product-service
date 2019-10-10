package com.marksandspencer.dataextract;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.repository.ProductSupplyChainRepository;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;

import java.io.IOException;
import java.util.Arrays;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProductSupplyChainIntegrationTest extends BaseParallelDataExtractIntegrationTest {

    private static final  String EXTRACT_NAME = "parallelProductSupplyChainList";

    private static final String DATA_EXTRACT_PATH = "/api/products/v1/context/dataextract/supplyChainMethod";

    private static final String EXTRACT_CONTENT_SCHEMA_JSON = "contract/raml/responses/products-extract-supplychain.schema.json";

    @Autowired
    private ProductSupplyChainRepository supplyChainRepository;

    private Product testProduct;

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
        testProduct = ProductFactory.getDefaultProduct();
        supplyChainRepository.save(testProduct);
    }

    @Override
    protected void deleteTestEntities() {
        deleteTestProduct();
    }

    @Override
    protected int getEstimatedTimeToCreateInSec() {
        return parallelDataExtractUtils.getEstimatedTimeToCreateInSec("SupplyChain");
    }

    @Override
    protected int getExtractInterval() {
        return parallelDataExtractUtils.getExtractInterval("SupplyChain");
    }

    @Override
    protected void assertJsonContentValues(ValidatableResponse blobContent) {
        final Product[] products =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the JSON parser explicitly because the response comes back as application/octet-stream
                        .extract().as(Product[].class);

        assertThat(products.length, greaterThanOrEqualTo(1));
        assertTrue(Arrays.stream(products).allMatch(product -> product.getSupplyChainmethod().equals("Y")));
        assertTrue(Arrays.stream(products).allMatch(product -> product.getStatus().equals("05")));
    }

    @Override
    protected void assertZippedJsonContentValues(String content) throws IOException {
        final ObjectMapper mapper = new ObjectMapper();
        final Product[] products = mapper.readValue(content, Product[].class);
        assertThat(products.length, greaterThanOrEqualTo(1));
        assertTrue(Arrays.stream(products).allMatch(product -> product.getSupplyChainmethod().equals("Y")));
        assertTrue(Arrays.stream(products).allMatch(product -> product.getStatus().equals("05")));
    }

    private void deleteTestProduct() {
        supplyChainRepository.deleteById(testProduct.getProductId());
    }

}
