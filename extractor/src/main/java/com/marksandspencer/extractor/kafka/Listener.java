package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.domain.persistence.Product;
import com.marksandspencer.extractor.handler.ProductUpdateHandler;
import com.marksandspencer.extractor.parser.I0016Parser;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.file.FileUtils;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.CountDownLatch;

public class Listener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProductRepository repository;

    @Autowired
    private ProductUpdateHandler productUpdateHandler;

    @Autowired
    private I0016Parser i0016Parser;

    public CountDownLatch getLatch() {
        return latch;
    }

    public void resetLatch() {
        latch = new CountDownLatch(1);
    }

    private CountDownLatch latch = new CountDownLatch(1);

    @KafkaListener(topics = "${kafka.topic}")
    public void listen(final ConsumerRecord<?, ?> record) {
        I0016Message i0016Message = null;
        try {
            logger.info("Reading message from Kafka at offset " + record.offset());
            i0016Message = (I0016Message) FileUtils.convertXmlStringToObject((String) record.value(), I0016Message.class);
            logger.info("Message successfully read from Kafka at offset " + record.offset());
        } catch (Exception e) {
            logger.info("Message unsuccessfully read from Kafka at offset " + record.offset());
            logger.info(e.getMessage());
        }

        String messageId = "";

        if (i0016Message != null && i0016Message.getHeader() != null) {
            messageId = i0016Message.getHeader().getMessageId();
            logger.info("Parsing message with Kafka offset " + record.offset() + " The Message ID: " + messageId);
        } else {
            logger.info("Parsing message with Kafka offset " + record.offset() + " No Message ID found");
        }

        List<Product> productList = null;

        processDeletionsFromI0016Message(i0016Message);

        try {
            productList = i0016Parser.parse(i0016Message);
            logger.info("Successfully parsed record with Message ID: " + ( messageId != null ? messageId : "" ));
        } catch (Exception e) {
            logger.info("Unsuccessfully parsed record with Message ID: " + ( messageId != null ? messageId : "" ));
            logger.info(e.getMessage());
        }

        final int productSize = ( productList != null ? productList.size() : 0 );

        logger.info( productSize + " products found.");

        int index = 1;

        for (Product product : productList) {
            logger.info("Storing product " + index + " of " + productSize + " products. The current product's productID is: " + product.getProductId());
            productUpdateHandler.processMessageUnderConditions(product);
            logger.info("Product with product ID: " + product.getProductId() + " saved successfully");

            index++;
        }
        latch.countDown();
    }

    private void processDeletionsFromI0016Message(final I0016Message message) {
        final List<String> deletionIds = getDeletionIdsFromI0016Message(message);
        productUpdateHandler.deleteProductsWithIds(deletionIds);
    }

    private List<String> getDeletionIdsFromI0016Message(final I0016Message message) {
        List<String> deletionIds = Collections.emptyList();
        final String messageId = getMessageIdFromMessage(message);
        try {
            deletionIds = i0016Parser.getProductIdsToDeleteFromI0016Message(message);
            logger.info("Successfully parsed records for deletion with Message ID: " + messageId);
        } catch (Exception e) {
            logger.info("Unsuccessfully parsed records for deletion with Message ID: " + messageId);
            logger.info(e.getMessage());
        }
        return deletionIds;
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
