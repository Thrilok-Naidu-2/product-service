package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.deletedupc.ProductDeleted;
import com.marksandspencer.extractor.handler.event.ProductUpdateEventHandler;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.parser.I0016UpdateParser;
import com.marksandspencer.extractor.repository.ProductDeletedRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class ProductUpdateHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafkaeventhub.sendEvents}")
    private boolean sendEvents;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductUpdateEventHandler productUpdateEventHandler;

    @Autowired
    private I0016UpdateParser i0016UpdateParser;

    @Autowired
    private ProductDeletedRepository productDeletedRepository;

    List<String> parentArticlewithDeleteStatus;

    public void processMessage(final I0016Message message) {
        MDC.put("parentArticleNo", message.getPayload().getArticleHeader().getParentArticleNo());
        parentArticlewithDeleteStatus = new ArrayList<>();
        final List<Product> products = getProductsFromMessage(message);
        products.forEach(this::processProduct);
    }

    private List<Product> getProductsFromMessage(final I0016Message message) {
        List<Product> products = Collections.emptyList();

        try {
            products = i0016UpdateParser.parseMessage(message);
            logger.info("Successfully parsed record for saving");
        } catch (Exception e) {
            logger.info("Unsuccessfully parsed record for saving", e);
        }
        return products;
    }

    protected void processProduct(final Product product) {
        String parentArticleNo = MDC.get("parentArticleNo");
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID, product.getProductId());
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_ASSORTMENTLISTTYPE, product.getAssortmentListType().toString());
        try {

            /* If  any product is moved to Deleted collection by Deletion Handler due to Status 08 or UPC removed and if we
             * receive the same article again we need to reject and track it later. This is not bound to happen since the same article either would have reached status 08
             * or UPC removed and processed by Deletion Handler but we still want to log it. Please refer Deletion handler logic for more details.
             */
            final ProductDeleted productDeleted = findDeletedProduct(product.getProductId());

            if (productDeleted != null) {
                if (product.getStatus().equals("08")) {
                    logger.info("Product: {} is already part of Deleted Product", product.getProductId());
                } else {
                    logger.info("Product: {} and its status is changed from 08 to "
                                    + "{} which is not valid to be processed since it is already part of Deleted Product",
                            product.getProductId(), product.getStatus());
                    if (!parentArticlewithDeleteStatus.contains(parentArticleNo)) {
                        parentArticlewithDeleteStatus.add(parentArticleNo);
                        logger.warn("Product: {} and its status is changed from 08 to {}"
                                + " which is not valid to be processed since it is already part of Deleted Product", parentArticleNo, product.getStatus());
                    }
                }
            } else {
                final Product existingProduct = productRepository.findByProductId(product.getProductId());
                if (productIsMoreRecentOrSameAsProduct(product, existingProduct)) {
                    saveProduct(product, existingProduct);
                } else {
                    logger.info("Product not most recent Ignoring");
                }
            }
        } finally {
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_ASSORTMENTLISTTYPE);
        }
    }

    private boolean productIsMoreRecentOrSameAsProduct(final Product product, final Product comparisonProduct) {
        if (comparisonProduct == null) {
            return true;
        }
        final Instant productCreationTimestamp = product.getLastUpdatedSource();
        final Instant comparisonProductCreationTimestamp = comparisonProduct.getLastUpdatedSource();
        final int cmp = productCreationTimestamp.compareTo(comparisonProductCreationTimestamp);
        if (cmp == 0) {
            logger.info("Duplicate product");
        }
        return comparisonProductCreationTimestamp == null || (productCreationTimestamp != null
                && cmp >= 0);
    }

    protected void saveProduct(final Product product, final Product existingProduct) {
        saveProduct(product);
        if (existingProduct != null) {
            logger.info("Existing Product is updated");
            if (sendEvents) {
                productUpdateEventHandler.process(product, existingProduct);
                productUpdateEventHandler.processEvent(product, existingProduct);
            }
        } else {
            if (sendEvents) {
                productUpdateEventHandler.processEventForNewProduct(product);
            }
        }
    }

    private void saveProduct(final Product product) {
        try {
            productRepository.save(product);
            logger.info("Product saved successfully");
        } catch (Exception e) {
            logger.error("Product could not be saved", e);
        }
    }

    private ProductDeleted findDeletedProduct(final String productId) {

        return productDeletedRepository.findByProductId(productId);
    }

    public ProductRepository getProductRepository() {
        return productRepository;
    }

    //TODO - do injection through constructor
    public void setProductRepository(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductUpdateEventHandler getProductUpdateEventHandler() {
        return productUpdateEventHandler;
    }

    //TODO - do injection through constructor
    public void setProductUpdateEventHandler(final ProductUpdateEventHandler productUpdateEventHandler) {
        this.productUpdateEventHandler = productUpdateEventHandler;
    }

    public ProductDeletedRepository getProductDeletedRepository() {
        return productDeletedRepository;
    }

    public void setProductDeletedRepository(ProductDeletedRepository productDeletedRepository) {
        this.productDeletedRepository = productDeletedRepository;
    }

    public I0016UpdateParser getI0016UpdateParser() {
        return i0016UpdateParser;
    }

    public void setI0016UpdateParser(final I0016UpdateParser i0016UpdateParser) {
        this.i0016UpdateParser = i0016UpdateParser;
    }

    public void setParentArticlewithDeleteStatus(List<String> parentArticlewithDeleteStatus) {
        this.parentArticlewithDeleteStatus = parentArticlewithDeleteStatus;
    }
}

