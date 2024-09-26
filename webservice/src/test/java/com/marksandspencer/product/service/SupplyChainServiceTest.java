package com.marksandspencer.product.service;


import com.marksandspencer.product.domain.DeliveryMethodEnums;
import com.marksandspencer.product.domain.projections.ProductWithDeliveryData;
import com.marksandspencer.product.domain.wrappers.response.ProductWithDeliveryDataList;
import com.marksandspencer.product.exception.NoProductFoundException;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.repository.ProductRepository;
import com.marksandspencer.product.service.impl.SupplyChainServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class SupplyChainServiceTest {

    private final ProductWithDeliveryData defaultProduct = ProductFactory.getProductWithDeliveryData();

    private final ProductWithDeliveryDataList deliveryDataList = ProductFactory.getProductWithDeliveryDataList();

    private static final String PRODUCT_ID = "1234";

    private static final String PRODUCT_ID_2 = "5678";

    private static final List<String> PRODUCT_IDS = Arrays.asList(PRODUCT_ID, PRODUCT_ID_2);

    private final ProductRepository productRepository = mock(ProductRepository.class);

    private SupplyChainService supplyChainService;


    @BeforeEach
    public void setup() {
        supplyChainService = new SupplyChainServiceImpl(productRepository);
    }


    @Test
    public void shouldGetDeliveryDataByProductId() {
        when(productRepository.findDeliveryDataByProductId(PRODUCT_ID)).thenReturn(defaultProduct);
        final ProductWithDeliveryData productWithDeliveryData = supplyChainService.getDeliveryDataByProductId(PRODUCT_ID);
        assertNotNull(productWithDeliveryData);
        assertThat(productWithDeliveryData.getProductId(), is("1234"));
        assertEquals(productWithDeliveryData.getDeliveryData().getDeliveryMethod(), "A");
        assertEquals(productWithDeliveryData.getDeliveryData().getDelMethDesc(), DeliveryMethodEnums.DeliveryType.AMBIENT);
        assertEquals(productWithDeliveryData.getDeliveryData().getFutureDeliveryMethod(), "A");
        assertEquals(productWithDeliveryData.getDeliveryData().getFutDelMethDesc(), DeliveryMethodEnums.FutureDeliveryType.AMBIENT);
    }

    @Test
    public void shouldGetDeliveryDataListByProductIds() {
        when(productRepository.findDeliveryDataByProductIdIn(PRODUCT_IDS)).thenReturn(deliveryDataList.getDeliveryDataList());
        final List<ProductWithDeliveryData> deliveryDataList = supplyChainService.getDeliveryDataListByProductIds(PRODUCT_IDS);
        verify(productRepository, times(1)).findDeliveryDataByProductIdIn(PRODUCT_IDS);
        assertNotNull(deliveryDataList);
        assertThat(deliveryDataList.size(), is(2));
    }

    @Test
    public void shouldNotGetDeliveryDataListByProductIds() {
        when(productRepository.findDeliveryDataByProductIdIn(PRODUCT_IDS)).thenReturn(null);
        Assertions.assertThrows(NoProductFoundException.class, () -> {
            supplyChainService.getDeliveryDataListByProductIds(PRODUCT_IDS);
        });
    }

    @Test
    public void shouldThrowExceptionGetDeliveryDataListByProductIds() {
        when(productRepository.findDeliveryDataByProductIdIn(PRODUCT_IDS)).thenReturn(getProductsWithEmptyDeliveryData(deliveryDataList.getDeliveryDataList()));
        Assertions.assertThrows(NoProductFoundException.class, () -> {
            supplyChainService.getDeliveryDataListByProductIds(PRODUCT_IDS);
        });
    }

    private List<ProductWithDeliveryData> getProductsWithEmptyDeliveryData(List<ProductWithDeliveryData> deliveryDataList) {
        return deliveryDataList
                .stream()
                .filter(Objects::nonNull)
                .map(deliveryData -> {
                    deliveryData.setDeliveryData(null);
                    return deliveryData;
                })
                .collect(Collectors.toList());
    }
}
