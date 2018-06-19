package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.handler.event.ProductDeleteEventHandler;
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

    @Value("${eventhub.sendEvents}")
    private boolean sendEvents;

    @Autowired
    private I0016DeletionParser i0016DeletionParser;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductDeleteEventHandler productDeleteEventHandler;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void processMessage(final I0016Message message) {
        List<String> ids = getDeletionIdsFromI0016Message(message);
        deleteProducts(ids);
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
        //Splitting the logic to delete Product based on ProductIds
        ids.stream().forEach(this::deleteProduct);
    }

    private void deleteProduct(final String id) {
        try {
            createDeleteEvent(id);
            productRepository.delete(id);
            logger.info("Product with ID: " + id + " deleted successfully");
        } catch (Exception e) {
            logger.error("Product with ID: " + id + " was not deleted successfully", e);
        }
    }

    private void createDeleteEvent(final String id) {
        final Product existingProduct = productRepository.findByProductId(id);
        productDeleteEventHandler.process(existingProduct);
    }

}
