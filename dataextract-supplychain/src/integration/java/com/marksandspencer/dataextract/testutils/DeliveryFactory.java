package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.DeliveryData;
import com.marksandspencer.dataextract.domain.DeliveryMethodEnums;
import com.marksandspencer.dataextract.domain.ProductWithDeliveryData;

public class DeliveryFactory {

    private static final String DEFAULT_PRODUCT_ID = "1234";

    public static ProductWithDeliveryData getDefaultProduct() {
        return DeliveryFactory.getProductWithDeliveryData();
    }

    public static ProductWithDeliveryData getProductWithDeliveryData() {
        final ProductWithDeliveryData product = new ProductWithDeliveryData();
        final DeliveryData deliveryData = new DeliveryData();
        product.setProductId(DEFAULT_PRODUCT_ID);
        deliveryData.setDeliveryMethod("A");
        deliveryData.setDelMethDesc(DeliveryMethodEnums.DeliveryType.AMBIENT);
        deliveryData.setFutDelMethDesc(DeliveryMethodEnums.FutureDeliveryType.AMBIENT);
        deliveryData.setFutureDeliveryMethod("A");
        product.setDeliveryData(deliveryData);
        return product;
    }
}
