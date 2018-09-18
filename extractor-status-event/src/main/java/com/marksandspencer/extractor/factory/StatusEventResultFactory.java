package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

public class StatusEventResultFactory {

    public static StatusEventEntity createProductStatusEventEntity(String status, String assortmentType, String productId) {

        StatusEventEntity statusEventEntity = new StatusEventEntity();
        statusEventEntity.setStatus(status);
        statusEventEntity.setAssortmentListType(assortmentType);
        statusEventEntity.setProductId(productId);
        statusEventEntity.setFirstStatusEvent(false);
        statusEventEntity.setLastUpdatedSource(Instant.now());
        return statusEventEntity;

    }

    public static StatusEventEntity createExistingProductStatusEventEntity(String status, String assortmentType, String productId) {

        StatusEventEntity statusEventEntity = new StatusEventEntity();
        statusEventEntity.setStatus(status);
        statusEventEntity.setAssortmentListType(assortmentType);
        statusEventEntity.setProductId(productId);
        statusEventEntity.setFirstStatusEvent(true);
        statusEventEntity.setLastUpdatedSource(LocalDate.now().minusDays(1L).atStartOfDay().toInstant(ZoneOffset.UTC));
        return statusEventEntity;

    }
}
