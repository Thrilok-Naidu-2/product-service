package com.marksandspencer.product.domain.wrappers.response;

import java.util.List;

public class GroupedProductIdsWrapperList {
    private List<GroupedProductIdsWrapper> groupedProductIdsWrapperList;

    public GroupedProductIdsWrapperList() {

    }

    public List<GroupedProductIdsWrapper> getGroupedProductIdsWrapperList() {
        return groupedProductIdsWrapperList;
    }

    public void setGroupedProductIdsWrapperList(final List<GroupedProductIdsWrapper> groupedProductIdsWrapperList) {
        this.groupedProductIdsWrapperList = groupedProductIdsWrapperList;
    }
}
