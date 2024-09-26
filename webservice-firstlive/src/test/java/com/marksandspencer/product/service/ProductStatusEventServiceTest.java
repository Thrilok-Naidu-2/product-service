package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductStatusEvent;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductStatusEventFactory;
import com.marksandspencer.product.helper.Constant;
import com.marksandspencer.product.repository.ProductStatusEventRepository;
import com.marksandspencer.product.service.impl.ProductStatusEventServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProductStatusEventServiceTest {

    private static final String PRODUCT_ID = "1234";

    private static final String PRODUCT_ID_2 = "5123";

    private final List<String> productIds =  Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private static final String NOT_FOUND = " could not be found.";

    private final ProductStatusEvent defaultProduct = ProductStatusEventFactory.getProductStatusEvent();

    private final ProductStatusEventRepository productStatusEventRepository = mock(ProductStatusEventRepository.class);

    private ProductStatusEventService productStatusEventService;

    @BeforeEach
    public void setup() {
        productStatusEventService = new ProductStatusEventServiceImpl(productStatusEventRepository);
    }

    @Test
    public void shouldGetProductByProductId() {
        when(productStatusEventRepository.findByProductIdAndStatus(PRODUCT_ID, Constant.PRODUCT_LIVE_STATUS)).thenReturn(defaultProduct);

        final ProductStatusEvent product = productStatusEventService.getFirstProductStatusEventByProductIdAndStatus(PRODUCT_ID, Constant.PRODUCT_LIVE_STATUS);

        assertNotNull(product);
        assertThat(product.getProductId(), is(PRODUCT_ID));
        assertThat(product.getStatus(), is(Constant.PRODUCT_LIVE_STATUS));
        assertThat(product.getAssortmentListType(), is("Outlet"));
    }

    @Test
    public void shouldThrowNoProductFoundException() {
        final String id = ProductStatusEventFactory.getProductStatusEvent().getProductId();
        when(productStatusEventRepository.findByProductIdAndStatus(id, Constant.PRODUCT_LIVE_STATUS)).thenReturn(null);
        Throwable thrown = assertThrows(NoProductFoundException.class, () -> {
            productStatusEventService.getFirstProductStatusEventByProductIdAndStatus(id, Constant.PRODUCT_LIVE_STATUS);
        });
        assertEquals("Product with id " + id + NOT_FOUND, thrown.getMessage());
    }

    @Test
    public void shouldGetProductsByProductIdList() {
        when(productStatusEventRepository.findByProductIdInAndStatus(productIds, Constant.PRODUCT_LIVE_STATUS)).thenReturn(ProductStatusEventFactory.getProductStatusEventsList());
        final List<ProductStatusEvent> products = productStatusEventService.getProductStatusEventsByProductIds(productIds, Constant.PRODUCT_LIVE_STATUS);

        verify(productStatusEventRepository, times(1)).findByProductIdInAndStatus(anyList(), anyString());
        assertTrue(products.size() == 2);
    }

}
