package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusEvent;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntityDeletedProduct;
import com.marksandspencer.extractor.parser.StatusEventParser;
import com.marksandspencer.extractor.repository.StatusEventDeletedProductRepository;
import com.marksandspencer.extractor.repository.StatusEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class StatusEventDeletedProductHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private StatusEventDeletedProductRepository statusEventDeletedProductRepository;

    @Autowired
    private StatusEventRepository statusEventRepository;

    @Autowired
    private StatusEventParser statusEventParser;

    public StatusEventDeletedProductHandler(final StatusEventRepository statusEventRepository, final StatusEventDeletedProductRepository statusEventDeletedProductRepository, final StatusEventParser statusEventParser) {
        this.statusEventRepository = statusEventRepository;
        this.statusEventDeletedProductRepository = statusEventDeletedProductRepository;
        this.statusEventParser = statusEventParser;
    }

    public void processEvent(final ProductStatusEvent productStatusEvent) {
        final StatusEventEntity statusEventEntity = statusEventParser.parseEventToStatusEventEntity(productStatusEvent);

        if (!isDeletedProductExists(statusEventEntity.getProductId())) {
            saveStatusEventEntityDeletedProduct(statusEventEntity);
            statusEventRepository.save((statusEventEntity)); // so that the MW picks events when product status changes to 08, which communicates the consumer when any product is deleted
            removeAllDeletedProductStatusEvents(statusEventEntity.getProductId());
            logger.info("StatusEvent entity deleted, product Id " + statusEventEntity.getProductId());
        } else {
            logger.info("Product already deleted skip processing, product Id " + statusEventEntity.getProductId());
        }
    }

    private void removeAllDeletedProductStatusEvents(String productId) {
        try {
            statusEventRepository.deleteByProductId(productId);
        } catch (Exception e) {
            logger.error("StatusEvent entity could not be Deleted", e);
        }
    }

    private void saveStatusEventEntityDeletedProduct(StatusEventEntity statusEventEntity) {

        final StatusEventEntityDeletedProduct deletedProduct = new StatusEventEntityDeletedProduct();
        deletedProduct.setProductId(statusEventEntity.getProductId());
        deletedProduct.setLastUpdated(Instant.now());
        deletedProduct.setOffset(MDC.get("offset"));
        try {
            statusEventDeletedProductRepository.save(deletedProduct);
        } catch (Exception e) {
            logger.error("StatusEvent entity deleted product could not be saved", e);
        }
    }

    public boolean isDeletedProductExists(String productId) {
        return statusEventDeletedProductRepository.existsById(productId);
    }
}
