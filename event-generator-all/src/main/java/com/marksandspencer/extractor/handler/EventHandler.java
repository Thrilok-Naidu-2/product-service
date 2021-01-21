package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.event.ProductEvent;
import com.marksandspencer.extractor.domain.kafka.RawProductEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
public class EventHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Value("${baseProductUrl}")
	private String baseUrl;

	@Value("${kafka.statusEvent.enabled}")
	private boolean sendStatusEvent;

	private final KafkaMessageSender kafkaMessageSender;

	private static final String CONTENT_TYPE = "application/json";

	private static final String SOURCE = "/api/products/v1";

	private static final String SUBJECT = "/api/products/v1/id/";


	private static final String SPEC_VERSION = "1.0";

	private static final String TYPE = "enterpriseservices.product.all";

	@Autowired
	public EventHandler(final KafkaMessageSender kafkaMessageSender) {
		this.kafkaMessageSender = kafkaMessageSender;
	}

	public void process(final RawProductEvent rawProductEvent) {
		if (sendStatusEvent) {
			final ProductEvent productEvent = buildEvent(rawProductEvent);
			try {
				logger.info("Sending Product Event to Kafka :" + productEvent.toString());
				kafkaMessageSender.sendMessage(productEvent);
			} catch (Exception e) {
				logger.error("Error occurred while sending Product Status Event.");
			}
		}
	}

	public ProductEvent buildEvent(RawProductEvent rawProductEvent) {
		ProductEvent productEvent = new ProductEvent();
		UUID eventId = UUID.randomUUID();
		RawProductEvent.DocumentKey documentKey = rawProductEvent.getDocumentKey();

		if(documentKey != null) {
			productEvent.setId(documentKey.get_id());
		}
		productEvent.setDatacontenttype(CONTENT_TYPE);
		productEvent.setSource(SOURCE);
		productEvent.setSpecversion(SPEC_VERSION);
		productEvent.setSubject(SUBJECT + rawProductEvent.get_data());
		productEvent.setType(TYPE);
		productEvent.setTime(Instant.now());

		return productEvent;
	}





}
