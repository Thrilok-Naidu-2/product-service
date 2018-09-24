package com.marksandspencer.extractor.service.impl;

import com.marksandspencer.extractor.domain.event.Event;
import com.marksandspencer.extractor.domain.event.EventEnums;
import com.marksandspencer.extractor.domain.event.ProductStatusEvent;
import com.marksandspencer.extractor.kafka.KafkaMessageSender;
import com.marksandspencer.extractor.repository.FailedProductStatusEventsRepository;
import com.marksandspencer.extractor.service.FailedEventReprocessorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
public class FailedEventReprocessorServiceImpl implements FailedEventReprocessorService {

	@Autowired
	private FailedProductStatusEventsRepository failedProductStatusEventsRepository;

	@Autowired
	private KafkaMessageSender kafkaMessageSender;

	@Override
	public void reprocessFailedProductStatusEvents() {

		Pageable pageable = new PageRequest(0, 10);
		Page<ProductStatusEvent> failedProductStatusEvents = failedProductStatusEventsRepository.findByEventName(EventEnums.PRODUCT_STATUS_EVENT.value(), pageable);

		failedProductStatusEvents.getContent().forEach(this::resendProductStatusEventToKafka);
	}

	private void resendProductStatusEventToKafka(Event failedProductStatusEvent) {
		try {
			kafkaMessageSender.sendMessage(failedProductStatusEvent);
		} catch (Exception e) {

		}
	}

}
