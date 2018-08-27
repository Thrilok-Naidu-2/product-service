package com.marksandspencer.extractor.handler;

import com.marksandspencer.extractor.domain.kafka.ProductLiveEvent;
import com.marksandspencer.extractor.domain.persistence.LiveProduct;
import com.marksandspencer.extractor.parser.ProductLiveEventParser;
import com.marksandspencer.extractor.repository.ProductLiveEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ProductLiveEventHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private ProductLiveEventRepository productLiveRepository;

	@Autowired
	private ProductLiveEventParser productLiveEventParser;

	public void processEvent(final ProductLiveEvent productLiveEvent) {
		final LiveProduct liveProductEntity = productLiveEventParser.parseEventToLiveProductEntity(productLiveEvent);
		saveProduct(liveProductEntity);
	}

	private void saveProduct(final LiveProduct liveProduct) {
		try {
			productLiveRepository.save(liveProduct);
			logger.info("Live Product saved successfully");
		} catch (Exception e) {
			logger.error("Live Product could not be saved", e);
		}
	}

	public ProductLiveEventHandler(final ProductLiveEventRepository productLiveRepository, final ProductLiveEventParser productLiveEventParser) {
		this.productLiveRepository = productLiveRepository;
		this.productLiveEventParser = productLiveEventParser;
	}
}
