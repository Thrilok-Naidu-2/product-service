package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.Product;
import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.handler.event.ProductStatusEventHandler;
import com.marksandspencer.extractor.logging.ProductLoggingConstants;
import com.marksandspencer.extractor.parser.I0016Parser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ProductHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${kafka.sendEvents}")
    private boolean sendKafkaEvents;

    @Autowired
    private ProductStatusEventHandler productStatusEventHandler;

    @Autowired
    private I0016Parser i0016Parser;

    public void processMessage(final I0016Message message) {
        final List<Product> products = getProductsFromMessage(message);
        products.forEach(this::processProduct);
    }

    private List<Product> getProductsFromMessage(final I0016Message message) {
        List<Product> products = Collections.emptyList();

        try {
            products = i0016Parser.parseMessage(message);
            logger.info("Successfully parsed record for saving");
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed record for saving", e);
        }
        return products;
    }

    protected void processProduct(final Product product) {
        MDC.put(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID, product.getProductId());
        try {

            /*
                Emitting status event irrespective of whether the status has changed in db to avoid the scenario of
                an out of sequence message coming in and that has the time when a product moved to status 05 for the first time
             */
            if (sendKafkaEvents) {
                productStatusEventHandler.process(product);
            }
        } finally {
            MDC.remove(ProductLoggingConstants.LOGGING_FIELD_PRODUCTID);
        }
    }

    public ProductStatusEventHandler getProductStatusEventHandler() {
        return productStatusEventHandler;
    }

    public void setProductStatusEventHandler(final ProductStatusEventHandler productStatusEventHandler) {
        this.productStatusEventHandler = productStatusEventHandler;
    }
}

