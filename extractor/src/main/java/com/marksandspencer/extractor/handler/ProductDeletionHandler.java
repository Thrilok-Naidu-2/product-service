package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.parser.I0016DeletionParser;
import com.marksandspencer.extractor.repository.ProductPackRepository;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Component
public class ProductDeletionHandler {

    public static final String LOGGING_FIELD_DELETIONIDS = "deletionIds";

    @Autowired
    private I0016DeletionParser i0016DeletionParser;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private ProductPackRepository productPackRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void processMessage(final I0016Message message) {
        List<String> ids = getDeletionIdsFromI0016Message(message);
        deleteProductsAndPacks(ids);
    }

    private List<String> getDeletionIdsFromI0016Message(final I0016Message message) {
        List<String> deletionIds = Collections.emptyList();
        try {
            deletionIds = i0016DeletionParser.parse(message);
            MDC.put(LOGGING_FIELD_DELETIONIDS, Objects.toString(deletionIds));
            logger.info("Successfully parsed records for deletion.");
        } catch (Exception e) {
            logger.error("Unsuccessfully parsed records for deletion.", e);
        } finally {
            MDC.remove(LOGGING_FIELD_DELETIONIDS);
        }
        return deletionIds;
    }

    private void deleteProductsAndPacks(final List<String> ids) {
        //Splitting the logic to delete Product and Product Pack from their corresponding collection based on ProductIds
        ids.stream().forEach(this::deleteProduct);
        ids.stream().forEach(this::deleteProductPack);
    }

    private void deleteProduct(final String id) {
        try {
            productRepository.delete(id);
            logger.info("Product with ID: " + id + " deleted successfully");
        } catch (Exception e) {
            logger.error("Product with ID: " + id + " was not deleted successfully", e);
        }
    }

    private void deleteProductPack(final String id) {
        try {
            productPackRepository.deleteByProductId(id);
            logger.info("ProductPack with productID: " + id + " deleted successfully");
        } catch (Exception e) {
            logger.error("ProductPack with productID: " + id + " was not deleted successfully", e);
        }
    }

}
