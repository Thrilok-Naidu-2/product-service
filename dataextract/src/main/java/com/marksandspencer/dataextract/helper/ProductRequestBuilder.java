package com.marksandspencer.dataextract.helper;


import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.service.ProductQueryHelper;

import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.EXTRACT_STATUS_BOM_RECORD_NAME;
import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.EXTRACT_STATUS_CANDH_RECORD_NAME;
import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.EXTRACT_STATUS_DELETED_RECORD_NAME;
import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.EXTRACT_STATUS_FOOD_DELTA_RECORD_NAME;
import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.EXTRACT_STATUS_FOOD_RECORD_NAME;
import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.EXTRACT_STATUS_FULL_RECORD_NAME;

public class ProductRequestBuilder {



    private String assortmentListType;

    private String url;

    private ProductQueryHelper productQueryHelper;

    private String extractQueryName;

    private String updatedSince;

    public ProductRequestBuilder(ProductQueryHelper productQueryHelper) {
        this.productQueryHelper = productQueryHelper;

    }

    public ProductRequestBuilder assortmentListType(final  String assortmentListType) {
        this.assortmentListType = assortmentListType;
        return this;
    }

    public ProductRequestBuilder url(final String url) {
        this.url = url;
        return this;
    }

    public ProductRequestBuilder extractQueryName(final String extractQueryName) {
        this.extractQueryName = extractQueryName;
        return this;
    }

    public ProductRequestBuilder updatedSince(final String updatedSince) {
        this.updatedSince = updatedSince;
        return this;
    }

    public ProductRequest build() {

        String query = buildQuery(extractQueryName);
        return buildProductRequest(query);
    }

    private ProductRequest buildProductRequest(String query) {
        ProductRequest productRequest = new ProductRequest();
        productRequest.setDbQuery(query);
        productRequest.setUrl(url);
        productRequest.setAllowDiskUse("true");
        productRequest.setExtractName(extractQueryName);

        return  productRequest;
    }

    private String buildQuery(final String extractQueryName) {
        switch (extractQueryName) {
            case EXTRACT_STATUS_BOM_RECORD_NAME:
                return productQueryHelper.getQueryForBomExtract();
            case EXTRACT_STATUS_FOOD_RECORD_NAME:
                return productQueryHelper.getQueryForFoodExtract();
            case EXTRACT_STATUS_CANDH_RECORD_NAME:
                return productQueryHelper.getQueryForCandhExtract();
            case EXTRACT_STATUS_FULL_RECORD_NAME:
                return productQueryHelper.getQueryForFullExtract();
            case EXTRACT_STATUS_DELETED_RECORD_NAME:
                return productQueryHelper.getQueryForProductDeleteExtract();
            case EXTRACT_STATUS_FOOD_DELTA_RECORD_NAME:
                return productQueryHelper.getQueryForFoodExtractDelta(updatedSince);
            default:
                return null;
        }
    }




}
