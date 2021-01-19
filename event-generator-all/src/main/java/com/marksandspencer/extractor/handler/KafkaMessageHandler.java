package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.I0882Message;
import com.marksandspencer.extractor.domain.kafka.Product;
import com.marksandspencer.extractor.parser.KafkaMessageParser;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class KafkaMessageHandler {
	@Autowired
	private KafkaMessageParser kafkaMessageParser;

	@Autowired
	private DataIntegrityHandler dataIntegrityHandler;


	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	public void process(final ConsumerRecord<?, ?> record) {
		try {
			Product product = kafkaMessageParser.unmarshalProductMessage(record);
			logger.info("Message Parsed successfully.");
			process(product);
		} catch (Exception e) {
			logger.error("Processing message failed.", e);
		} finally {
			MDC.clear();
		}
	}

	public void process(final Product message) {
		logWithMessageId(message);
		logWithIDocNumber(message);
		logger.info("Processing message.");
		dataIntegrityHandler.processMessage(message);
	}

	private void logWithMessageId(final Product product) {
		String messageId = product.getMessageId();
		MDC.put("messageId", messageId);

	}

	private void logWithIDocNumber(final Product product) {
		String iDocNum = product.getSourceTransactionId();
		MDC.put("idocNumber", iDocNum);

	}
}
