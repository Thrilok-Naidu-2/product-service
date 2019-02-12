package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.domain.Product;
import com.marksandspencer.dataextract.repository.ProductSupplyChainRepository;
import com.marksandspencer.dataextract.testutils.ProductFactory;
import org.springframework.beans.factory.annotation.Autowired;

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

    private void deleteTestProduct() {
        supplyChainRepository.deleteById(testProduct.getProductId());
    }

}
