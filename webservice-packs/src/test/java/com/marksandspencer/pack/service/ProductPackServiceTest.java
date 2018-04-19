package com.marksandspencer.pack.service;

import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.exceptions.NoProductPackFoundException;
import com.marksandspencer.pack.factory.ProductPackFactory;
import com.marksandspencer.pack.repository.ProductPackRepository;
import com.marksandspencer.pack.service.impl.ProductPackServiceImpl;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.mockito.Mock;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProductPackServiceTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    private static final String PRODUCT_ID = "1235";

    private final List<ProductPack> defaultProductPackList = ProductPackFactory.getProductPacksList();

    @Mock
    private ProductPackRepository productPackRepository = mock(ProductPackRepository.class);

    private ProductPackService productPackService;


    @Before
    public void setup() {
        productPackService = new ProductPackServiceImpl(productPackRepository);
    }


    @Test
    public void shouldGetProductPacks() {
        when(productPackRepository.findProductPacksByProductId(PRODUCT_ID)).thenReturn(defaultProductPackList);

        final List<ProductPack> productPacks = productPackService.getPacksByProductId(PRODUCT_ID);

        assertEquals(defaultProductPackList, productPacks);

    }

    @Test
    public void shouldThrowNoProductPackFoundException() {

        List<ProductPack> emptyList = new ArrayList<>();
        when(productPackRepository.findProductPacksByProductId(PRODUCT_ID)).thenReturn(emptyList);
        thrown.expect(NoProductPackFoundException.class);
        thrown.expectMessage("Product pack for Product id " + PRODUCT_ID + " could not be found.");
        productPackService.getPacksByProductId(PRODUCT_ID);
    }

}
