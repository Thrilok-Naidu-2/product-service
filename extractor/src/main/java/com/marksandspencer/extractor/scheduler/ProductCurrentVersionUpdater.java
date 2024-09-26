package com.marksandspencer.extractor.scheduler;

import com.marksandspencer.extractor.service.impl.ProductVersionUpdaterService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ProductCurrentVersionUpdater {

    @Autowired
    private ProductVersionUpdaterService productVersionUpdaterService;

    @Scheduled(cron = "${scheduler.cron.currentVersionUpdater}")
    public void updateCurrentVersionForFoodProducts() {
        productVersionUpdaterService.updateCurrentVersionForFoodProducts();
    }
}