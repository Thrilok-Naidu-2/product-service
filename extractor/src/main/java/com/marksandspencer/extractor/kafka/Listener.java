package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.handler.ProductUpdateHandler;
import com.marksandspencer.extractor.parser.I0016DeletionParser;
import com.marksandspencer.extractor.parser.I0016UpdateParser;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.file.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;

public class Listener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProductRepository repository;

    @Autowired
    private ProductUpdateHandler productUpdateHandler;

    @Autowired
    private I0016DeletionParser i0016DeletionParser;

    @Autowired
    private I0016UpdateParser i0016UpdateParser;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record) {
        try {
            I0016Message i0016Message = null;
            try {
                MDC.put("transactionId", UUID.randomUUID().toString());
                MDC.put("offset", record.offset());
                logger.info("Reading message from Kafka");
                i0016Message = (I0016Message) FileUtils.convertXmlStringToObject((String) record.value(), I0016Message.class);
                logger.info("Message successfully read from Kafka");
            } catch (Exception e) {
                logger.info("Message unsuccessfully read from Kafka");
                logger.info(e.getMessage());
            }

            String messageId = "";

            if (i0016Message != null && i0016Message.getHeader() != null) {
                messageId = i0016Message.getHeader().getMessageId();
                MDC.put("messageId", messageId);
                logger.info("Parsing message");
            } else {
                logger.info("Parsing message. No Message ID found");
            }

            processDeletionsFromI0016Message(i0016Message);
            processUpdatesFromI0016Message(i0016Message);
            latch.countDown();
        } finally {
            MDC.clear();
        }

    }

    private void processDeletionsFromI0016Message(final I0016Message message) {
        final List<String> deletionIds = getDeletionIdsFromI0016Message(message);
        productUpdateHandler.deleteProductsWithIds(deletionIds);
    }

    private List<String> getDeletionIdsFromI0016Message(final I0016Message message) {
        List<String> deletionIds = Collections.emptyList();
        final String messageId = getMessageIdFromMessage(message);
        try {
            deletionIds = i0016DeletionParser.parse(message);
            MDC.put("deletionIds", deletionIds);
            logger.info("Successfully parsed records for deletion");
        } catch (Exception e) {
            logger.info("Unsuccessfully parsed records for deletion");
            logger.info(e.getMessage());
        }
        return deletionIds;
    }

    private void processUpdatesFromI0016Message(final I0016Message message) {
        List<Product> productList = Collections.emptyList();
        final String messageId = getMessageIdFromMessage(message);
        try {
            productList = i0016UpdateParser.parse(message);
            logger.info("Successfully parsed record");
        } catch (Exception e) {
            logger.info("Unsuccessfully parsed record");
            logger.info(e.getMessage());
        }

        final int productSize = productList.size();

        logger.info( productSize + " products found.");

        int index = 1;

        for (Product product : productList) {
            MDC.put("productID", product.getProductId());
            logger.info("Storing product " + index + " of " + productSize + " products.");
            productUpdateHandler.processMessageIfMoreRecentThanExisting(product);
            logger.info("Product saved successfully");

            index++;
        }
    }

    private String getMessageIdFromMessage(final I0016Message message) {
        final I0016Message.Header header = message.getHeader();
        return header == null ? "" : header.getMessageId();
    }

    public ProductRepository getRepository() {
        return repository;
    }

    public void setRepository(final ProductRepository repository) {
        this.repository = repository;
    }

    public ProductUpdateHandler getProductUpdateHandler() {
        return productUpdateHandler;
    }

    public void setProductUpdateHandler(final ProductUpdateHandler productUpdateHandler) {
        this.productUpdateHandler = productUpdateHandler;
    }

}
