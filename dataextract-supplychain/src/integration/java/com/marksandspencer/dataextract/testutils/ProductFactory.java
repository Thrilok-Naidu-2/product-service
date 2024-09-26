package com.marksandspencer.dataextract.testutils;

import com.marksandspencer.dataextract.domain.Product;

public class ProductFactory {

    private static final String DEFAULT_PRODUCT_ID = "1234";

    public static Product getDefaultProduct() {
        return ProductFactory.getProduct(DEFAULT_PRODUCT_ID);
    }

    public static Product getProduct(final String productId) {
        final Product product = new Product();
        product.setProductId(productId);
        product.setSupplyChainmethod("Y");
        product.setStatus("05");
        return product;
    }
}
