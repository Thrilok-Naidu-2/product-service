package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusChangeEvent;
import com.marksandspencer.extractor.domain.persistence.StatusChangeEntity;
import com.marksandspencer.extractor.parser.StatusChangeParser;
import com.marksandspencer.extractor.repository.StatusChangeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class StatusChangeEventHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private StatusChangeRepository statusChangeRepository;

	@Autowired
	private StatusChangeParser statusChangeParser;

	public void processEvent(final ProductStatusChangeEvent productStatusChangeEvent) {
		final StatusChangeEntity statusChangeEntity = statusChangeParser.parseEventToStatusChangeEntity(productStatusChangeEvent);
		MDC.put("productId", statusChangeEntity.getProductId());
		saveProduct(statusChangeEntity);
	}

	private void saveProduct(final StatusChangeEntity statusChangeEntity) {
		try {
			statusChangeRepository.save(statusChangeEntity);
		} catch (Exception e) {
			logger.error("StatusChange entity could not be saved", e);
		}
	}

	public StatusChangeEventHandler(final StatusChangeRepository statusChangeRepository, final StatusChangeParser statusChangeParser) {
		this.statusChangeRepository = statusChangeRepository;
		this.statusChangeParser = statusChangeParser;
	}
}
