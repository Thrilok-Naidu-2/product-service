package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.factory.ProductFactory;
import com.marksandspencer.extractor.parser.I0016DeletionParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static java.util.Collections.emptyList;
import static java.util.List.of;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ProductDeleteHandlerTest {

    private static final Product PRODUCT = ProductFactory.getProduct_001();

    private static final Product PRODUCT_UPC_REMOVED = ProductFactory.getProduct_001_UPC_Removed();

    private static final Product PRODUCT_UPC_DELETED = ProductFactory.getProduct_001_Deleted();

    private final ProductRepository productRepository = mock(ProductRepository.class);

    private final ProductDeletedRepository productDeletedRepository = mock(ProductDeletedRepository.class);

    private final I0016DeletionParser i0016DeletionParser = mock(I0016DeletionParser.class);

    private final ProductDeletionHandler productDeletionHandler = new ProductDeletionHandler();

    List<Product> existingProducts = new ArrayList<>();

    @BeforeEach
    public void before() {
        productDeletionHandler.setProductRepository(productRepository);
        productDeletionHandler.setProductDeletedRepository(productDeletedRepository);
        productDeletionHandler.setI0016DeletionParser(i0016DeletionParser);
        when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
    }

    @Test
    public void testHandlerIfProductWithDeletedStatusIsProcessed() {

        when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
        when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(of(PRODUCT_UPC_DELETED));

        existingProducts.add(PRODUCT);

        productDeletionHandler.processMessage(new I0016Message(), existingProducts);

        verify(productRepository, never()).findByProductId(PRODUCT.getProductId());
        verify(productDeletedRepository, times(1)).save(any(ProductDeleted.class));
        verify(productRepository, times(1)).deleteById(PRODUCT.getProductId());
    }

    @Test
    public void testHandlerIfEventIsInvalid() {

        when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
        when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(of(PRODUCT_UPC_DELETED));

        existingProducts.add(PRODUCT);

        productDeletionHandler.processMessage(new I0016Message(), existingProducts);
    }

    @Test
    public void testHandlerIfProductWithDeletedStatusIsProcessedWithoutExistingProduct() {

        when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(null);
        when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(of(PRODUCT_UPC_DELETED));

        productDeletionHandler.processMessage(new I0016Message(), existingProducts);

        verify(productRepository, never()).findByProductId(PRODUCT.getProductId());
        verify(productDeletedRepository, times(1)).save(any(ProductDeleted.class));
        verify(productRepository, times(1)).deleteById(PRODUCT.getProductId());
    }

    @Test
    public void testHandlerIfProductWithUpcRemovedIsProcessed() {

        when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT);
        when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(emptyList());

        existingProducts.add(PRODUCT);

        productDeletionHandler.processMessage(new I0016Message(), existingProducts);
        verify(productRepository, never()).findByProductId(PRODUCT.getProductId());
        verify(productDeletedRepository, never()).save(any(ProductDeleted.class));
        verify(productRepository, never()).deleteById(PRODUCT.getProductId());
    }

    @Test
    public void testHandlerIfProductWithoutUpcShouldBeProcessed() {

        when(productRepository.findByProductId(PRODUCT.getProductId())).thenReturn(PRODUCT_UPC_REMOVED);
        when(i0016DeletionParser.parseMessageForDeletedProducts(any())).thenReturn(emptyList());

        existingProducts.add(PRODUCT_UPC_REMOVED);

        productDeletionHandler.processMessage(new I0016Message(), existingProducts);

        verify(productRepository, never()).findByProductId(PRODUCT.getProductId());
        verify(productDeletedRepository, never()).save(any(ProductDeleted.class));
        verify(productRepository, never()).deleteById(PRODUCT.getProductId());
    }
}
