package com.marksandspencer.pack.service;

import com.marksandspencer.pack.domain.ProductPack;
import com.marksandspencer.pack.factory.ProductPackFactory;
import com.marksandspencer.pack.repository.ProductPackRepository;
import com.marksandspencer.pack.service.impl.ProductPackServiceImpl;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.springframework.data.domain.PageRequest;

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

        final List<ProductPack> productPacks = productPackService.getProductPacksByProductId(PRODUCT_ID);

        assertThat(productPacks.size(), is(2));
        assertThat(productPacks.get(0).getProductId(), is(defaultProductPackList.get(0).getProductId()));
        assertThat(productPacks.get(0).getPackID(), is(defaultProductPackList.get(0).getPackID()));
        assertThat(productPacks.get(0).getPackVersion().get(0).getVersion(), is(defaultProductPackList.get(0).getPackVersion().get(0).getVersion()));
        assertThat(productPacks.get(0).getTradeItemFormat(), is(defaultProductPackList.get(0).getTradeItemFormat()));
        assertThat(productPacks.get(0).getQuantityUnits(), is(defaultProductPackList.get(0).getQuantityUnits()));


    }

}
