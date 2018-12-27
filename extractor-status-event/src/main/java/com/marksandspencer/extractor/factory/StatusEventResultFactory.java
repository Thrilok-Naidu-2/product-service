package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;

import java.time.Instant;

public class StatusEventResultFactory {

    public static StatusEventEntity createProductStatusEventEntity(String status, String assortmentType, String productId) {

        StatusEventEntity statusEventEntity = new StatusEventEntity();
        statusEventEntity.setStatus(status);
        statusEventEntity.setAssortmentListType(assortmentType);
        statusEventEntity.setProductId(productId);
        statusEventEntity.setLastUpdatedSource(Instant.now());
        return statusEventEntity;

    }
}
