package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.handler.event.ProductDeleteEventHandler;
import com.marksandspencer.extractor.handler.event.ProductUpcDeleteEventHandler;
import com.marksandspencer.extractor.parser.I0016DeletionParser;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class ProductDeletionHandler {

    public static final String LOGGING_FIELD_DELETIONIDS = "deletionIds";

    private static final String PRODUCT_UPC_DELETE_EVENT = "ProductUpcDeleted";

    private static final String PRODUCT_DELETE_EVENT = "ProductDeleted";

    @Value("${eventhub.sendEvents}")
    private boolean sendEvents;

    @Autowired
    private I0016DeletionParser i0016DeletionParser;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductUpcDeleteEventHandler productUpcDeleteEventHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void processMessage(final I0016Message message) {
        List<String> ids = getDeletionIdsFromI0016Message(message);
        deleteProducts(ids);
        processMessageToEmitDeleteEvents(message);
    }

    private List<String> getDeletionIdsFromI0016Message(final I0016Message message) {
        List<String> deletionIds = Collections.emptyList();
        try {
            deletionIds = i0016DeletionParser.parse(message);
            if (deletionIds.size() > 0) {
                MDC.put(LOGGING_FIELD_DELETIONIDS, Objects.toString(deletionIds));
            }
            logger.info("Successfully parsed records for deletion, found {} to delete", deletionIds.size());
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed records for deletion.", e);
        } finally {
            MDC.remove(LOGGING_FIELD_DELETIONIDS);
        }
        return deletionIds;
    }

    private void deleteProducts(final List<String> ids) {
        ids.stream().forEach(this::deleteProduct);
    }

    private void deleteProduct(final String id) {
        try {
            productRepository.delete(id);
            logger.info("Product with ID: " + id + " deleted successfully");
        } catch (Exception e) {
            logger.error("Product with ID: " + id + " was not deleted successfully", e);
        }
    }

    private void processMessageToEmitDeleteEvents(final I0016Message message) {
        List<Product> deletedProducts = i0016DeletionParser.parseMessageForDeletedProducts(message);
        List<Product> upcDeletedProducts = i0016DeletionParser.parseMessageForUpcDeletedProducts(message);
        deletedProducts.forEach(this::createDeleteEvent);
        upcDeletedProducts.forEach(this::createUPCDeleteEvent);
    }

    public void createDeleteEvent(final Product product) {
        final Product existingProduct = getExistingProduct(product.getProductId());
        productUpcDeleteEventHandler.process(product, existingProduct, PRODUCT_DELETE_EVENT);
    }

    public void createUPCDeleteEvent(final Product product) {
        final Product existingProduct = getExistingProduct(product.getProductId());
        productUpcDeleteEventHandler.process(product, existingProduct, PRODUCT_UPC_DELETE_EVENT);
    }

    private Product getExistingProduct(final String productId) {
        return productRepository.findByProductId(productId);
    }

    public ProductRepository getProductRepository() {
        return productRepository;
    }

    public void setProductRepository(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductUpcDeleteEventHandler getProductUpcDeleteEventHandler() {
        return productUpcDeleteEventHandler;
    }

    public void setProductUpcDeleteEventHandler(final ProductUpcDeleteEventHandler productUpcDeleteEventHandler) {
        this.productUpcDeleteEventHandler = productUpcDeleteEventHandler;
    }

}
