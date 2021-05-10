package com.marksandspencer.extractor.domain.event;

public enum ProductCloudEventType {

    STATUS_CHANGE_EVENT("status", "enterpriseservices.product.status_change"),
    CHANGE_EVENT("change", "enterpriseservices.product.change");

    private final String attributeName;

    private final String type;

    ProductCloudEventType(String attributeName, String type) {
        this.attributeName = attributeName;
        this.type = type;
    }

    public String getAttributeName() {
        return attributeName;
    }

    public String getType() {
        return type;
    }

    public static ProductCloudEventType getForAttibuteName(String attributeName) {
        for (ProductCloudEventType enumConstant : ProductCloudEventType.values()) {
            if (enumConstant.getAttributeName().equals(attributeName)) {
                return enumConstant;
            }
        }
        throw new IllegalArgumentException("No ProductCloudEventType defined for attribute name " + attributeName);
    }
}
