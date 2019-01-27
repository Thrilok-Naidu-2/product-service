package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.repository.ProductSupplyChainRepository;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import io.restassured.parsing.Parser;
import io.restassured.response.ValidatableResponse;
import org.springframework.beans.factory.annotation.Autowired;

import static java.util.Arrays.asList;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.junit.Assert.assertTrue;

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

    private void deleteTestProduct() {
        supplyChainRepository.delete(testProduct.getProductId());
    }

    @Override
    protected void assertContentValues(ValidatableResponse blobContent) {
        Product[] products =
                blobContent
                        .defaultParser(Parser.JSON) //need to specify the parser explicitly because the response comes back as application/octet-stream
                        .extract().as(Product[].class);
        assertThat(products.length, greaterThanOrEqualTo(1));
        assertTrue((asList(products).contains(testProduct)));
    }
}
