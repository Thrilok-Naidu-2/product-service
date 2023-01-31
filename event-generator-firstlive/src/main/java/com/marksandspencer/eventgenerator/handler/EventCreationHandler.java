package com.marksandspencer.eventgenerator.handler;

import com.marksandspencer.eventgenerator.domain.event.FirstliveEvent;
import com.marksandspencer.eventgenerator.domain.kafka.Product;
import com.marksandspencer.eventgenerator.domain.kafka.RawEvent;
import com.marksandspencer.eventgenerator.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class EventCreationHandler {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final KafkaMessageSender kafkaMessageSender;

    private static final String CONTENT_TYPE = "application/json";

    private static final String SOURCE = "/api/products/v1";

    private static final String SUBJECT = "/api/products/v1/firstlive/id/";


    private static final String SPEC_VERSION = "1.0";

    private static final String TYPE = "enterpriseservices.product.all";

    @Autowired
    public EventCreationHandler(final KafkaMessageSender kafkaMessageSender) {
        this.kafkaMessageSender = kafkaMessageSender;
    }

    public void process(final RawEvent rawEvent) {
        if (rawEvent.getFullDocument().getStatus().equals("08") || rawEvent.getFullDocument().getStatus().equals("05")) { // condition added similar to firstlive webservice and dataextract
            final FirstliveEvent firstliveEvent = buildEvent(rawEvent);
            try {

                kafkaMessageSender.sendMessage(firstliveEvent);
                logger.info("Event sent successfully");
            } catch (Exception e) {
                logger.error("Error occurred while sending Product Firstlive Event {}", firstliveEvent.toString());
            }
        } else {
            logger.info("Ignored. Status is not 05");
        }
    }

    public FirstliveEvent buildEvent(RawEvent rawEvent) {
        FirstliveEvent firstliveEvent = new FirstliveEvent();
        RawEvent.DocumentKey documentKey = rawEvent.getDocumentKey();

        if (documentKey != null) {
            String articleId = rawEvent.getFullDocument().getProductId();
            firstliveEvent.setSubject(SUBJECT + articleId);
        }
        firstliveEvent.setDatacontenttype(CONTENT_TYPE);
        firstliveEvent.setSource(SOURCE);
        firstliveEvent.setSpecversion(SPEC_VERSION);
        RawEvent.IdData idData = rawEvent.getId();
        String id = idData.getData();
        firstliveEvent.setId(id);
        RawEvent.ClusterTime clusterTime = rawEvent.getClusterTime();
        Instant time = Instant.ofEpochMilli(clusterTime.getClusterTimeStamp().getT() * 1000);
        firstliveEvent.setTime(time);
        com.marksandspencer.eventgenerator.domain.event.Product fullProduct = mapProduct(rawEvent, firstliveEvent);
        firstliveEvent.setData(fullProduct);

        return firstliveEvent;
    }

    private com.marksandspencer.eventgenerator.domain.event.Product mapProduct(final RawEvent rawEvent, final FirstliveEvent firstliveEvent) {
        Product product = rawEvent.getFullDocument();
        com.marksandspencer.eventgenerator.domain.event.Product fullProduct = new com.marksandspencer.eventgenerator.domain.event.Product();
        fullProduct.setProductId(product.getProductId());
        fullProduct.setId(product.getId());
        fullProduct.setAssortmentListType(product.getAssortmentListType());
        fullProduct.setStatus(product.getStatus());
        fullProduct.setStatusActiveDate(product.getStatusActiveDate());
        fullProduct.setVersion(product.getVersion());

        return fullProduct;
    }


}
