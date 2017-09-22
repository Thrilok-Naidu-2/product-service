package com.marksandspencer.product.domain;

public class ProductForm {

    private String productId;

    private String productDescription;

    private Product.ProductType productType;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public String getProductDescription() {
        return productDescription;
    }

    public void setProductDescription(final String productDescription) {
        this.productDescription = productDescription;
    }

    public Product.ProductType getProductType() {
        return productType;
    }

    public void setProductType(final Product.ProductType productType) {
        this.productType = productType;
    }
}
