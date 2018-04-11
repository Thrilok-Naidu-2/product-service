package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.domain.persistence.ProductPack;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.parser.I0016UpdateParser;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Collections;
import java.util.List;

@Component
public class ProductUpdateHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${eventhub.sendEvents}")
    private boolean sendEvents;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductPackRepository productPackRepository;

    @Autowired
    private ProductEventHandler productEventHandler;

    @Autowired
    private I0016UpdateParser i0016UpdateParser;

    public void processMessage(final I0016Message message) {
        //Splitting the logic to process Product and Product Pack from the IOO16Message and have it saved in their corresponding collection
        final List<Product> products = getProductsFromMessage(message);
        products.forEach(this::processProduct);
        final List<ProductPack> productPacks = getProductPacksFromMessage(message);
        productPacks.forEach(this::processProductPack);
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
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID, product.getProductId());
        try {
            final Product existingProduct = productRepository.findByProductId(product.getProductId());
            if (productIsMoreRecentOrSameAsProduct(product, existingProduct)) {
                saveProduct(product, existingProduct);
            } else {
                logger.info("Product not most recent Ignoring");
            }
        } finally {
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
        }
    }

    private boolean productIsMoreRecentOrSameAsProduct(final Product product, final Product comparisonProduct) {
        if (comparisonProduct == null) {
            return true;
        }
        final Instant productCreationTimestamp = product.getLastUpdatedSource();
        final Instant comparisonProductCreationTimestamp = comparisonProduct.getLastUpdatedSource();
        final int cmp = productCreationTimestamp.compareTo(comparisonProductCreationTimestamp);
        if (cmp == 0 ) {
            logger.info("Duplicate product");
        }
        return comparisonProductCreationTimestamp == null || (productCreationTimestamp != null
                && cmp >= 0 );
    }

    private boolean productPackIsMoreRecentOrSameAsProductPack(final ProductPack productPack, final ProductPack comparisonProductPack) {
        if (comparisonProductPack == null) {
            return true;
        }
        final Instant productPackCreationTimestamp = productPack.getLastUpdatedSource();
        final Instant comparisonProductPackCreationTimestamp = comparisonProductPack.getLastUpdatedSource();
        final int cmp = productPackCreationTimestamp.compareTo(comparisonProductPackCreationTimestamp);
        if (cmp == 0 ) {
            logger.info("Duplicate product pack");
        }
        return comparisonProductPackCreationTimestamp == null || (productPackCreationTimestamp != null
                && cmp >= 0 );
    }

    protected void saveProduct(final Product product, final Product existingProduct) {
        if (existingProduct != null) {
            logger.info("Product exists in database and will be updated");
        }
        saveProduct(product);
        if (sendEvents) {
            productEventHandler.process(product, existingProduct);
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

    private List<ProductPack> getProductPacksFromMessage(final I0016Message message) {
        List<ProductPack> productPacks = Collections.emptyList();
        try {
            productPacks = i0016UpdateParser.parseMessageToProductPack(message);
            logger.info("Successfully parsed record for saving");
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed record for saving", e);
        }
        return productPacks;
    }

    private void processProductPack(final ProductPack productPack) {
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_PACKID, productPack.getPackID());
        try {
            final ProductPack existingProductPack = productPackRepository.findByPackID(productPack.getPackID());
            if (productPackIsMoreRecentOrSameAsProductPack(productPack, existingProductPack)) {
                saveProductPack(productPack, existingProductPack);
            } else {
                logger.info("Product Pack not most recent Ignoring");
            }
        } finally {
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PACKID);
        }
    }

    protected void saveProductPack(final ProductPack productPack, final ProductPack existingProductPack) {
        if (existingProductPack != null) {
            logger.info("ProductPack exists in database and will be updated");
        }
        saveProductPack(productPack);
    }

    private void saveProductPack(final ProductPack productPack) {
        try {
            productPackRepository.save(productPack);
            logger.info("ProductPack saved successfully");
        } catch (Exception e) {
            logger.error("ProductPack could not be saved", e);
        }
    }

    public ProductRepository getProductRepository() {
        return productRepository;
    }

    public ProductPackRepository getProductPackRepository() {
        return productPackRepository;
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

