package com.marksandspencer.extractor.domain.projection;


import com.marksandspencer.extractor.domain.enums.ProductCategory;

public interface ProductIdWithCategory {

    String getProductId();

    ProductCategory getProductCategory();

    void setProductId(String productId);

    void setProductCategory(ProductCategory category);

}
