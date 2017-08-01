package com.marksandspencer.extractor.kafka;

import com.marksandspencer.extractor.domain.kafka.I0016Message;
import com.marksandspencer.extractor.handler.ProductDeletionHandler;
import com.marksandspencer.extractor.handler.ProductUpdateHandler;
import com.marksandspencer.extractor.repository.ProductRepository;
import com.marksandspencer.helper.file.FileUtils;
import com.thoughtworks.xstream.io.StreamException;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.jboss.logging.MDC;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;

public class Listener {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private ProductRepository repository;

    @Autowired
    private ProductUpdateHandler productUpdateHandler;

    @Autowired
    private ProductDeletionHandler productDeletionHandler;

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
            I0016Message i0016Message = parseRecord(record);

            process(i0016Message);

            latch.countDown();
        } finally {
            MDC.clear();
        }
    }

    private I0016Message parseRecord(final ConsumerRecord<?, ?> record) {
        I0016Message i0016Message = null;
        try {
            MDC.put("transactionId", UUID.randomUUID().toString());
            MDC.put("offset", record.offset());
            logger.info("Reading message from Kafka");
            i0016Message = (I0016Message) FileUtils.convertXmlStringToObject((String) record.value(), I0016Message.class);
            logger.info("Message successfully read from Kafka");
        } catch (StreamException e) {
            logger.info("Message unsuccessfully read from Kafka due to invalid XML. Issue was: " + e.getCause().getMessage());
        } catch (Exception e) {
            logger.info("Message unsuccessfully read from Kafka. Issue was: " + e.getMessage());
        }
        return i0016Message;
    }

    private void process(final I0016Message message) {
        logWithMessageId(message);
        productDeletionHandler.processMessage(message);
        productUpdateHandler.processMessage(message);
    }

    private void logWithMessageId(final I0016Message i0016Message) {
        if (i0016Message != null && i0016Message.getHeader() != null) {
            String messageId = i0016Message.getHeader().getMessageId();
            MDC.put("messageId", messageId);
            logger.info("Parsing message");
        } else {
            logger.info("Parsing message. No Message ID found");
        }
    }

}
