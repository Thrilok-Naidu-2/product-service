package com.marksandspencer.extractor.cache;

import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.runners.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.assertNotNull;
import static org.codehaus.groovy.runtime.InvokerHelper.asList;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ProductDeletedCacheTest {

    private List<ProductDeleted> deletedProducts = asList(ProductFactory.getDefaultProductDeleted());

    private static final String PRODUCT_ID = "000000021200085999";

    private static final String PRODUCT_ID_NO_MATCH = "000000021200085997";

    @Mock
    private ProductDeletedRepository productDeletedRepository;

    @InjectMocks
    private ProductDeletedCache productDeletedCache;


    @Test
    public void shouldNotHaveProductFromCacheWithEmptyDBData() {
        deletedProducts = new ArrayList<>();
        when(productDeletedRepository.findAll()).thenReturn(deletedProducts);
        assertNull(productDeletedCache.getProductDeleted(PRODUCT_ID));
    }


    @Test
    public void shouldHaveProductFromCacheWithValidDataAvailable() {
        when(productDeletedRepository.findAll()).thenReturn(deletedProducts);
        ProductDeleted productFromCache = productDeletedCache.getProductDeleted(PRODUCT_ID);
        ProductDeleted productFromDb = deletedProducts.get(0);
        assertProduct(productFromCache, productFromDb);
    }

    @Test
    public void shouldNotHaveProductForNonMatchingProductId() {
        when(productDeletedRepository.findAll()).thenReturn(deletedProducts);
        ProductDeleted p = productDeletedCache.getProductDeleted(PRODUCT_ID_NO_MATCH);
        assertNull( productDeletedCache.getProductDeleted(PRODUCT_ID_NO_MATCH));
    }

    @Test
    public void shouldNotHaveProductIfProductIdPassedIsNull() {
        when(productDeletedRepository.findAll()).thenReturn(deletedProducts);
        assertNull(productDeletedCache.getProductDeleted(null));
    }

    private void assertProduct(ProductDeleted productFromCache, ProductDeleted productFromDb) {
        assertNotNull(productFromCache);
        assertEquals(productFromCache, productFromDb);
    }


}
