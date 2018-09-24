package com.marksandspencer.extractor.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class FailedEventReprocessor {

	@Scheduled(fixedRate = 5000)
	public void reprocessFailedEvents() {

	}

}