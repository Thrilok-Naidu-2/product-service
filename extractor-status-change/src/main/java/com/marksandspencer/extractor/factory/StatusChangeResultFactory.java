package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.StatusChangeEntity;

public class StatusChangeResultFactory {

    public static StatusChangeEntity createProductStatusChangeEntity(String status, String assortmentType, String productId) {

        StatusChangeEntity statusChangeEntity = new StatusChangeEntity();
        statusChangeEntity.setStatus("05");
        statusChangeEntity.setAssortmentListType("ClothingAndHome");
        statusChangeEntity.setProductId("000000021200085999");
        return statusChangeEntity;

    }
}
