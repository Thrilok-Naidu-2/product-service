package com.marksandspencer.extractor.factory;

import com.marksandspencer.extractor.domain.persistence.LiveProduct;

public class LiveProductResultFactory {

    public static LiveProduct createLiveProductResult(String status, String assortmentType, String productId) {

        LiveProduct liveProduct = new LiveProduct();
        liveProduct.setStatus("05");
        liveProduct.setAssortmentListType("ClothingAndHome");
        liveProduct.setProductId("000000021200085999");
        return liveProduct;

    }
}
