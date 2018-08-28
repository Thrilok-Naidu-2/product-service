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
	private StatusChangeRepository productLiveRepository;

	@Autowired
	private StatusChangeParser statusChangeParser;

	public void processEvent(final ProductStatusChangeEvent productStatusChangeEvent) {
		final StatusChangeEntity statusChangeEntity = statusChangeParser.parseEventToLiveProductEntity(productStatusChangeEvent);
		MDC.put("productId", statusChangeEntity.getProductId());
		saveProduct(statusChangeEntity);
	}

	private void saveProduct(final StatusChangeEntity statusChangeEntity) {
		try {
			productLiveRepository.save(statusChangeEntity);
			logger.info("Live Product saved successfully");
		} catch (Exception e) {
			logger.error("Live Product could not be saved", e);
		}
	}

	public StatusChangeEventHandler(final StatusChangeRepository productLiveRepository, final StatusChangeParser statusChangeParser) {
		this.productLiveRepository = productLiveRepository;
		this.statusChangeParser = statusChangeParser;
	}
}
