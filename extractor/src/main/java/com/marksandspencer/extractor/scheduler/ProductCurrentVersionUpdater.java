package com.marksandspencer.extractor.scheduler;

import com.marksandspencer.extractor.service.impl.ProductVersionUpdaterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ProductCurrentVersionUpdater {

	@Autowired
	ProductVersionUpdaterService productVersionUpdaterService;

	/* Runs every day at 00:00 */
	@Scheduled(cron = "${scheduler.cron.currentVersionUpdater}")
	public void updateCurrentVersionForFoodProducts() {
		productVersionUpdaterService.updateCurrentVersionForFoodProducts();
	}
}