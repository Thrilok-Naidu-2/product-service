package com.marksandspencer.dataextract;

import com.marksandspencer.dataextract.domain.ProductWithDeliveryData;
import com.marksandspencer.dataextract.repository.ProductDeliveryDataRepository;
import com.marksandspencer.dataextract.testutils.DeliveryFactory;
import org.springframework.beans.factory.annotation.Autowired;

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

    private void deleteTestProducts() {
        deliveryDataRepository.deleteAll();
    }

}
