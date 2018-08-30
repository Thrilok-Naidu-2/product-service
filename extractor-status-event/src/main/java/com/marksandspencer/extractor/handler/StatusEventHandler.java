package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductStatusEvent;
import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;
import com.marksandspencer.extractor.parser.StatusEventParser;
import com.marksandspencer.extractor.repository.StatusEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class StatusEventHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private StatusEventRepository statusEventRepository;

	@Autowired
	private StatusEventParser statusEventParser;

	public void processEvent(final ProductStatusEvent productStatusEvent) {
		final StatusEventEntity statusEventEntity = statusEventParser.parseEventToStatusEventEntity(productStatusEvent);
		MDC.put("productId", statusEventEntity.getProductId());
		saveProduct(statusEventEntity);
	}

	private void saveProduct(final StatusEventEntity statusEventEntity) {
		try {
			statusEventRepository.save(statusEventEntity);
		} catch (Exception e) {
			logger.error("StatusEvent entity could not be saved", e);
		}
	}

	public StatusEventHandler(final StatusEventRepository statusEventRepository, final StatusEventParser statusEventParser) {
		this.statusEventRepository = statusEventRepository;
		this.statusEventParser = statusEventParser;
	}
}
