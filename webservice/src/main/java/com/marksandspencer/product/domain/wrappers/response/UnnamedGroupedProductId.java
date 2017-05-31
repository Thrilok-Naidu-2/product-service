package com.marksandspencer.product.domain.wrappers.response;

import java.util.List;

public class UnnamedGroupedProductId {

    private String group;

    private List<String> productIds;


    public UnnamedGroupedProductId() {
    }

    public UnnamedGroupedProductId(final String group, final List<String> productIds) {
        this.group = group;
        this.productIds = productIds;
    }

    public String getGroup() {
        return group;
    }

    public void setGroup(final String group) {
        this.group = group;
    }

    public List<String> getProductIds() {
        return productIds;
    }

    public void setProductIds(final List<String> productIds) {
        this.productIds = productIds;
    }

    @Override
    public String toString() {
        return "GroupedProductId{"
                + "group=" + group
                + "productIds" + productIds
                + '}';
    }
}
