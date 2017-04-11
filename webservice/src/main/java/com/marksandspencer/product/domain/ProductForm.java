package com.marksandspencer.product.domain;

public class ProductForm {

    private String productId;

    private String name;

    private String description;

    public String getProductId() {
        return productId;
    }

    public void setProductId(final String productId) {
        this.productId = productId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(final String description) {
        this.description = description;
    }


    public String getName() {
        return name;
    }

    public void setName(final String name) {
        this.name = name;
    }

}
