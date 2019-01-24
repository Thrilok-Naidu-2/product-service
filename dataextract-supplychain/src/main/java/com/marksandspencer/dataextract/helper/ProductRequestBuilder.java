package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.ProductConstant;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.service.ParallelProductQueryHelper;
import org.apache.commons.lang.StringUtils;

public class ProductRequestBuilder {

    private String url;

    private String queryType;

    private ParallelProductQueryHelper parallelProductQueryHelper;

    public ProductRequestBuilder(ParallelProductQueryHelper parallelProductQueryHelper) {
        this.parallelProductQueryHelper = parallelProductQueryHelper;
    }

    public ProductRequestBuilder url(final String url) {
        this.url = url;
        return this;
    }

    public ProductRequestBuilder queryType(final String queryType) {
        this.queryType = queryType;
        return this;
    }

    public ProductRequest build() {
        String query = buildQuery(url);
        String allowDiskUse = "true";
        return buildProductRequest(query, allowDiskUse);
    }

    private String buildQuery(String url) {
        String dbQuery = null;
        if (StringUtils.equalsIgnoreCase(queryType, ProductConstant.DELIVERY_DATA)) {
            dbQuery = parallelProductQueryHelper.getQueryForDeliveryData();
        } else if (StringUtils.equalsIgnoreCase(queryType, ProductConstant.SUPPLY_CHAIN)) {
            dbQuery = parallelProductQueryHelper.getQueryForSupplyChainMethod();
        }
        return dbQuery;
    }

    private ProductRequest buildProductRequest(String query, String allowDiskUse) {
        ProductRequest productRequest = new ProductRequest();
        productRequest.setUrl(url);
        productRequest.setDbQuery(query);
        productRequest.setQueryType(queryType);
        productRequest.setAllowDiskUse(allowDiskUse);
        return  productRequest;
    }

}
