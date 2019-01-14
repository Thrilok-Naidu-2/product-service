package com.marksandspencer.dataextract.helper;


import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.service.ProductQueryHelper;
import org.apache.commons.lang3.StringUtils;

import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.GET_PRODUCTS_CANDH;
import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.GET_PRODUCT_BOM;
import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.GET_PRODUCT_FOOD;
import static com.marksandspencer.dataextract.domain.ProductDataExtractConstants.GET_PRODUCT_FULL;

public class ProductRequestBuilder {



    private String assortmentListType;

    private String url;

    private ProductQueryHelper productQueryHelper;

    private String extractQueryName;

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

    public ProductRequest build() {

        String query = buildQuery(extractQueryName);
        return buildProductRequest(query);
    }

    private ProductRequest buildProductRequest(String query) {
        ProductRequest productRequest = new ProductRequest();
        productRequest.setDbQuery(query);
        productRequest.setUrl(url);
        productRequest.setAllowDiskUse("true");

        return  productRequest;
    }

    private String buildQuery(final String extractQueryName) {
        String dbQuery = null;
        if (StringUtils.equalsIgnoreCase(extractQueryName, GET_PRODUCT_BOM)) {
            dbQuery =  productQueryHelper.getQueryForBomExtract();
        } else if (StringUtils.equalsIgnoreCase(extractQueryName, GET_PRODUCT_FOOD)) {
            dbQuery = productQueryHelper.getQueryForFoodExtract();
        } else if (StringUtils.equalsIgnoreCase(extractQueryName, GET_PRODUCTS_CANDH)) {
            dbQuery = productQueryHelper.getQueryForCandhExtract();
        } else if (StringUtils.equalsIgnoreCase(extractQueryName, GET_PRODUCT_FULL)) {
            dbQuery = productQueryHelper.getQueryForFullExtract();
        }
        return dbQuery;
    }




}
