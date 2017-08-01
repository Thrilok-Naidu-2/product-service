package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.parser.I0016DeletionParser;
import com.marksandspencer.extractor.repository.ProductRepository;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Component
public class ProductDeletionHandler {

    public static final String LOGGING_FIELD_PRODUCTID = "productId";

    public static final String LOGGING_FIELD_DELETIONIDS = "deletionIds";

    @Autowired
    private I0016DeletionParser i0016DeletionParser;

    @Autowired
    private ProductRepository productRepository;

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public void processMessage(final I0016Message message) {
        List<String> ids = getDeletionIdsFromI0016Message(message);
        deleteProducts(ids);
    }

    private List<String> getDeletionIdsFromI0016Message(final I0016Message message) {
        List<String> deletionIds = Collections.emptyList();
        try {
            deletionIds = i0016DeletionParser.parse(message);
            MDC.put(LOGGING_FIELD_DELETIONIDS, deletionIds);
            logger.info("Product deleted successfully");
        } catch (Exception e) {
            logger.info("Unsuccessfully parsed records for deletion, issue was: " + e.getMessage());
        }
        MDC.remove(LOGGING_FIELD_DELETIONIDS);
        return deletionIds;
    }

    private void deleteProducts(final List<String> ids) {
        ids.stream().forEach(id -> deleteProduct(id));
    }

    private void deleteProduct(final String id) {
        MDC.put(LOGGING_FIELD_PRODUCTID, id);
        productRepository.delete(id);
        logger.info("Product deleted successfully");
        MDC.remove(LOGGING_FIELD_PRODUCTID);
    }

}
