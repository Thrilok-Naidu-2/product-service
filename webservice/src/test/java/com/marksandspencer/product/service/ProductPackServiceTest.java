package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.Product;
import com.marksandspencer.product.domain.ProductPack;
import com.marksandspencer.product.domain.ProductPackListing;
import com.marksandspencer.product.factory.ProductFactory;
import com.marksandspencer.product.factory.ProductPackFactory;
import com.marksandspencer.product.repository.ProductPackRepository;
import com.marksandspencer.product.service.impl.ProductPackServiceImpl;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProductPackServiceTest {

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    private static final String PRODUCT_ID = "1234";

    private static final String PACK_ID = "123";

    private static final int VERSION = 0;

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private static final int PAGE_TOTAL_ELEMENTS = 10;

    private final PageRequest defaultPageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

    private final ProductPack defaultProductPack = ProductPackFactory.getProductPack();

    private final ProductPackRepository productPackRepository = mock(ProductPackRepository.class);

    private ProductPackService productPackService;


    @Before
    public void setup() {
        productPackService = new ProductPackServiceImpl(productPackRepository);
    }

    @Test
    public void shouldGetProductListing() {
        final Page<ProductPack> pageProduct = new PageImpl<>(Collections.singletonList(defaultProductPack));
        when(productPackRepository.findByProductId(defaultPageRequest, PRODUCT_ID)).thenReturn(pageProduct);

        final Page<ProductPackListing> listing = productPackService.getProductPackByProductId(defaultPageRequest, PRODUCT_ID);

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(PRODUCT_ID));
        assertThat(listing.getContent().get(0).getPackID(), is(PACK_ID));
        assertThat(listing.getContent().get(0).getPackVersion().get(0).getVersion(), is(VERSION));
    }
}
