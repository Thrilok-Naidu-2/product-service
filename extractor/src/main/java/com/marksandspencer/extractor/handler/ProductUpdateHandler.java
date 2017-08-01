package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.parser.I0016UpdateParser;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.stream.IntStream;

@Component
public class ProductUpdateHandler {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductEventHandler productEventHandler;

    @Autowired
    private I0016UpdateParser i0016UpdateParser;
    
    public void processMessage(final I0016Message message) {
        List<Product> productList = Collections.emptyList();
        try {
            productList = i0016UpdateParser.parse(message);
            logger.info("Successfully parsed record for saving");
        } catch (Exception e) {
            logger.info("Unsuccessfully parsed record for saving");
            logger.info(e.getMessage());
        }

        logger.info(productList.size() + " products found to save.");

        processProducts(productList);
    }

    private void processProducts(final List<Product> products) {
        IntStream.range(0, products.size()).forEach(index -> processProductInList(products, index));
    }

    private void processProductInList(final List<Product> products, final int index) {
        final Product product = products.get(index);
        MDC.put("productID", product.getProductId());
        final int productNumber = index + 1;
        logger.info("Storing product " + productNumber + " of " + products.size() + " products.");
        processProductIfMoreRecentThanExisting(product);
    }

    private void processProductIfMoreRecentThanExisting(final Product product) {
        final Product existingProduct = productRepository.findByProductId(product.getProductId());
        if (productIsMoreRecentThanProduct(product, existingProduct)) {
            if (existingProduct != null) {
                logger.info("Product is to be updated");
            }
            saveProduct(product, existingProduct);
            logger.info("Product saved successfully");
        } else {
            logger.info("Product not most recent Ignoring");
        }
    }

    private boolean productIsMoreRecentThanProduct(final Product product, final Product comparisonProduct) {
        if (comparisonProduct == null) {
            return true;
        }
        final LocalDateTime productCreationTimestamp = product.getCreatedTimestamp();
        final LocalDateTime comparisonProductCreationTimestamp = comparisonProduct.getCreatedTimestamp();
        return comparisonProductCreationTimestamp == null || (productCreationTimestamp != null && productCreationTimestamp.isAfter(comparisonProductCreationTimestamp));
    }

    public void saveProduct(final Product product, final Product existingProduct) {
        saveProduct(product);
        productEventHandler.process(product, existingProduct);
    }

    private void saveProduct(final Product product) {
        productRepository.save(product);
    }


    public ProductRepository getProductRepository() {
        return productRepository;
    }

    //TODO - do injection throiugh constructor
    public void setProductRepository(final ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public ProductEventHandler getProductEventHandler() {
        return productEventHandler;
    }

    //TODO - do injection throiugh constructor
    public void setProductEventHandler(final ProductEventHandler productEventHandler) {
        this.productEventHandler = productEventHandler;
    }

}

