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

import java.util.Arrays;

@Component
public class StatusEventHandler {

	private final Logger logger = LoggerFactory.getLogger(this.getClass());

	@Autowired
	private StatusEventRepository statusEventRepository;

	@Autowired
	private StatusEventParser statusEventParser;

	public static final String[] VALID_ASSORTMENTLISTTYPES = new String[] {"ClothingAndHome", "Outlet"};

	public void processEvent(final ProductStatusEvent productStatusEvent) {
		final StatusEventEntity statusEventEntity = statusEventParser.parseEventToStatusEventEntity(productStatusEvent);
		if (Arrays.asList(VALID_ASSORTMENTLISTTYPES).contains(statusEventEntity.getAssortmentListType())) {
			MDC.put("eventId", statusEventEntity.getEventId());
			saveOrRemoveProductStatusEvent(statusEventEntity);
		} else {
			logger.warn("StatusEvent entity not be saved. Received AssortmentListType is " + statusEventEntity.getAssortmentListType());
		}

	}

	private void saveOrRemoveProductStatusEvent(StatusEventEntity statusEventEntity) {
		StatusEventEntity firstStatusEventEntity = statusEventRepository.findByProductIdAndStatusAndFirstStatusEvent(statusEventEntity.getProductId(), statusEventEntity.getStatus());

		if( firstStatusEventEntity == null || firstStatusEventEntity.getLastUpdatedSource().isAfter(statusEventEntity.getLastUpdatedSource())) {
			saveProductStatusEvent(statusEventEntity);
			if(firstStatusEventEntity != null){
				statusEventRepository.delete(firstStatusEventEntity);
				logger.info("Older StatusEvent found, deleting event Id " + firstStatusEventEntity.getEventId());
			}
		} else {
			logger.info("Older StatusEvent exists, skipping event Id " + statusEventEntity.getEventId());
		}
	}

	private void saveProductStatusEvent(final StatusEventEntity statusEventEntity) {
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
