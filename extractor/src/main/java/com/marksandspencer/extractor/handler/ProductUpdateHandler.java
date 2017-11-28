package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.parser.I0016UpdateParser;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

@Component
public class ProductUpdateHandler {

    private static final String LOGGING_FIELD_PRODUCTID = "productID";

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductEventHandler productEventHandler;

    @Autowired
    private I0016UpdateParser i0016UpdateParser;

    public void processMessage(final I0016Message message) {
        final List<Product> products = getProductsFromMessage(message);
        products.forEach(this::processProduct);
    }

    private List<Product> getProductsFromMessage(final I0016Message message) {
        List<Product> products = Collections.emptyList();
        try {
            products = i0016UpdateParser.parseMessage(message);
            logger.info("Successfully parsed record for saving");
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed record for saving", e);
        }
        return products;
    }

    private void processProduct(final Product product) {
        MDC.put(LOGGING_FIELD_PRODUCTID, product.getProductId());
        try {
            final Product existingProduct = productRepository.findByProductId(product.getProductId());
            if (productIsMoreRecentOrSameAsProduct(product, existingProduct)) {
                saveProduct(product, existingProduct);
                //TODO - check if status has changed from 04 to 05 and if it has send event to event hub
                if (isSapStatusChanged(product, existingProduct)) {
                    sendSapStatusChangeEvent();
                }
            } else {
                logger.info("Product not most recent Ignoring");
            }
        } finally {
            MDC.remove(LOGGING_FIELD_PRODUCTID);
        }
    }

    private boolean isSapStatusChanged(Product newProduct, Product existingProduct) {
        return existingProduct.getStatus().equals("04") && newProduct.getStatus().equals("05");
    }

    private void sendSapStatusChangeEvent() {
        System.out.println("************** sending a change Sap Status code Event to the event hub **************");
    }

    private boolean productIsMoreRecentOrSameAsProduct(final Product product, final Product comparisonProduct) {
        if (comparisonProduct == null) {
            return true;
        }
        final Instant productCreationTimestamp = product.getCreatedTimestamp();
        final Instant comparisonProductCreationTimestamp = comparisonProduct.getCreatedTimestamp();
        final int cmp = productCreationTimestamp.compareTo(comparisonProductCreationTimestamp);
        if (cmp == 0 ) {
            logger.info("Duplicate product");
        }
        return comparisonProductCreationTimestamp == null || (productCreationTimestamp != null
                && cmp >= 0 );
    }

    public void saveProduct(final Product product, final Product existingProduct) {
        if (existingProduct != null) {
            logger.info("Product exists in database and will be updated");
        }
        saveProduct(product);
        productEventHandler.process(product, existingProduct);
    }

    private void saveProduct(final Product product) {
        try {
            productRepository.save(product);
            logger.info("Product saved successfully");
        } catch (Exception e) {
            logger.error("Product could not be saved");
        }
    }


    public ProductRepository getProductRepository() {
        return productRepository;
    }

    //TODO - do injection through constructor
    public void setProductRepository(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductEventHandler getProductEventHandler() {
        return productEventHandler;
    }

    //TODO - do injection through constructor
    public void setProductEventHandler(final ProductEventHandler productEventHandler) {
        this.productEventHandler = productEventHandler;
    }

}

