package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.service.ParallelProductQueryHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ProductRequestBuilderTest {

    @Mock
    private ParallelProductQueryHelper parallelProductQueryHelper;

    @InjectMocks
    private ProductRequestBuilder productRequestBuilder;

    private ProductRequest productRequest;

    private String url = "api/products/v1/context/dataextract/deliveryData";

    private String queryType = "deliverydata";

    @BeforeEach
    public void setup() {
        productRequest = new ProductRequest();
    }

    @Test
    public void testProductRequest() {
        when(parallelProductQueryHelper.getQueryForDeliveryData()).thenReturn("test");
        ProductRequest actualProductRequest = null;
        try {
            actualProductRequest = productRequestBuilder.url(url).extractType(queryType).build();
        } catch (Exception e) {
            e.printStackTrace();
        }
        ProductRequest expectedProductRequest = buildProductRequest("true", url, queryType);
        assertProductRequestIsAsExpected(expectedProductRequest, actualProductRequest);
    }


    private void assertProductRequestIsAsExpected(final ProductRequest expectedProductRequest, final ProductRequest actualProductRequest) {
        assertEquals(expectedProductRequest.getUrl(), actualProductRequest.getUrl());
        assertEquals(expectedProductRequest.getAllowDiskUse(), actualProductRequest.getAllowDiskUse());
        assertEquals(expectedProductRequest.getDbQuery(), actualProductRequest.getDbQuery());
        assertEquals(expectedProductRequest.getExtractType(), actualProductRequest.getExtractType());
    }

    private ProductRequest buildProductRequest(String allowDiskUse, String url, String queryType) {
        ProductRequest productRequest = new ProductRequest();
        productRequest.setAllowDiskUse(allowDiskUse);
        productRequest.setDbQuery("test");
        productRequest.setExtractType(queryType);
        productRequest.setUrl(url);
        return productRequest;

    }


}
