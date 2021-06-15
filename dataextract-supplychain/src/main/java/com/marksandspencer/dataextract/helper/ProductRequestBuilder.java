package com.marksandspencer.dataextract.helper;

import com.marksandspencer.dataextract.domain.ProductConstant;
import com.marksandspencer.dataextract.domain.ProductRequest;
import com.marksandspencer.dataextract.service.ParallelProductQueryHelper;
import org.apache.commons.lang3.StringUtils;

public class ProductRequestBuilder {

    private String url;

    private String extractType;

    private String status;

    private ParallelProductQueryHelper parallelProductQueryHelper;

    public ProductRequestBuilder(ParallelProductQueryHelper parallelProductQueryHelper) {
        this.parallelProductQueryHelper = parallelProductQueryHelper;
    }

    public ProductRequestBuilder url(final String url) {
        this.url = url;
        return this;
    }

    public ProductRequestBuilder extractType(final String extractType) {
        this.extractType = extractType;
        return this;
    }

    public ProductRequestBuilder status(final String status) {
        this.status = status;
        return this;
    }

    public ProductRequest build()  {

        String query = buildQuery(url);
        String allowDiskUse = "true";
        return buildProductRequest(query, allowDiskUse);
    }

    private String buildQuery(String url)  {
        String dbQuery = null;
        if (StringUtils.equalsIgnoreCase(extractType, ProductConstant.DELIVERY_DATA)) {
            dbQuery = parallelProductQueryHelper.getQueryForDeliveryData();
        } else if (StringUtils.equalsIgnoreCase(extractType, ProductConstant.SUPPLY_CHAIN)) {
            dbQuery = parallelProductQueryHelper.getQueryForSupplyChainMethod(status);
        }
        return dbQuery;
    }

    private ProductRequest buildProductRequest(String query, String allowDiskUse) {
        ProductRequest productRequest = new ProductRequest();
        productRequest.setUrl(url);
        productRequest.setDbQuery(query);
        productRequest.setExtractType(extractType);
        productRequest.setAllowDiskUse(allowDiskUse);
        return  productRequest;
    }

}
