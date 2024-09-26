package com.marksandspencer.dataextract.service;


import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.testutils.QueryFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;


@ExtendWith(MockitoExtension.class)
public class ParallelProductQueryHelperTest {

    @InjectMocks
    ParallelProductQueryHelper parallelProductQueryHelper;

    private ProductRequest productRequest;

    private String statusCodes = "05,06";

    private String singleStatusCode = "06";

    private String emptyStatus = "";

    private String nullStatus = null;


    @BeforeEach
    public void setUp() {
        productRequest = new ProductRequest();
    }

    @Test
    public void testQueryForDeliveryData() {
        String actualQuery = parallelProductQueryHelper.getQueryForDeliveryData();
        String expectedQuery = QueryFactory.getQueryForDeliveryData();
        thenAssertDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    @Test
    public void testQueryForSupplyChainMethodWithMultipleStatus() {

        String actualQuery = parallelProductQueryHelper.getQueryForSupplyChainMethod(statusCodes);
        String expectedQuery = QueryFactory.getQueryForSupplyChainMethod(statusCodes);
        thenAssertDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    @Test
    public void testQueryForSupplyChainMethodWithSingleStatus() {

        String actualQuery = parallelProductQueryHelper.getQueryForSupplyChainMethod(singleStatusCode);
        String expectedQuery = QueryFactory.getQueryForSupplyChainMethod(singleStatusCode);
        thenAssertDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    @Test
    public void testQueryForSupplyChainMethodWithEmptyStatus() {

        String actualQuery = parallelProductQueryHelper.getQueryForSupplyChainMethod(emptyStatus);
        String expectedQuery = QueryFactory.getQueryForSupplyChainMethod(emptyStatus);
        thenAssertDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    @Test
    public void testQueryForSupplyChainMethodWithNullStatus() {

        String actualQuery = parallelProductQueryHelper.getQueryForSupplyChainMethod(nullStatus);
        String expectedQuery = QueryFactory.getQueryForSupplyChainMethod(nullStatus);
        thenAssertDbQueryIsAsExpected(expectedQuery, actualQuery);
    }

    private void thenAssertDbQueryIsAsExpected(String expectedQuery, String actualQuery) {
        assertThat(actualQuery, is(expectedQuery));
    }

}
