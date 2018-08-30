package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.StatusEventEntity;

public class StatusEventResultFactory {

    public static StatusEventEntity createProductStatusEventEntity(String status, String assortmentType, String productId) {

        StatusEventEntity statusEventEntity = new StatusEventEntity();
        statusEventEntity.setStatus("05");
        statusEventEntity.setAssortmentListType("ClothingAndHome");
        statusEventEntity.setProductId("000000021200085999");
        return statusEventEntity;

    }
}
