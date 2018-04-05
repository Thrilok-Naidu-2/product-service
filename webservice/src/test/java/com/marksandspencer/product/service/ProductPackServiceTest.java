package com.marksandspencer.product.service;

import com.marksandspencer.product.domain.ProductPack;
import com.marksandspencer.product.domain.ProductPackListing;
import com.marksandspencer.product.factory.ProductPackFactory;
import com.marksandspencer.product.repository.ProductPackRepository;
import com.marksandspencer.product.service.impl.ProductPackServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.Collections;
import java.util.List;

import static org.hamcrest.CoreMatchers.is;
import static org.junit.Assert.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ProductPackServiceTest {

    private static final String PRODUCT_ID = "1235";

    private static final int PAGE_NO = 0;

    private static final int PAGE_SIZE = 2;

    private final PageRequest defaultPageRequest = new PageRequest(PAGE_NO, PAGE_SIZE);

    private final ProductPack defaultProductPack = ProductPackFactory.getProductPack();

    private final List<ProductPack> DEFAULT_PRODUCT_PACK = ProductPackFactory.getProductPacksList();

    @Mock
    private ProductPackRepository productPackRepository = mock(ProductPackRepository.class);

    private ProductPackService productPackService;


    @Before
    public void setup() {
        productPackService = new ProductPackServiceImpl(productPackRepository);
    }

    @Test
    public void shouldGetProductListing() {
        final Page<ProductPack> pageProduct = new PageImpl<>(Collections.singletonList(defaultProductPack));
        when(productPackRepository.findByProductId(defaultPageRequest, "1235")).thenReturn(pageProduct);

        final Page<ProductPackListing> listing = productPackService.getProductPackByProductId(defaultPageRequest, "1235");

        assertThat(listing.getContent().size(), is(1));
        assertThat(listing.getContent().get(0).getProductId(), is(defaultProductPack.getProductId()));
        assertThat(listing.getContent().get(0).getPackID(), is(defaultProductPack.getPackID()));
        assertThat(listing.getContent().get(0).getPackVersion().get(0).getVersion(), is(defaultProductPack.getPackVersion().get(0).getVersion()));
    }
    @Test
    public void shouldGetProductPacks() {
        when(productPackRepository.findProductPacksByProductId(PRODUCT_ID)).thenReturn(DEFAULT_PRODUCT_PACK);

        final List<ProductPack> productPacks = productPackService.getProductPacksByProductId(PRODUCT_ID);

        assertThat(productPacks.size(), is(2));
        assertThat(productPacks.get(0).getProductId(), is(DEFAULT_PRODUCT_PACK.get(0).getProductId()));
        assertThat(productPacks.get(0).getPackID(), is(DEFAULT_PRODUCT_PACK.get(0).getPackID()));
        assertThat(productPacks.get(0).getPackVersion().get(0).getVersion(), is(DEFAULT_PRODUCT_PACK.get(0).getPackVersion().get(0).getVersion()));
        assertThat(productPacks.get(0).getTradeItemFormat(), is(DEFAULT_PRODUCT_PACK.get(0).getTradeItemFormat()));
        assertThat(productPacks.get(0).getQuantityUnits(), is(DEFAULT_PRODUCT_PACK.get(0).getQuantityUnits()));


    }

}
