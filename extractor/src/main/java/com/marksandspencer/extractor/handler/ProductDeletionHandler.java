package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.Version;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeletedVersion;
import com.marksandspencer.extractor.handler.event.ProductDeleteEventHandler;
import com.marksandspencer.extractor.parser.I0016DeletionParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.marksandspencer.utils.xstream.CommonUtils.notEmptyCollection;

@Component
public class ProductDeletionHandler {

    public static final String LOGGING_FIELD_DELETIONIDS = "deletionIds";

    @Value("${eventhub.sendEvents}")
    private boolean sendEvents;

    @Autowired
    private I0016DeletionParser i0016DeletionParser;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductDeletedRepository productDeletedRepository;

    @Autowired
    private ProductDeleteEventHandler productDeleteEventHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void processMessage(final I0016Message message) {

        List<Product> deletedProducts = i0016DeletionParser.parseMessageForDeletedProducts(message);
        List<Product> upcDeletedProducts = i0016DeletionParser.parseMessageForUpcDeletedProducts(message);

        if (sendEvents) {
            processMessageToEmitDeleteEvents(message, deletedProducts, upcDeletedProducts);
        }

        List<String> deletionIds = deletedProducts.stream().map(product -> product.getProductId()).collect(Collectors.toList());

        if (deletionIds.size() > 0) {
            MDC.put(LOGGING_FIELD_DELETIONIDS, Objects.toString(deletionIds));
            logger.info("Successfully parsed records for deletion with Status 08, found {} to delete", deletionIds.size());
            deletedProducts.forEach(product -> processProductDeleted(product));
        }

        deletionIds = upcDeletedProducts.stream().map(product -> product.getProductId()).collect(Collectors.toList());

        if (deletionIds.size() > 0) {
            MDC.put(LOGGING_FIELD_DELETIONIDS, Objects.toString(deletionIds));
            logger.info("Successfully parsed records with removed UPC for deletion, found {} to delete", deletionIds.size());
            upcDeletedProducts.forEach(product -> processProductDeleted(product));
        }

    }

    private void deleteExistingProduct(final String id) {
        try {
            productRepository.delete(id);
            logger.info("Product with ID: " + id + " deleted successfully");
        } catch (Exception e) {
            logger.error("Product with ID: " + id + " was not deleted successfully", e);
        }
    }

    private void saveProductDeleted(final ProductDeleted product) {
        try {
            productDeletedRepository.save(product);
            logger.info("Deleted Product saved successfully");
        } catch (Exception e) {
            logger.error("Deleted Product could not be saved", e);
        }
    }

    private void processProductDeleted(final Product product) {

        Product existingProduct = getExistingProduct(product.getProductId());
        if (existingProduct != null) {
            ProductDeleted productDeleted = new ProductDeleted();
            productDeleted.setProductId(product.getProductId());
            productDeleted.setSourceTransactionId(product.getSourceTransactionId());
            productDeleted.setLastUpdatedSource(product.getLastUpdatedSource());
            productDeleted.setMessageId(product.getMessageId());
            productDeleted.setOffset(product.getOffset());
            productDeleted.setAssortmentListType(product.getAssortmentListType());
            productDeleted.setStatus(product.getStatus());

            List<Version> existingProductVersions = existingProduct.getVersion();
            if (notEmptyCollection(existingProductVersions)) {
                List<ProductDeletedVersion> versions = existingProductVersions.stream().map(this::getTargetVersion).collect(Collectors.toList());
                productDeleted.setVersion(versions);
            }

            saveProductDeleted(productDeleted);
            deleteExistingProduct(product.getProductId());
        } else {
            logger.warn("Existing Product with ID: " + product.getProductId() + " is not found for deletion");
        }
    }

    private ProductDeletedVersion getTargetVersion(final Version existingVersion) {
        ProductDeletedVersion productDeletedVersion = new ProductDeletedVersion();
        productDeletedVersion.setVersion(existingVersion.getVersion());
        Version.Barcodes existingBarcodes = existingVersion.getBarcodes();
        if(existingBarcodes != null) {
            ProductDeletedVersion.Barcodes barcodes= new ProductDeletedVersion.Barcodes();
            barcodes.setShortCode(existingBarcodes.getShortCode());
            barcodes.setEan13(existingBarcodes.getEan13());
            barcodes.setEan8(existingBarcodes.getEan8());
            barcodes.setUpc(existingBarcodes.getUpc());
            productDeletedVersion.setBarcodes(barcodes);
        }
        return productDeletedVersion;
    }

    private void processMessageToEmitDeleteEvents(final I0016Message message, final List<Product> deletedProducts, final List<Product> upcDeletedProducts) {
        deletedProducts.forEach(product -> sendDeleteEvent(product, EventEnums.PRODUCT_DELETE_EVENT));
        upcDeletedProducts.forEach(product -> sendDeleteEvent(product, EventEnums.PRODUCT_UPC_DELETE_EVENT));
    }

    public void sendDeleteEvent(final Product product, EventEnums eventType) {
        if (product != null) {
            final Product existingProduct = getExistingProduct(product.getProductId());
            if (existingProduct != null) {
                productDeleteEventHandler.process(product, existingProduct, eventType);
            }
        }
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

    public ProductDeleteEventHandler getProductDeleteEventHandler() {
        return productDeleteEventHandler;
    }

    public void setProductDeleteEventHandler(final ProductDeleteEventHandler productDeleteEventHandler) {
        this.productDeleteEventHandler = productDeleteEventHandler;
    }

    public ProductDeletedRepository getProductDeletedRepository() {
        return productDeletedRepository;
    }

    public void setProductDeletedRepository(ProductDeletedRepository productDeletedRepository) {
        this.productDeletedRepository = productDeletedRepository;
    }

    public I0016DeletionParser getI0016DeletionParser() {
        return i0016DeletionParser;
    }

    public void setI0016DeletionParser(I0016DeletionParser i0016DeletionParser) {
        this.i0016DeletionParser = i0016DeletionParser;
    }

}
