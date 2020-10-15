package com.marksandspencer.product.domain;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.marksandspencer.product.enums.HazardousMaterialDescriptionEnum;
import org.apache.commons.lang3.builder.EqualsBuilder;
import org.apache.commons.lang3.builder.HashCodeBuilder;

@JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
public class ProductProperties {

    @JsonProperty
    @JsonInclude(value = JsonInclude.Include.NON_EMPTY, content = JsonInclude.Include.NON_EMPTY)
    private ProductEnums.BoxedHanging boxedHanging;

    @JsonProperty
    private Boolean customMade;

    @JsonProperty
    private String supplyChainType;

    @JsonProperty
    private String hazardousMaterialNumber;

    @JsonProperty
    private HazardousMaterialDescriptionEnum hazardousMaterialDescription;

    public String getHazardousMaterialNumber() {
        return hazardousMaterialNumber;
    }

    public void setHazardousMaterialNumber(String hazardousMaterialNumber) {
        this.hazardousMaterialNumber = hazardousMaterialNumber;
    }

    public HazardousMaterialDescriptionEnum getHazardousMaterialDescription() {
        return hazardousMaterialDescription;
    }

    public void setHazardousMaterialDescription(HazardousMaterialDescriptionEnum hazardousMaterialDescription) {
        this.hazardousMaterialDescription = hazardousMaterialDescription;
    }

    public ProductEnums.BoxedHanging getBoxedHanging() {
        return boxedHanging;
    }

    public void setBoxedHanging(ProductEnums.BoxedHanging boxedHanging) {
        this.boxedHanging = boxedHanging;
    }

    public Boolean getCustomMade() {
        return customMade;
    }

    public void setCustomMade(Boolean customMade) {
        this.customMade = customMade;
    }


    public String getSupplyChainType() {
        return supplyChainType;
    }

    public void setSupplyChainType(String supplyChainType) {
        this.supplyChainType = supplyChainType;
    }

    @Override
    public String toString() {
        return "ProductProperties{"
                + "boxedHanging='" + boxedHanging + '\''
                + ", customMade='" + customMade + '\''
                + ", supplyChainType='" + supplyChainType + '\''
                + ", hazardousMaterialNumber='" + hazardousMaterialNumber + '\''
                + ", hazardousMaterialDescription='" + hazardousMaterialDescription + '\''
                + '}';
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        final ProductProperties productProperties = (ProductProperties) o;

        return new EqualsBuilder()
                .append(boxedHanging, productProperties.boxedHanging)
                .append(customMade, productProperties.customMade)
                .append(supplyChainType, productProperties.supplyChainType)
                .append(hazardousMaterialNumber, productProperties.hazardousMaterialNumber)
                .append(hazardousMaterialDescription, productProperties.hazardousMaterialDescription)
                .isEquals();
    }

    @Override
    public int hashCode() {
        return new HashCodeBuilder(17, 37)
                .append(boxedHanging)
                .append(customMade)
                .append(supplyChainType)
                .append(hazardousMaterialNumber)
                .append(hazardousMaterialDescription)
                .toHashCode();
    }
}
